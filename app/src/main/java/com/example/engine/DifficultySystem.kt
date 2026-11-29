package com.example.engine

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/**
 * Defines how grid size, vocabulary complexity, directional challenge, and decoy letter
 * density escalate for each of the 10 Worlds in Word Hunt.
 */
data class WorldDifficultyProfile(
    val worldId: Int,
    val tier: DifficultyLevel,
    val tierLabel: String,
    val tierEmoji: String,
    val badgeColor: Color,
    val baseGridSize: Int,
    val maxGridSize: Int,
    val bossGridSize: Int,
    val baseWordCount: Int,
    val maxWordCount: Int,
    val minWordLength: Int,
    val maxWordLength: Int,
    val targetAvgWordLength: Float,
    val allowedWordDifficulties: Set<DifficultyLevel>,
    val minHighComplexityRatio: Float,
    val allowedDirections: List<Direction>,
    val diagonalBias: Int,
    val reverseBias: Int,
    val intersectionBias: Int,
    val decoyFillRatio: Float,
    val directionSummary: String
) {
    val gridRangeLabel: String
        get() = if (baseGridSize == maxGridSize) "${baseGridSize}×${baseGridSize}" else "${baseGridSize}×${baseGridSize}–${maxGridSize}×${maxGridSize}"

    val wordLengthLabel: String
        get() = "${minWordLength}–${maxWordLength} letters"
}

/**
 * Concrete difficulty parameters computed for a specific level within a world.
 */
data class LevelDifficultySpec(
    val worldProfile: WorldDifficultyProfile,
    val levelNumber: Int,
    val progressInWorld: Float,
    val gridSize: Int,
    val wordCount: Int,
    val minWordLength: Int,
    val maxWordLength: Int,
    val targetAvgWordLength: Float,
    val allowedWordDifficulties: Set<DifficultyLevel>,
    val minHighComplexityRatio: Float,
    val allowedDirections: List<Direction>,
    val difficulty: DifficultyLevel,
    val complexityTierLabel: String,
    val diagonalBias: Int,
    val reverseBias: Int,
    val intersectionBias: Int,
    val decoyFillRatio: Float,
    val timerSeconds: Int?
)

/**
 * Centralized Difficulty System that scales grid dimensions, word length, vocabulary
 * complexity, directional challenge, and decoy letter pressure monotonically from
 * World 1 (Nature Valley) through World 10 (Legendary Universe).
 */
object DifficultySystem {

    private val rareLetters = setOf('Q', 'Z', 'X', 'J', 'K', 'V', 'W', 'Y')
    private val uncommonLetters = setOf('B', 'C', 'F', 'G', 'H', 'M', 'P')

    val worldProfiles: List<WorldDifficultyProfile> = listOf(
        // World 1: Nature Valley — Friendly onboarding from 6x6 beginner grids up to 8x8 easy grids
        WorldDifficultyProfile(
            worldId = 1,
            tier = DifficultyLevel.BEGINNER,
            tierLabel = "Beginner",
            tierEmoji = "🌱",
            badgeColor = Color(0xFF10B981),
            baseGridSize = 6,
            maxGridSize = 8,
            bossGridSize = 9,
            baseWordCount = 3,
            maxWordCount = 6,
            minWordLength = 3,
            maxWordLength = 6,
            targetAvgWordLength = 4.3f,
            allowedWordDifficulties = setOf(DifficultyLevel.BEGINNER, DifficultyLevel.EASY),
            minHighComplexityRatio = 0.0f,
            allowedDirections = Direction.FORWARD_WITH_DIAGONAL,
            diagonalBias = 2,
            reverseBias = 0,
            intersectionBias = 8,
            decoyFillRatio = 0.0f,
            directionSummary = "H & V → Diagonal"
        ),
        // World 2: Animal Kingdom — 8x8 to 9x9 grids, 5-7 words, forward + diagonal + gentle reverse
        WorldDifficultyProfile(
            worldId = 2,
            tier = DifficultyLevel.EASY,
            tierLabel = "Easy",
            tierEmoji = "🐾",
            badgeColor = Color(0xFF22C55E),
            baseGridSize = 8,
            maxGridSize = 9,
            bossGridSize = 10,
            baseWordCount = 5,
            maxWordCount = 7,
            minWordLength = 4,
            maxWordLength = 7,
            targetAvgWordLength = 5.2f,
            allowedWordDifficulties = setOf(DifficultyLevel.EASY, DifficultyLevel.NORMAL),
            minHighComplexityRatio = 0.25f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 4,
            reverseBias = 2,
            intersectionBias = 10,
            decoyFillRatio = 0.08f,
            directionSummary = "8-Way Intro"
        ),
        // World 3: Ocean Mystery — 9x9 to 10x10 grids, 6-8 words, full 8 directions
        WorldDifficultyProfile(
            worldId = 3,
            tier = DifficultyLevel.NORMAL,
            tierLabel = "Normal",
            tierEmoji = "🌊",
            badgeColor = Color(0xFF0EA5E9),
            baseGridSize = 9,
            maxGridSize = 10,
            bossGridSize = 11,
            baseWordCount = 6,
            maxWordCount = 8,
            minWordLength = 4,
            maxWordLength = 8,
            targetAvgWordLength = 5.8f,
            allowedWordDifficulties = setOf(DifficultyLevel.EASY, DifficultyLevel.NORMAL, DifficultyLevel.HARD),
            minHighComplexityRatio = 0.35f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 5,
            reverseBias = 3,
            intersectionBias = 12,
            decoyFillRatio = 0.14f,
            directionSummary = "All 8 Directions"
        ),
        // World 4: Ancient Egypt — 10x10 to 11x11 grids, 7-9 words, richer themed vocabulary
        WorldDifficultyProfile(
            worldId = 4,
            tier = DifficultyLevel.NORMAL,
            tierLabel = "Normal+",
            tierEmoji = "🏺",
            badgeColor = Color(0xFFF59E0B),
            baseGridSize = 10,
            maxGridSize = 11,
            bossGridSize = 12,
            baseWordCount = 7,
            maxWordCount = 9,
            minWordLength = 5,
            maxWordLength = 9,
            targetAvgWordLength = 6.3f,
            allowedWordDifficulties = setOf(DifficultyLevel.NORMAL, DifficultyLevel.HARD),
            minHighComplexityRatio = 0.45f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 6,
            reverseBias = 4,
            intersectionBias = 14,
            decoyFillRatio = 0.20f,
            directionSummary = "8-Way + Reverse"
        ),
        // World 5: Space Explorer — 11x11 to 12x12 grids, 8-10 words, Hard tier begins
        WorldDifficultyProfile(
            worldId = 5,
            tier = DifficultyLevel.HARD,
            tierLabel = "Hard",
            tierEmoji = "🚀",
            badgeColor = Color(0xFFF97316),
            baseGridSize = 11,
            maxGridSize = 12,
            bossGridSize = 13,
            baseWordCount = 8,
            maxWordCount = 10,
            minWordLength = 5,
            maxWordLength = 10,
            targetAvgWordLength = 6.9f,
            allowedWordDifficulties = setOf(DifficultyLevel.NORMAL, DifficultyLevel.HARD, DifficultyLevel.EXPERT),
            minHighComplexityRatio = 0.55f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 7,
            reverseBias = 5,
            intersectionBias = 15,
            decoyFillRatio = 0.26f,
            directionSummary = "8-Way + Decoys"
        ),
        // World 6: Fantasy Kingdom — 12x12 to 13x13 grids, 9-11 words, tricky multi-syllable words
        WorldDifficultyProfile(
            worldId = 6,
            tier = DifficultyLevel.HARD,
            tierLabel = "Hard+",
            tierEmoji = "🐉",
            badgeColor = Color(0xFFEF4444),
            baseGridSize = 12,
            maxGridSize = 13,
            bossGridSize = 14,
            baseWordCount = 9,
            maxWordCount = 11,
            minWordLength = 5,
            maxWordLength = 11,
            targetAvgWordLength = 7.3f,
            allowedWordDifficulties = setOf(DifficultyLevel.HARD, DifficultyLevel.EXPERT),
            minHighComplexityRatio = 0.65f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 8,
            reverseBias = 6,
            intersectionBias = 16,
            decoyFillRatio = 0.32f,
            directionSummary = "Dense 8-Way"
        ),
        // World 7: World Explorer — 13x13 to 14x14 grids, 10-12 words, Expert tier
        WorldDifficultyProfile(
            worldId = 7,
            tier = DifficultyLevel.EXPERT,
            tierLabel = "Expert",
            tierEmoji = "🧭",
            badgeColor = Color(0xFFEC4899),
            baseGridSize = 13,
            maxGridSize = 14,
            bossGridSize = 15,
            baseWordCount = 10,
            maxWordCount = 12,
            minWordLength = 6,
            maxWordLength = 12,
            targetAvgWordLength = 7.8f,
            allowedWordDifficulties = setOf(DifficultyLevel.HARD, DifficultyLevel.EXPERT, DifficultyLevel.LEGENDARY),
            minHighComplexityRatio = 0.72f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 9,
            reverseBias = 7,
            intersectionBias = 18,
            decoyFillRatio = 0.38f,
            directionSummary = "Expert 8-Way"
        ),
        // World 8: Technology City — 14x14 to 15x15 grids, 11-13 words, high-complexity vocabulary
        WorldDifficultyProfile(
            worldId = 8,
            tier = DifficultyLevel.EXPERT,
            tierLabel = "Expert+",
            tierEmoji = "⚡",
            badgeColor = Color(0xFF8B5CF6),
            baseGridSize = 14,
            maxGridSize = 15,
            bossGridSize = 16,
            baseWordCount = 11,
            maxWordCount = 13,
            minWordLength = 6,
            maxWordLength = 13,
            targetAvgWordLength = 8.2f,
            allowedWordDifficulties = setOf(DifficultyLevel.HARD, DifficultyLevel.EXPERT, DifficultyLevel.LEGENDARY),
            minHighComplexityRatio = 0.80f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 10,
            reverseBias = 8,
            intersectionBias = 19,
            decoyFillRatio = 0.44f,
            directionSummary = "High-Voltage 8-Way"
        ),
        // World 9: Mystery Island — 15x15 to 16x16 grids, 12-14 words, Master challenge
        WorldDifficultyProfile(
            worldId = 9,
            tier = DifficultyLevel.LEGENDARY,
            tierLabel = "Master",
            tierEmoji = "💎",
            badgeColor = Color(0xFF6366F1),
            baseGridSize = 15,
            maxGridSize = 16,
            bossGridSize = 17,
            baseWordCount = 12,
            maxWordCount = 14,
            minWordLength = 6,
            maxWordLength = 13,
            targetAvgWordLength = 8.6f,
            allowedWordDifficulties = setOf(DifficultyLevel.EXPERT, DifficultyLevel.LEGENDARY),
            minHighComplexityRatio = 0.86f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 11,
            reverseBias = 9,
            intersectionBias = 20,
            decoyFillRatio = 0.50f,
            directionSummary = "Master Gauntlet"
        ),
        // World 10: Legendary Universe — 16x16 to 18x18 grand grids, 13-16 long complex words
        WorldDifficultyProfile(
            worldId = 10,
            tier = DifficultyLevel.LEGENDARY,
            tierLabel = "Legendary",
            tierEmoji = "👑",
            badgeColor = Color(0xFFEAB308),
            baseGridSize = 16,
            maxGridSize = 18,
            bossGridSize = 18,
            baseWordCount = 13,
            maxWordCount = 16,
            minWordLength = 7,
            maxWordLength = 14,
            targetAvgWordLength = 9.2f,
            allowedWordDifficulties = setOf(DifficultyLevel.EXPERT, DifficultyLevel.LEGENDARY),
            minHighComplexityRatio = 0.92f,
            allowedDirections = Direction.ALL_EIGHT,
            diagonalBias = 12,
            reverseBias = 10,
            intersectionBias = 22,
            decoyFillRatio = 0.56f,
            directionSummary = "Legendary 18×18"
        )
    )

    fun profileForWorld(worldId: Int): WorldDifficultyProfile {
        return worldProfiles.firstOrNull { it.worldId == worldId } ?: worldProfiles.first()
    }

    /**
     * Computes a deterministic, monotonically escalating [LevelDifficultySpec] for any campaign level 1..1000.
     * Both grid size and word complexity scale smoothly across Worlds 1..10 and tighten further
     * as the player approaches each world's finale and Boss milestones.
     */
    fun specForCampaignLevel(levelNumber: Int, isBossOverride: Boolean? = null): LevelDifficultySpec {
        val clamped = levelNumber.coerceIn(1, LevelCatalog.TOTAL_LEVELS)
        val world = WorldCatalog.worldForLevel(clamped)
        val profile = profileForWorld(world.id)

        val span = (world.levelEnd - world.levelStart).coerceAtLeast(1)
        val progress = ((clamped - world.levelStart).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        val isBoss = isBossOverride ?: (clamped % 25 == 0 || (clamped <= 50 && clamped % 10 == 0))

        val interpolatedGrid = (profile.baseGridSize +
            ((profile.maxGridSize - profile.baseGridSize) * progress).roundToInt())
            .coerceIn(profile.baseGridSize, profile.maxGridSize)
        val gridSize = if (isBoss) {
            maxOf(interpolatedGrid, profile.bossGridSize).coerceAtMost(18)
        } else {
            interpolatedGrid
        }

        val interpolatedWordCount = (profile.baseWordCount +
            ((profile.maxWordCount - profile.baseWordCount) * progress).roundToInt())
            .coerceIn(profile.baseWordCount, profile.maxWordCount)
        val wordCount = if (isBoss) {
            minOf(16, interpolatedWordCount + 1)
        } else {
            interpolatedWordCount
        }

        val maxWordLength = minOf(gridSize, profile.maxWordLength)
        val minWordLength = minOf(profile.minWordLength, maxWordLength)

        val isTimed = isBoss || (world.id >= 4 && clamped % 15 == 0) || (world.id >= 8 && clamped % 10 == 0)
        val timerSeconds = if (isTimed) {
            // Generous yet tense countdown scaled to grid size & word count
            (110 + gridSize * 7 + wordCount * 5).coerceIn(120, 300)
        } else null

        val effectiveDifficulty = if (isBoss && profile.tier.ordinal < DifficultyLevel.LEGENDARY.ordinal) {
            DifficultyLevel.entries[profile.tier.ordinal + 1]
        } else {
            profile.tier
        }

        val effectiveDirections = when {
            world.id == 1 && clamped <= 9 -> Direction.BASIC_HV
            world.id == 1 && clamped <= 24 -> Direction.FORWARD_WITH_DIAGONAL
            else -> profile.allowedDirections
        }

        return LevelDifficultySpec(
            worldProfile = profile,
            levelNumber = clamped,
            progressInWorld = progress,
            gridSize = gridSize,
            wordCount = wordCount,
            minWordLength = minWordLength,
            maxWordLength = maxWordLength,
            targetAvgWordLength = (profile.targetAvgWordLength + progress * 0.6f).coerceAtMost(maxWordLength.toFloat()),
            allowedWordDifficulties = profile.allowedWordDifficulties,
            minHighComplexityRatio = (profile.minHighComplexityRatio + progress * 0.08f).coerceAtMost(1.0f),
            allowedDirections = effectiveDirections,
            difficulty = effectiveDifficulty,
            complexityTierLabel = if (isBoss) "${profile.tierLabel} Boss" else profile.tierLabel,
            diagonalBias = profile.diagonalBias + if (isBoss) 2 else 0,
            reverseBias = profile.reverseBias + if (isBoss) 2 else 0,
            intersectionBias = profile.intersectionBias + if (isBoss) 2 else 0,
            decoyFillRatio = (profile.decoyFillRatio + progress * 0.05f + if (isBoss) 0.05f else 0f).coerceIn(0f, 0.65f),
            timerSeconds = timerSeconds
        )
    }

    /**
     * Computes a linguistic complexity score for a word based on length, curated difficulty tier,
     * rare/uncommon letters, and consonant cluster density.
     */
    fun wordComplexityScore(entry: WordEntry): Int {
        val text = entry.text.uppercase()
        val lengthScore = text.length * 10
        val tierScore = entry.difficulty.ordinal * 18

        var letterRarityScore = 0
        var consonantRun = 0
        var clusterScore = 0
        val vowels = setOf('A', 'E', 'I', 'O', 'U')

        for (ch in text) {
            when {
                ch in rareLetters -> letterRarityScore += 7
                ch in uncommonLetters -> letterRarityScore += 3
            }
            if (ch !in vowels) {
                consonantRun++
                if (consonantRun >= 2) clusterScore += 4
            } else {
                consonantRun = 0
            }
        }

        val uniqueLetterBonus = text.toSet().size * 2
        return lengthScore + tierScore + letterRarityScore + clusterScore + uniqueLetterBonus
    }
}
