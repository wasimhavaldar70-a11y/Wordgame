package com.example.engine

import java.time.LocalDate
import kotlin.random.Random

/**
 * Scalable 1,000-level progression catalog across 10 themed Worlds.
 * Levels 1..50 are individually crafted with progressive mechanics, tutorials, Word Rush, and Boss Challenges.
 * Levels 51..1000 are deterministically generated with unique seeds, categories, and escalating grids up to 18x18.
 */
object LevelCatalog {

    const val TOTAL_LEVELS = 1000
    const val HANDCRAFTED_COUNT = 50

    private data class HandcraftedBlueprint(
        val levelNumber: Int,
        val title: String,
        val category: WordCategory,
        val gridSize: Int,
        val wordCount: Int,
        val directions: List<Direction>,
        val difficulty: DifficultyLevel,
        val timerSeconds: Int? = null,
        val isBoss: Boolean = false,
        val tutorialTip: String? = null,
        val hasGoldenWord: Boolean = false,
        val hasSecretWord: Boolean = false
    )

    private val handcraftedBlueprints: List<HandcraftedBlueprint> = listOf(
        // Levels 1-10: Beginner (6x6, 3-4 short words, H & V initially, guided tutorials)
        HandcraftedBlueprint(1, "Morning Dew", WordCategory.NATURE, 6, 3, Direction.BASIC_HV, DifficultyLevel.BEGINNER, tutorialTip = "Drag your finger across letters horizontally or vertically to find each word!"),
        HandcraftedBlueprint(2, "Woodland Pals", WordCategory.ANIMALS, 6, 3, Direction.BASIC_HV, DifficultyLevel.BEGINNER, tutorialTip = "Look for glowing Magic Letters! Include one in a word for bonus sparkles!"),
        HandcraftedBlueprint(3, "Orchard Basket", WordCategory.FRUITS, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER, tutorialTip = "Find consecutive words without mistakes to build a blazing Word Streak!", hasGoldenWord = true),
        HandcraftedBlueprint(4, "Garden Crunch", WordCategory.VEGETABLES, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER),
        HandcraftedBlueprint(5, "Starry Peek", WordCategory.SPACE, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER, hasSecretWord = true),
        HandcraftedBlueprint(6, "Tasty Treats", WordCategory.FOOD, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER, hasGoldenWord = true),
        HandcraftedBlueprint(7, "Tech Sparks", WordCategory.TECHNOLOGY, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER),
        HandcraftedBlueprint(8, "Tiny Wonders", WordCategory.SCIENCE, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER, hasSecretWord = true),
        HandcraftedBlueprint(9, "Happy Words", WordCategory.ENGLISH_VOCABULARY, 6, 4, Direction.BASIC_HV, DifficultyLevel.BEGINNER, hasGoldenWord = true),
        HandcraftedBlueprint(10, "Valley Rush Boss", WordCategory.NATURE, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, timerSeconds = 120, isBoss = true, tutorialTip = "Boss Challenge! Watch out—words can now hide DIAGONALLY too!", hasGoldenWord = true, hasSecretWord = true),

        // Levels 11-25: Easy (8x8, 5-6 words, Diagonal directions unlocked!)
        HandcraftedBlueprint(11, "River Bend", WordCategory.NATURE, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, tutorialTip = "Diagonal paths unlocked! Try swiping corner-to-corner."),
        HandcraftedBlueprint(12, "Safari Trail", WordCategory.ANIMALS, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(13, "Citrus Grove", WordCategory.FRUITS, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(14, "City Lights", WordCategory.CITIES, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY),
        HandcraftedBlueprint(15, "World Stamps", WordCategory.COUNTRIES, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(16, "Game On!", WordCategory.SPORTS, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY),
        HandcraftedBlueprint(17, "Kitchen Joy", WordCategory.FOOD, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(18, "Dream Jobs", WordCategory.PROFESSIONS, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY),
        HandcraftedBlueprint(19, "Smart Minds", WordCategory.EDUCATION, 8, 5, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(20, "Speed Bloom", WordCategory.NATURE, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, timerSeconds = 120, isBoss = true, hasGoldenWord = true, hasSecretWord = true),
        HandcraftedBlueprint(21, "Cosmic Orbit", WordCategory.SPACE, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY),
        HandcraftedBlueprint(22, "Ancient Gold", WordCategory.HISTORY, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(23, "Inside You", WordCategory.HUMAN_BODY, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY),
        HandcraftedBlueprint(24, "Open Roads", WordCategory.VEHICLES, 8, 6, Direction.FORWARD_WITH_DIAGONAL, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(25, "Invention Boss", WordCategory.FAMOUS_INVENTIONS, 9, 6, Direction.ALL_EIGHT, DifficultyLevel.NORMAL, isBoss = true, tutorialTip = "Reverse directions unlocked! Words can also run backwards!", hasGoldenWord = true, hasSecretWord = true),

        // Levels 26-50: Late World 1 ramp (7x7 and 8x8, 5-6 words, reverse & diagonal intro, ending with 9x9 World 1 Grand Boss)
        HandcraftedBlueprint(26, "Hidden Trails", WordCategory.TRAVEL, 8, 5, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(27, "Crystal Quest", WordCategory.GENERAL_KNOWLEDGE, 8, 5, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(28, "Bright Minds", WordCategory.ENGLISH_VOCABULARY, 8, 5, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(29, "Wild Canopy", WordCategory.ANIMALS, 8, 5, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(30, "Timed Harvest", WordCategory.FRUITS, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, timerSeconds = 135, isBoss = true, hasGoldenWord = true),
        HandcraftedBlueprint(31, "Earth Harvest", WordCategory.VEGETABLES, 8, 5, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(32, "Atlas Journey", WordCategory.COUNTRIES, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(33, "Skyline Tour", WordCategory.CITIES, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(34, "Champion Arena", WordCategory.SPORTS, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(35, "Digital Pulse", WordCategory.TECHNOLOGY, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(36, "Lab Discovery", WordCategory.SCIENCE, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(37, "Emerald Falls", WordCategory.NATURE, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(38, "Feast Table", WordCategory.FOOD, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(39, "Guild Masters", WordCategory.PROFESSIONS, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(40, "Scholar Rush", WordCategory.EDUCATION, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.NORMAL, timerSeconds = 140, isBoss = true, hasGoldenWord = true, hasSecretWord = true),
        HandcraftedBlueprint(41, "Nebula Drift", WordCategory.SPACE, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(42, "Pharaoh's Seal", WordCategory.HISTORY, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(43, "Vital Spark", WordCategory.HUMAN_BODY, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(44, "Compass Rose", WordCategory.TRAVEL, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(45, "Turbo Fleet", WordCategory.VEHICLES, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(46, "Eureka Sparks", WordCategory.FAMOUS_INVENTIONS, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(47, "Mythic Hoard", WordCategory.GENERAL_KNOWLEDGE, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasSecretWord = true),
        HandcraftedBlueprint(48, "Luminous Words", WordCategory.ENGLISH_VOCABULARY, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY, hasGoldenWord = true),
        HandcraftedBlueprint(49, "Jungle Echoes", WordCategory.ANIMALS, 8, 6, Direction.ALL_EIGHT, DifficultyLevel.EASY),
        HandcraftedBlueprint(50, "Valley Grand Boss", WordCategory.NATURE, 9, 7, Direction.ALL_EIGHT, DifficultyLevel.NORMAL, timerSeconds = 150, isBoss = true, hasGoldenWord = true, hasSecretWord = true)
    )

    fun getLevelConfig(levelNumber: Int): LevelConfig {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        val world = WorldCatalog.worldForLevel(clamped)
        val seed = clamped * 104729L + world.id * 31337L

        val blueprint = handcraftedBlueprints.firstOrNull { it.levelNumber == clamped }
        if (blueprint != null) {
            val baseSpec = DifficultySystem.specForCampaignLevel(clamped, isBossOverride = blueprint.isBoss)
            val handcraftedMaxLen = minOf(
                blueprint.gridSize,
                when {
                    blueprint.gridSize <= 6 -> 5
                    blueprint.gridSize <= 7 -> 6
                    blueprint.gridSize <= 8 -> 6
                    else -> 7
                }
            )
            val handcraftedMinLen = if (blueprint.levelNumber <= 10) 3 else 4
            val handcraftedTiers = when (blueprint.difficulty) {
                DifficultyLevel.BEGINNER -> setOf(DifficultyLevel.BEGINNER)
                DifficultyLevel.EASY -> setOf(DifficultyLevel.BEGINNER, DifficultyLevel.EASY)
                else -> setOf(DifficultyLevel.EASY, DifficultyLevel.NORMAL)
            }
            val effectiveSpec = baseSpec.copy(
                gridSize = blueprint.gridSize,
                wordCount = blueprint.wordCount,
                minWordLength = handcraftedMinLen,
                maxWordLength = handcraftedMaxLen,
                targetAvgWordLength = if (blueprint.levelNumber <= 10) 4.0f else if (blueprint.levelNumber <= 25) 4.8f else 5.2f,
                allowedWordDifficulties = handcraftedTiers,
                allowedDirections = blueprint.directions,
                difficulty = blueprint.difficulty,
                complexityTierLabel = if (blueprint.isBoss) "${blueprint.difficulty.label} Boss" else blueprint.difficulty.label,
                timerSeconds = blueprint.timerSeconds
            )
            return buildFromSpec(
                levelNumber = blueprint.levelNumber,
                world = world,
                title = blueprint.title,
                category = blueprint.category,
                spec = effectiveSpec,
                seed = seed,
                isBoss = blueprint.isBoss,
                tutorialTip = blueprint.tutorialTip,
                hasGolden = blueprint.hasGoldenWord,
                hasSecret = blueprint.hasSecretWord
            )
        }

        // World-driven DifficultySystem progression for Levels 51..1000
        val isBoss = clamped % 25 == 0
        val spec = DifficultySystem.specForCampaignLevel(clamped, isBossOverride = isBoss)
        val category = when (clamped % 3) {
            0 -> world.primaryCategory
            1 -> world.secondaryCategory
            else -> WordCategory.entries[(clamped + world.id) % WordCategory.entries.size]
        }

        return buildFromSpec(
            levelNumber = clamped,
            world = world,
            title = if (isBoss) "${world.name} Boss" else "${world.name} #${clamped - world.levelStart + 1}",
            category = category,
            spec = spec,
            seed = seed,
            isBoss = isBoss,
            tutorialTip = null,
            hasGolden = clamped % 2 == 0,
            hasSecret = clamped % 3 == 0
        )
    }

    /**
     * Generates the Daily Mystery puzzle deterministically for a given calendar date
     * so all players globally get the exact same grid & word set!
     */
    fun getDailyMysteryConfig(date: LocalDate = LocalDate.now()): LevelConfig {
        val dayKey = date.year * 10000L + date.monthValue * 100L + date.dayOfMonth
        val seed = dayKey * 8191L + 424242L
        val category = WordCategory.entries[(dayKey % WordCategory.entries.size).toInt()]
        val world = WorldCatalog.worlds[(dayKey % WorldCatalog.worlds.size).toInt()]
        val baseSpec = DifficultySystem.specForCampaignLevel(350, isBossOverride = false).copy(
            gridSize = 10,
            wordCount = 7,
            minWordLength = 4,
            maxWordLength = 8,
            targetAvgWordLength = 6.0f,
            allowedWordDifficulties = setOf(DifficultyLevel.EASY, DifficultyLevel.NORMAL, DifficultyLevel.HARD),
            difficulty = DifficultyLevel.NORMAL,
            complexityTierLabel = "Daily Mystery",
            timerSeconds = null
        )

        return buildFromSpec(
            levelNumber = 0,
            world = world,
            title = "Daily Mystery · ${date.month.name.take(3)} ${date.dayOfMonth}",
            category = category,
            spec = baseSpec,
            seed = seed,
            isBoss = false,
            tutorialTip = "Today's global Daily Mystery! Everyone plays this exact puzzle.",
            hasGolden = true,
            hasSecret = true,
            gameMode = GameMode.DAILY_MYSTERY
        )
    }

    /**
     * Generates a timed Word Rush challenge (60s, 120s, or 180s).
     */
    fun getWordRushConfig(durationSeconds: Int, runIndex: Int = 0): LevelConfig {
        val seed = System.currentTimeMillis() / 1000L + runIndex * 997L + durationSeconds * 31L
        val (refLevel, gridSize, wordCount, difficulty) = when {
            durationSeconds <= 60 -> Quad(120, 8, 5, DifficultyLevel.EASY)
            durationSeconds <= 120 -> Quad(350, 10, 7, DifficultyLevel.NORMAL)
            else -> Quad(550, 12, 9, DifficultyLevel.HARD)
        }
        val category = WordCategory.entries[(seed % WordCategory.entries.size).toInt().coerceIn(0, WordCategory.entries.lastIndex)]
        val world = WorldCatalog.worlds[(durationSeconds / 60) % WorldCatalog.worlds.size]
        val spec = DifficultySystem.specForCampaignLevel(refLevel, isBossOverride = false).copy(
            gridSize = gridSize,
            wordCount = wordCount,
            difficulty = difficulty,
            complexityTierLabel = "Word Rush · ${difficulty.label}",
            timerSeconds = durationSeconds
        )

        return buildFromSpec(
            levelNumber = -durationSeconds,
            world = world,
            title = "Word Rush · ${durationSeconds}s",
            category = category,
            spec = spec,
            seed = seed,
            isBoss = false,
            tutorialTip = "Beat the clock! Find all $wordCount words before ${durationSeconds}s runs out!",
            hasGolden = true,
            hasSecret = true,
            gameMode = GameMode.WORD_RUSH
        )
    }

    /**
     * Standalone Boss Word Challenge (larger 13x13 or 16x16 grid with Expert/Legendary vocabulary).
     */
    fun getBossChallengeConfig(tier: Int = 1): LevelConfig {
        val refLevel = if (tier <= 1) 650 else 950
        val gridSize = if (tier <= 1) 13 else 16
        val wordCount = if (tier <= 1) 10 else 13
        val seed = 777000L + tier * 54321L + LocalDate.now().dayOfYear * 17L
        val category = WordCategory.entries[(tier * 3 + LocalDate.now().dayOfYear) % WordCategory.entries.size]
        val world = WorldCatalog.worlds[(tier + 3) % WorldCatalog.worlds.size]
        val spec = DifficultySystem.specForCampaignLevel(refLevel, isBossOverride = true).copy(
            gridSize = gridSize,
            wordCount = wordCount,
            difficulty = if (tier <= 1) DifficultyLevel.EXPERT else DifficultyLevel.LEGENDARY,
            complexityTierLabel = if (tier <= 1) "Expert Boss" else "Legendary Boss",
            timerSeconds = if (tier <= 1) 180 else 220
        )

        return buildFromSpec(
            levelNumber = -900 - tier,
            world = world,
            title = "Boss Gauntlet · Tier $tier",
            category = category,
            spec = spec,
            seed = seed,
            isBoss = true,
            tutorialTip = "Boss Word Challenge! Conquer the giant ${gridSize}×${gridSize} board for double rewards!",
            hasGolden = true,
            hasSecret = true,
            gameMode = GameMode.BOSS_CHALLENGE
        )
    }

    private fun buildFromSpec(
        levelNumber: Int,
        world: WorldThemeInfo,
        title: String,
        category: WordCategory,
        spec: LevelDifficultySpec,
        seed: Long,
        isBoss: Boolean,
        tutorialTip: String?,
        hasGolden: Boolean,
        hasSecret: Boolean,
        gameMode: GameMode = GameMode.CAMPAIGN
    ): LevelConfig {
        val rng = Random(seed)
        val pool = WordDictionary.wordsForDifficulty(
            category = category,
            secondaryCategory = world.secondaryCategory,
            spec = spec,
            desiredCount = spec.wordCount,
            rng = rng
        )

        val targets = pool.take(spec.wordCount)
        val secretWord = if (hasSecret) {
            pool.drop(spec.wordCount).firstOrNull { it.text.length in maxOf(4, spec.minWordLength)..spec.maxWordLength }
        } else null

        val goldenWordText = if (hasGolden && targets.size >= 2) {
            targets.maxByOrNull { DifficultySystem.wordComplexityScore(it) }?.text
        } else null

        // Assign a Hidden Treasure collectible letter on every 2nd campaign level
        val treasureLetter = if (gameMode == GameMode.CAMPAIGN && levelNumber > 0 && levelNumber % 2 == 0) {
            val treasure = WorldCatalog.TREASURE_WORD
            treasure[((levelNumber / 2) - 1) % treasure.length]
        } else null

        val baseWordPoints = targets.sumOf { ScoringConfig().basePointsForLength(it.text.length) }
        val starTwo = baseWordPoints + 120
        val starThree = baseWordPoints + 250

        return LevelConfig(
            levelNumber = levelNumber,
            worldId = world.id,
            title = title,
            category = category,
            gridSize = spec.gridSize,
            targetWords = targets,
            secretWord = secretWord,
            goldenWordText = goldenWordText,
            allowedDirections = spec.allowedDirections,
            difficulty = spec.difficulty,
            timerSeconds = spec.timerSeconds,
            seed = seed,
            isBossLevel = isBoss,
            tutorialTip = tutorialTip,
            treasureLetter = treasureLetter,
            starTwoThreshold = starTwo,
            starThreeThreshold = starThree,
            gameMode = gameMode,
            complexityTierLabel = spec.complexityTierLabel,
            decoyFillRatio = spec.decoyFillRatio,
            diagonalBias = spec.diagonalBias,
            reverseBias = spec.reverseBias,
            intersectionBias = spec.intersectionBias
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
