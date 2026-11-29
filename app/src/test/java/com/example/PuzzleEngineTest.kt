package com.example

import com.example.engine.Direction
import com.example.engine.GridPoint
import com.example.engine.LevelCatalog
import com.example.engine.PuzzleGenerator
import com.example.engine.SelectionOutcome
import com.example.engine.WordSelectionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PuzzleEngineTest {

    @Test
    fun all50HandcraftedLevelsGenerateValidDeterministicPuzzles() {
        val seenSignatures = mutableSetOf<String>()
        for (levelNum in 1..LevelCatalog.HANDCRAFTED_COUNT) {
            val config = LevelCatalog.getLevelConfig(levelNum)
            val puzzleA = PuzzleGenerator.generate(config)
            val puzzleB = PuzzleGenerator.generate(config)

            assertTrue("Level $levelNum must pass strict validation", PuzzleGenerator.validatePuzzle(puzzleA))
            assertEquals("Level $levelNum must be deterministic", puzzleA.grid, puzzleB.grid)
            assertEquals(
                "Level $levelNum must place all target words",
                config.targetWords.size,
                puzzleA.placedTargetWords.size
            )

            // Ensure levels are genuinely distinct, not identical copies
            val sig = puzzleA.grid.joinToString("") { it.joinToString("") }
            assertTrue("Level $levelNum should be unique", seenSignatures.add(sig))
        }
    }

    @Test
    fun scalable1000LevelRangeSupportsAllGridSizesUpTo18x18() {
        val sampleLevels = listOf(1, 15, 55, 150, 300, 500, 750, 900, 1000)
        for (lvl in sampleLevels) {
            val cfg = LevelCatalog.getLevelConfig(lvl)
            val puzzle = PuzzleGenerator.generate(cfg)
            assertTrue("Level $lvl failed validation", PuzzleGenerator.validatePuzzle(puzzle))
            assertTrue("Grid size must be within 6..18", puzzle.gridSize in 6..18)
        }
        val legendary = LevelCatalog.getLevelConfig(1000)
        assertTrue("Level 1000 should use a large grid (15 or 18)", legendary.gridSize >= 15)
    }

    @Test
    fun dailyMysteryIsDeterministicPerDate() {
        val dateA = LocalDate.of(2026, 11, 28)
        val dateB = LocalDate.of(2026, 11, 29)
        val p1 = PuzzleGenerator.generate(LevelCatalog.getDailyMysteryConfig(dateA))
        val p2 = PuzzleGenerator.generate(LevelCatalog.getDailyMysteryConfig(dateA))
        val p3 = PuzzleGenerator.generate(LevelCatalog.getDailyMysteryConfig(dateB))

        assertTrue(PuzzleGenerator.validatePuzzle(p1))
        assertEquals(p1.grid, p2.grid)
        assertNotEquals(p1.grid, p3.grid)
    }

    @Test
    fun allEightDirectionsPathSnappingWorksAccurately() {
        val center = GridPoint(5, 5)
        val expectedDirs = listOf(
            GridPoint(5, 8) to Direction.LEFT_TO_RIGHT,
            GridPoint(5, 2) to Direction.RIGHT_TO_LEFT,
            GridPoint(8, 5) to Direction.TOP_TO_BOTTOM,
            GridPoint(2, 5) to Direction.BOTTOM_TO_TOP,
            GridPoint(8, 8) to Direction.TOP_LEFT_TO_BOTTOM_RIGHT,
            GridPoint(2, 2) to Direction.BOTTOM_RIGHT_TO_TOP_LEFT,
            GridPoint(8, 2) to Direction.TOP_RIGHT_TO_BOTTOM_LEFT,
            GridPoint(2, 8) to Direction.BOTTOM_LEFT_TO_TOP_RIGHT
        )

        for ((target, dir) in expectedDirs) {
            val path = WordSelectionEngine.computeStraightLinePath(center, target, 10)
            assertEquals("Expected 4 cells for $dir", 4, path.size)
            assertTrue("Path for $dir must be valid straight line", WordSelectionEngine.isValidStraightPath(path, 10))
            assertEquals(center, path.first())
            assertEquals(target, path.last())
        }
    }

    @Test
    fun forwardReverseAndDuplicateWordDetectionBehavesProperly() {
        val config = LevelCatalog.getLevelConfig(12)
        val puzzle = PuzzleGenerator.generate(config)
        val firstPlaced = puzzle.placedTargetWords.first()

        // Forward selection succeeds
        val forwardResult = WordSelectionEngine.evaluateSelection(
            puzzle = puzzle,
            selectedCells = firstPlaced.cells,
            alreadyFoundWords = emptySet(),
            secretWordAlreadyFound = false,
            currentStreak = 0,
            triggeredMagicCells = emptySet()
        )
        assertTrue(forwardResult is SelectionOutcome.TargetWordFound)

        // Reverse drag across same letters also matches if not yet found
        val reverseResult = WordSelectionEngine.evaluateSelection(
            puzzle = puzzle,
            selectedCells = firstPlaced.cells.reversed(),
            alreadyFoundWords = emptySet(),
            secretWordAlreadyFound = false,
            currentStreak = 1,
            triggeredMagicCells = emptySet()
        )
        assertTrue(reverseResult is SelectionOutcome.TargetWordFound)

        // Duplicate selection is blocked from awarding points again
        val duplicateResult = WordSelectionEngine.evaluateSelection(
            puzzle = puzzle,
            selectedCells = firstPlaced.cells,
            alreadyFoundWords = setOf(firstPlaced.word),
            secretWordAlreadyFound = false,
            currentStreak = 2,
            triggeredMagicCells = emptySet()
        )
        assertTrue(duplicateResult is SelectionOutcome.AlreadyFound)
    }

    @Test
    fun invalidJaggedAndOutOfBoundsPathsAreRejected() {
        val jagged = listOf(GridPoint(0, 0), GridPoint(0, 1), GridPoint(1, 2))
        assertFalse(WordSelectionEngine.isValidStraightPath(jagged, 8))

        val disconnected = listOf(GridPoint(0, 0), GridPoint(0, 2))
        assertFalse(WordSelectionEngine.isValidStraightPath(disconnected, 8))

        val outOfBounds = listOf(GridPoint(7, 7), GridPoint(7, 8))
        assertFalse(WordSelectionEngine.isValidStraightPath(outOfBounds, 8))
    }

    @Test
    fun scoringAndStarThresholdsCalculateAccurately() {
        val config = LevelCatalog.getLevelConfig(1)
        val breakdown = WordSelectionEngine.calculateCompletionBreakdown(
            config = config,
            wordPoints = 180,
            streakBonus = 45,
            secretAndGoldenBonus = 0,
            hintsUsed = 0,
            wrongAttempts = 0,
            wordsFoundCount = 3,
            elapsedSeconds = 20,
            remainingTimerSeconds = null
        )
        assertEquals(3, breakdown.starsEarned)
        assertEquals(100, breakdown.accuracyPercent)
        assertTrue(breakdown.totalScore >= config.starThreeThreshold)
        assertTrue(breakdown.coinsEarned > 0)
        assertTrue(breakdown.xpEarned > 0)
    }

    @Test
    fun difficultySystemIncreasesGridSizeAndWordComplexityAcrossWorlds() {
        val worldProfiles = com.example.engine.DifficultySystem.worldProfiles
        assertEquals(10, worldProfiles.size)

        // Verify world profiles monotonically increase grid size, word count, and decoy fill ratio
        for (i in 1 until worldProfiles.size) {
            val prev = worldProfiles[i - 1]
            val curr = worldProfiles[i]
            assertTrue(
                "World ${curr.worldId} base grid (${curr.baseGridSize}) should exceed World ${prev.worldId} (${prev.baseGridSize})",
                curr.baseGridSize > prev.baseGridSize
            )
            assertTrue(
                "World ${curr.worldId} word count should increase over World ${prev.worldId}",
                curr.baseWordCount > prev.baseWordCount
            )
            assertTrue(
                "World ${curr.worldId} target avg word length should exceed World ${prev.worldId}",
                curr.targetAvgWordLength > prev.targetAvgWordLength
            )
            assertTrue(
                "World ${curr.worldId} decoy density should exceed World ${prev.worldId}",
                curr.decoyFillRatio > prev.decoyFillRatio
            )
        }

        // Verify actual generated levels across all 10 worlds increase grid size & linguistic complexity
        val worldAvgLengths = mutableListOf<Double>()
        val worldAvgComplexity = mutableListOf<Double>()
        val worldGridSizes = mutableListOf<Int>()

        for (worldId in 1..10) {
            val startLvl = (worldId - 1) * 100 + 1
            val midLvl = (worldId - 1) * 100 + 55
            val bossLvl = worldId * 100

            for (lvl in listOf(startLvl, midLvl, bossLvl)) {
                val cfg = LevelCatalog.getLevelConfig(lvl)
                val puzzle = PuzzleGenerator.generate(cfg)
                assertTrue("World $worldId level $lvl must validate", PuzzleGenerator.validatePuzzle(puzzle))
                assertEquals(
                    "World $worldId level $lvl must place all target words",
                    cfg.targetWords.size,
                    puzzle.placedTargetWords.size
                )
            }

            val midCfg = LevelCatalog.getLevelConfig(midLvl)
            worldGridSizes.add(midCfg.gridSize)
            worldAvgLengths.add(midCfg.targetWords.map { it.text.length }.average())
            worldAvgComplexity.add(
                midCfg.targetWords.map { com.example.engine.DifficultySystem.wordComplexityScore(it) }.average()
            )
        }

        // Grid size strictly grows across worlds (World 1 mid vs World 5 mid vs World 10 mid)
        assertTrue("World 1 grid (${worldGridSizes[0]}) < World 5 grid (${worldGridSizes[4]})", worldGridSizes[0] < worldGridSizes[4])
        assertTrue("World 5 grid (${worldGridSizes[4]}) < World 10 grid (${worldGridSizes[9]})", worldGridSizes[4] < worldGridSizes[9])

        // Word length & linguistic complexity grow significantly across worlds
        assertTrue("World 1 avg word length (${worldAvgLengths[0]}) < World 5 (${worldAvgLengths[4]})", worldAvgLengths[0] < worldAvgLengths[4])
        assertTrue("World 5 avg word length (${worldAvgLengths[4]}) < World 10 (${worldAvgLengths[9]})", worldAvgLengths[4] < worldAvgLengths[9])
        assertTrue("World 1 complexity (${worldAvgComplexity[0]}) < World 5 (${worldAvgComplexity[4]})", worldAvgComplexity[0] < worldAvgComplexity[4])
        assertTrue("World 5 complexity (${worldAvgComplexity[4]}) < World 10 (${worldAvgComplexity[9]})", worldAvgComplexity[4] < worldAvgComplexity[9])
    }
}
