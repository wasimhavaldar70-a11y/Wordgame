package com.example.engine

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt

sealed class SelectionOutcome {
    data class TargetWordFound(
        val placedWord: PlacedWord,
        val selectedCells: List<GridPoint>,
        val pointsAwarded: Int,
        val streakCount: Int,
        val streakBonus: Int,
        val triggeredMagicLetter: Boolean,
        val isDiagonal: Boolean,
        val isGolden: Boolean
    ) : SelectionOutcome()

    data class SecretWordFound(
        val placedWord: PlacedWord,
        val selectedCells: List<GridPoint>,
        val bonusPoints: Int,
        val bonusCoins: Int
    ) : SelectionOutcome()

    data class AlreadyFound(val word: String) : SelectionOutcome()
    data object Invalid : SelectionOutcome()
}

/**
 * Handles 8-direction ray-locked finger-drag selection, reverse word matching,
 * duplicate prevention, and score/star calculation.
 */
object WordSelectionEngine {

    /**
     * Snaps a drag gesture from [start] toward [current] onto the nearest of the 8 straight compass lines
     * (horizontal, vertical, or 45-degree diagonal) so diagonal swiping feels effortless and never selects
     * jagged or disconnected cells.
     */
    fun computeStraightLinePath(
        start: GridPoint,
        current: GridPoint,
        gridSize: Int
    ): List<GridPoint> {
        if (start.row !in 0 until gridSize || start.col !in 0 until gridSize) return emptyList()
        if (start == current) return listOf(start)

        val dRow = current.row - start.row
        val dCol = current.col - start.col

        // Snap angle to nearest 45-degree sector (8 directions)
        val angleDeg = Math.toDegrees(atan2(dRow.toDouble(), dCol.toDouble()))
        val snappedSector = ((angleDeg / 45.0).roundToInt() + 8) % 8
        val (stepR, stepC) = when (snappedSector) {
            0 -> 0 to 1    // East (L -> R)
            1 -> 1 to 1    // South-East
            2 -> 1 to 0    // South (T -> B)
            3 -> 1 to -1   // South-West
            4 -> 0 to -1   // West (R -> L)
            5 -> -1 to -1  // North-West
            6 -> -1 to 0   // North (B -> T)
            else -> -1 to 1 // North-East
        }

        // Distance along the snapped ray
        val steps = if (stepR != 0 && stepC != 0) {
            // For diagonal, project onto the diagonal axis cleanly
            val proj = ((dRow * stepR + dCol * stepC) / 2.0).roundToInt()
            max(1, proj)
        } else {
            max(abs(dRow * stepR), abs(dCol * stepC))
        }

        val path = ArrayList<GridPoint>(steps + 1)
        for (i in 0..steps) {
            val r = start.row + stepR * i
            val c = start.col + stepC * i
            if (r !in 0 until gridSize || c !in 0 until gridSize) break
            path.add(GridPoint(r, c))
        }
        return path
    }

    /**
     * Validates that a manually provided cell list forms a contiguous straight line
     * in one of the 8 valid directions within bounds.
     */
    fun isValidStraightPath(cells: List<GridPoint>, gridSize: Int): Boolean {
        if (cells.size < 2) return false
        if (cells.any { it.row !in 0 until gridSize || it.col !in 0 until gridSize }) return false
        val dr = cells[1].row - cells[0].row
        val dc = cells[1].col - cells[0].col
        if (abs(dr) > 1 || abs(dc) > 1 || (dr == 0 && dc == 0)) return false
        for (i in 2 until cells.size) {
            if (cells[i].row - cells[i - 1].row != dr || cells[i].col - cells[i - 1].col != dc) {
                return false
            }
        }
        return true
    }

    fun extractWord(grid: List<List<Char>>, cells: List<GridPoint>): String {
        val sb = StringBuilder(cells.size)
        for (pt in cells) {
            sb.append(grid[pt.row][pt.col])
        }
        return sb.toString()
    }

    /**
     * Evaluates a completed drag path against target words & secret word.
     * Supports both forward and reverse dragging across the same letters.
     */
    fun evaluateSelection(
        puzzle: GeneratedPuzzle,
        selectedCells: List<GridPoint>,
        alreadyFoundWords: Set<String>,
        secretWordAlreadyFound: Boolean,
        currentStreak: Int,
        triggeredMagicCells: Set<GridPoint>,
        scoring: ScoringConfig = ScoringConfig()
    ): SelectionOutcome {
        if (!isValidStraightPath(selectedCells, puzzle.gridSize)) {
            return SelectionOutcome.Invalid
        }

        val forwardText = extractWord(puzzle.grid, selectedCells)
        val reverseText = forwardText.reversed()

        // 1. Check target words (either forward or reversed drag on matching text)
        val matchedTarget = puzzle.placedTargetWords.firstOrNull { placed ->
            placed.word.equals(forwardText, ignoreCase = true) ||
                placed.word.equals(reverseText, ignoreCase = true)
        }

        if (matchedTarget != null) {
            if (alreadyFoundWords.contains(matchedTarget.word)) {
                return SelectionOutcome.AlreadyFound(matchedTarget.word)
            }

            val nextStreak = currentStreak + 1
            val basePoints = scoring.basePointsForLength(matchedTarget.word.length)
            val streakBonus = if (nextStreak >= 2) (nextStreak - 1) * 15 else 0
            val goldenBonus = if (matchedTarget.isGolden) scoring.goldenWordBonusPoints else 0

            val freshMagicHit = selectedCells.any { it in puzzle.magicCells && it !in triggeredMagicCells }
            val magicBonus = if (freshMagicHit) scoring.magicLetterBonusPoints else 0

            val dr = selectedCells.last().row - selectedCells.first().row
            val dc = selectedCells.last().col - selectedCells.first().col
            val isDiagonal = dr != 0 && dc != 0

            return SelectionOutcome.TargetWordFound(
                placedWord = matchedTarget,
                selectedCells = selectedCells,
                pointsAwarded = basePoints + goldenBonus + magicBonus,
                streakCount = nextStreak,
                streakBonus = streakBonus,
                triggeredMagicLetter = freshMagicHit,
                isDiagonal = isDiagonal,
                isGolden = matchedTarget.isGolden
            )
        }

        // 2. Check hidden Secret Bonus Word
        val secret = puzzle.placedSecretWord
        if (secret != null && (secret.word.equals(forwardText, ignoreCase = true) ||
                secret.word.equals(reverseText, ignoreCase = true))
        ) {
            if (secretWordAlreadyFound) {
                return SelectionOutcome.AlreadyFound(secret.word)
            }
            return SelectionOutcome.SecretWordFound(
                placedWord = secret,
                selectedCells = selectedCells,
                bonusPoints = scoring.secretWordBonusPoints,
                bonusCoins = 40
            )
        }

        return SelectionOutcome.Invalid
    }

    fun calculateCompletionBreakdown(
        config: LevelConfig,
        wordPoints: Int,
        streakBonus: Int,
        secretAndGoldenBonus: Int,
        hintsUsed: Int,
        wrongAttempts: Int,
        wordsFoundCount: Int,
        elapsedSeconds: Int,
        remainingTimerSeconds: Int?,
        scoring: ScoringConfig = ScoringConfig()
    ): ScoreBreakdown {
        val completionBonus = (scoring.completionBonus * config.difficulty.multiplier).roundToInt()
        val perfectBonus = if (hintsUsed == 0) scoring.perfectNoHintBonus else 0
        val speedBonus = when {
            remainingTimerSeconds != null && remainingTimerSeconds > 0 ->
                remainingTimerSeconds * scoring.speedBonusPerSec
            elapsedSeconds in 1..45 -> (45 - elapsedSeconds) * 2
            else -> 0
        }

        val totalScore = wordPoints + streakBonus + completionBonus + perfectBonus + speedBonus + secretAndGoldenBonus

        val stars = when {
            totalScore >= config.starThreeThreshold || (hintsUsed == 0 && wrongAttempts <= 1) -> 3
            totalScore >= config.starTwoThreshold -> 2
            else -> 1
        }

        val totalAttempts = max(1, wordsFoundCount + wrongAttempts)
        val accuracy = ((wordsFoundCount.toFloat() / totalAttempts.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val baseCoins = 25 + (config.gridSize * 2) + if (config.isBossLevel) 75 else 0
        val starCoins = if (stars == 3) 20 else if (stars == 2) 10 else 0
        val coinsEarned = baseCoins + starCoins + if (config.gameMode == GameMode.DAILY_MYSTERY) 50 else 0

        val xpEarned = (totalScore / 4).coerceAtLeast(35) + if (config.isBossLevel) 60 else 0

        return ScoreBreakdown(
            wordPoints = wordPoints,
            streakBonus = streakBonus,
            completionBonus = completionBonus,
            perfectNoHintBonus = perfectBonus,
            speedBonus = speedBonus,
            secretAndGoldenBonus = secretAndGoldenBonus,
            totalScore = totalScore,
            starsEarned = stars,
            coinsEarned = coinsEarned,
            xpEarned = xpEarned,
            accuracyPercent = accuracy
        )
    }
}
