package com.example.engine

import kotlin.random.Random

/**
 * Deterministic procedural word-search puzzle generator.
 * Guarantees every target word is validly placed in a straight line and discoverable.
 */
object PuzzleGenerator {

    private const val WEIGHTED_FILL_ALPHABET = "EEEEAAAAIIIIOOOONNNNRRRRTTTTLLLLSSSSUUUUDDDDGGGBBCCMMPPFFHHVVWWYYKJXQZ"

    fun generate(config: LevelConfig): GeneratedPuzzle {
        val baseSize = config.gridSize.coerceIn(6, 18)
        val sortedTargets = config.targetWords
            .distinctBy { it.text.uppercase() }
            .sortedByDescending { it.text.length }

        // Retry across seed offsets and fallback board expansion if needed
        var currentSize = maxOf(baseSize, sortedTargets.maxOfOrNull { it.text.length } ?: baseSize)
        val maxAttempts = 24

        for (attempt in 0 until maxAttempts) {
            val attemptSeed = config.seed + attempt * 7919L
            val rng = Random(attemptSeed)
            val directions = if (attempt >= 12) Direction.ALL_EIGHT else config.allowedDirections

            val result = tryBuildGrid(
                config = config,
                gridSize = currentSize,
                targets = sortedTargets,
                directions = directions,
                rng = rng,
                usedSeed = attemptSeed
            )
            if (result != null && validatePuzzle(result)) {
                return result
            }

            if (attempt == 11 && currentSize < 18) {
                currentSize = minOf(18, currentSize + 2)
            }
        }

        // Guaranteed deterministic horizontal-row fallback (never publishes an invalid puzzle)
        val safeSize = maxOf(currentSize, sortedTargets.size, sortedTargets.maxOfOrNull { it.text.length } ?: 6).coerceAtMost(18)
        return buildGuaranteedFallback(config, safeSize, sortedTargets)
    }

    private fun tryBuildGrid(
        config: LevelConfig,
        gridSize: Int,
        targets: List<WordEntry>,
        directions: List<Direction>,
        rng: Random,
        usedSeed: Long
    ): GeneratedPuzzle? {
        val board = Array(gridSize) { CharArray(gridSize) { '\u0000' } }
        val placedTargets = mutableListOf<PlacedWord>()

        for (wordEntry in targets) {
            val word = wordEntry.text.uppercase()
            if (word.length > gridSize) return null

            val candidate = findBestPlacement(
                board = board,
                gridSize = gridSize,
                word = word,
                directions = directions,
                diagonalBias = config.diagonalBias,
                reverseBias = config.reverseBias,
                intersectionBias = config.intersectionBias,
                rng = rng
            ) ?: return null
            candidate.cells.forEachIndexed { idx, pt ->
                board[pt.row][pt.col] = word[idx]
            }
            placedTargets.add(
                PlacedWord(
                    entry = wordEntry,
                    start = candidate.start,
                    direction = candidate.direction,
                    cells = candidate.cells,
                    isGolden = config.goldenWordText?.equals(word, ignoreCase = true) == true,
                    isSecret = false
                )
            )
        }

        // Try placing optional Secret Bonus Word (not shown in target list)
        var placedSecret: PlacedWord? = null
        val secretEntry = config.secretWord
        if (secretEntry != null && secretEntry.text.length <= gridSize &&
            placedTargets.none { it.word.equals(secretEntry.text, ignoreCase = true) }
        ) {
            val secretPlacement = findBestPlacement(
                board = board,
                gridSize = gridSize,
                word = secretEntry.text.uppercase(),
                directions = directions,
                diagonalBias = config.diagonalBias,
                reverseBias = config.reverseBias,
                intersectionBias = config.intersectionBias,
                rng = rng
            )
            if (secretPlacement != null) {
                secretPlacement.cells.forEachIndexed { idx, pt ->
                    board[pt.row][pt.col] = secretEntry.text.uppercase()[idx]
                }
                placedSecret = PlacedWord(
                    entry = secretEntry,
                    start = secretPlacement.start,
                    direction = secretPlacement.direction,
                    cells = secretPlacement.cells,
                    isGolden = false,
                    isSecret = true
                )
            }
        }

        // Fill remaining empty cells with frequency-weighted letters + difficulty-scaled decoy letters
        // drawn from target words so higher worlds create subtle false-start visual complexity.
        val decoyAlphabet = buildString {
            for (placed in placedTargets) {
                append(placed.word)
            }
        }
        val decoyRatio = config.decoyFillRatio.coerceIn(0f, 0.65f)
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (board[r][c] == '\u0000') {
                    val useDecoy = decoyAlphabet.isNotEmpty() && rng.nextFloat() < decoyRatio
                    board[r][c] = if (useDecoy) {
                        decoyAlphabet[rng.nextInt(decoyAlphabet.length)]
                    } else {
                        WEIGHTED_FILL_ALPHABET[rng.nextInt(WEIGHTED_FILL_ALPHABET.length)]
                    }
                }
            }
        }

        // Choose 1-2 Magic Letter cells on placed target words (never on tutorial Level 1)
        val magicCells = mutableSetOf<GridPoint>()
        if (config.levelNumber >= 2 && placedTargets.isNotEmpty()) {
            val magicCount = if (gridSize >= 10) 2 else 1
            val shuffledTargets = placedTargets.shuffled(rng)
            for (i in 0 until minOf(magicCount, shuffledTargets.size)) {
                val cells = shuffledTargets[i].cells
                if (cells.isNotEmpty()) {
                    magicCells.add(cells[rng.nextInt(cells.size)])
                }
            }
        }

        // Preserve target list ordering matching config
        val orderedPlaced = config.targetWords.mapNotNull { target ->
            placedTargets.firstOrNull { it.word.equals(target.text, ignoreCase = true) }
        }

        return GeneratedPuzzle(
            config = config,
            gridSize = gridSize,
            grid = board.map { it.toList() },
            placedTargetWords = orderedPlaced,
            placedSecretWord = placedSecret,
            magicCells = magicCells,
            usedSeed = usedSeed
        )
    }

    private data class CandidatePlacement(
        val start: GridPoint,
        val direction: Direction,
        val cells: List<GridPoint>,
        val score: Int
    )

    private fun findBestPlacement(
        board: Array<CharArray>,
        gridSize: Int,
        word: String,
        directions: List<Direction>,
        diagonalBias: Int,
        reverseBias: Int,
        intersectionBias: Int,
        rng: Random
    ): CandidatePlacement? {
        val candidates = mutableListOf<CandidatePlacement>()
        val shuffledDirs = directions.shuffled(rng)

        for (dir in shuffledDirs) {
            for (r in 0 until gridSize) {
                val endR = r + dir.dr * (word.length - 1)
                if (endR !in 0 until gridSize) continue

                for (c in 0 until gridSize) {
                    val endC = c + dir.dc * (word.length - 1)
                    if (endC !in 0 until gridSize) continue

                    var valid = true
                    var intersections = 0
                    val cells = ArrayList<GridPoint>(word.length)

                    for (i in word.indices) {
                        val nr = r + dir.dr * i
                        val nc = c + dir.dc * i
                        val existing = board[nr][nc]
                        if (existing != '\u0000' && existing != word[i]) {
                            valid = false
                            break
                        }
                        if (existing == word[i]) {
                            intersections++
                        }
                        cells.add(GridPoint(nr, nc))
                    }

                    if (valid) {
                        // Scale directional variety & crossing density with the level's DifficultySystem biases
                        val diagBonus = if (dir.isDiagonal) diagonalBias else 1
                        val revBonus = if (dir.isReverse) reverseBias else 0
                        val intersectionScore = intersections * intersectionBias
                        val jitter = rng.nextInt(8)
                        candidates.add(
                            CandidatePlacement(
                                start = GridPoint(r, c),
                                direction = dir,
                                cells = cells,
                                score = intersectionScore + diagBonus + revBonus + jitter
                            )
                        )
                    }
                }
            }
        }

        if (candidates.isEmpty()) return null
        // Pick among top-scoring candidates for natural, varied layouts
        candidates.sortByDescending { it.score }
        val topSlice = minOf(6, candidates.size)
        return candidates[rng.nextInt(topSlice)]
    }

    private fun buildGuaranteedFallback(
        config: LevelConfig,
        gridSize: Int,
        targets: List<WordEntry>
    ): GeneratedPuzzle {
        val rng = Random(config.seed + 99991L)
        val board = Array(gridSize) { CharArray(gridSize) { WEIGHTED_FILL_ALPHABET[rng.nextInt(WEIGHTED_FILL_ALPHABET.length)] } }
        val placed = mutableListOf<PlacedWord>()
        val fittingTargets = targets.filter { it.text.length <= gridSize }.take(gridSize)

        fittingTargets.forEachIndexed { row, entry ->
            val word = entry.text.uppercase()
            val startCol = if (gridSize > word.length) rng.nextInt(gridSize - word.length + 1) else 0
            val cells = word.indices.map { i ->
                board[row][startCol + i] = word[i]
                GridPoint(row, startCol + i)
            }
            placed.add(
                PlacedWord(
                    entry = entry,
                    start = GridPoint(row, startCol),
                    direction = Direction.LEFT_TO_RIGHT,
                    cells = cells,
                    isGolden = config.goldenWordText?.equals(word, ignoreCase = true) == true
                )
            )
        }

        return GeneratedPuzzle(
            config = config,
            gridSize = gridSize,
            grid = board.map { it.toList() },
            placedTargetWords = placed,
            placedSecretWord = null,
            magicCells = emptySet(),
            usedSeed = config.seed + 99991L
        )
    }

    /**
     * Strict post-generation verification: every target word and secret word MUST match
     * the actual grid characters along contiguous straight-line coordinates within bounds.
     */
    fun validatePuzzle(puzzle: GeneratedPuzzle): Boolean {
        val n = puzzle.gridSize
        if (puzzle.grid.size != n || puzzle.grid.any { it.size != n }) return false
        if (puzzle.placedTargetWords.isEmpty()) return false

        for (placed in puzzle.placedTargetWords) {
            if (!validatePlacedWord(puzzle.grid, n, placed)) return false
        }
        puzzle.placedSecretWord?.let { secret ->
            if (!validatePlacedWord(puzzle.grid, n, secret)) return false
        }
        return true
    }

    private fun validatePlacedWord(grid: List<List<Char>>, n: Int, placed: PlacedWord): Boolean {
        val word = placed.word
        if (placed.cells.size != word.length) return false
        for (i in word.indices) {
            val pt = placed.cells[i]
            if (pt.row !in 0 until n || pt.col !in 0 until n) return false
            if (grid[pt.row][pt.col] != word[i]) return false
            if (i > 0) {
                val prev = placed.cells[i - 1]
                if (pt.row - prev.row != placed.direction.dr || pt.col - prev.col != placed.direction.dc) {
                    return false
                }
            }
        }
        return true
    }
}
