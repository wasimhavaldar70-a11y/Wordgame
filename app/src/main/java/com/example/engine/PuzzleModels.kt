package com.example.engine

import androidx.compose.ui.graphics.Color

data class GridPoint(
    val row: Int,
    val col: Int
)

enum class Direction(val dr: Int, val dc: Int, val isDiagonal: Boolean, val isReverse: Boolean) {
    LEFT_TO_RIGHT(0, 1, false, false),
    RIGHT_TO_LEFT(0, -1, false, true),
    TOP_TO_BOTTOM(1, 0, false, false),
    BOTTOM_TO_TOP(-1, 0, false, true),
    TOP_LEFT_TO_BOTTOM_RIGHT(1, 1, true, false),
    BOTTOM_RIGHT_TO_TOP_LEFT(-1, -1, true, true),
    TOP_RIGHT_TO_BOTTOM_LEFT(1, -1, true, false),
    BOTTOM_LEFT_TO_TOP_RIGHT(-1, 1, true, true);

    companion object {
        val BASIC_HV = listOf(LEFT_TO_RIGHT, TOP_TO_BOTTOM)
        val FORWARD_WITH_DIAGONAL = listOf(
            LEFT_TO_RIGHT,
            TOP_TO_BOTTOM,
            TOP_LEFT_TO_BOTTOM_RIGHT,
            TOP_RIGHT_TO_BOTTOM_LEFT
        )
        val ALL_EIGHT = entries.toList()
    }
}

enum class DifficultyLevel(val label: String, val multiplier: Float) {
    BEGINNER("Beginner", 1.0f),
    EASY("Easy", 1.15f),
    NORMAL("Normal", 1.3f),
    HARD("Hard", 1.5f),
    EXPERT("Expert", 1.75f),
    LEGENDARY("Legendary", 2.0f)
}

enum class LanguageCode(val code: String, val displayName: String) {
    EN("en", "English"),
    MR("mr", "Marathi (Coming Soon)"),
    HI("hi", "Hindi (Coming Soon)")
}

enum class WordCategory(val id: String, val displayName: String, val emoji: String) {
    ANIMALS("animals", "Animals", "🦁"),
    FRUITS("fruits", "Fruits", "🍓"),
    VEGETABLES("vegetables", "Vegetables", "🥕"),
    COUNTRIES("countries", "Countries", "🌍"),
    CITIES("cities", "Cities", "🏙️"),
    SPORTS("sports", "Sports", "⚽"),
    TECHNOLOGY("technology", "Technology", "🤖"),
    SCIENCE("science", "Science", "🔬"),
    NATURE("nature", "Nature", "🌿"),
    FOOD("food", "Food", "🍕"),
    PROFESSIONS("professions", "Professions", "👩‍🚀"),
    EDUCATION("education", "Education", "📚"),
    SPACE("space", "Space", "🚀"),
    HISTORY("history", "History", "🏛️"),
    HUMAN_BODY("human_body", "Human Body", "🧠"),
    TRAVEL("travel", "Travel", "✈️"),
    VEHICLES("vehicles", "Vehicles", "🚂"),
    FAMOUS_INVENTIONS("inventions", "Inventions", "💡"),
    GENERAL_KNOWLEDGE("general", "General Knowledge", "🌟"),
    ENGLISH_VOCABULARY("vocabulary", "Vocabulary", "📖")
}

data class WordEntry(
    val id: String,
    val text: String,
    val category: WordCategory,
    val difficulty: DifficultyLevel,
    val language: LanguageCode = LanguageCode.EN,
    val definition: String = "",
    val educationalFact: String = ""
)

data class PlacedWord(
    val entry: WordEntry,
    val start: GridPoint,
    val direction: Direction,
    val cells: List<GridPoint>,
    val isGolden: Boolean = false,
    val isSecret: Boolean = false
) {
    val word: String get() = entry.text
    val end: GridPoint get() = cells.last()
}

data class FoundWordHighlight(
    val word: String,
    val cells: List<GridPoint>,
    val colorIndex: Int,
    val isGolden: Boolean = false,
    val isSecret: Boolean = false
)

enum class HintType(val title: String, val description: String, val hintCost: Int, val coinCost: Int) {
    FIRST_LETTER("Letter Spark", "Reveals the first letter of a hidden word", 1, 25),
    BOOKENDS("Dual Beacon", "Highlights the first and last letters", 2, 45),
    FULL_PATH("Magic Beam", "Illuminates the entire word path", 3, 75)
}

data class ActiveHint(
    val type: HintType,
    val targetWord: String,
    val revealedCells: List<GridPoint>,
    val createdAtMs: Long = System.currentTimeMillis()
)

enum class GameMode {
    CAMPAIGN,
    DAILY_MYSTERY,
    WORD_RUSH,
    BOSS_CHALLENGE
}

data class LevelConfig(
    val levelNumber: Int,
    val worldId: Int,
    val title: String,
    val category: WordCategory,
    val gridSize: Int,
    val targetWords: List<WordEntry>,
    val secretWord: WordEntry? = null,
    val goldenWordText: String? = null,
    val allowedDirections: List<Direction>,
    val difficulty: DifficultyLevel,
    val timerSeconds: Int? = null,
    val seed: Long,
    val isBossLevel: Boolean = false,
    val tutorialTip: String? = null,
    val treasureLetter: Char? = null,
    val starTwoThreshold: Int = 250,
    val starThreeThreshold: Int = 420,
    val configVersion: Int = 2,
    val gameMode: GameMode = GameMode.CAMPAIGN,
    val complexityTierLabel: String = difficulty.label,
    val decoyFillRatio: Float = 0f,
    val diagonalBias: Int = 3,
    val reverseBias: Int = 1,
    val intersectionBias: Int = 12
)

data class GeneratedPuzzle(
    val config: LevelConfig,
    val gridSize: Int,
    val grid: List<List<Char>>,
    val placedTargetWords: List<PlacedWord>,
    val placedSecretWord: PlacedWord?,
    val magicCells: Set<GridPoint>,
    val usedSeed: Long
)

data class ScoringConfig(
    val threeLetterPoints: Int = 30,
    val fourLetterPoints: Int = 40,
    val fiveLetterPoints: Int = 60,
    val sixLetterPoints: Int = 80,
    val sevenLetterPoints: Int = 100,
    val eightPlusPoints: Int = 150,
    val completionBonus: Int = 120,
    val perfectNoHintBonus: Int = 100,
    val goldenWordBonusPoints: Int = 90,
    val secretWordBonusPoints: Int = 110,
    val magicLetterBonusPoints: Int = 50,
    val speedBonusPerSec: Int = 2
) {
    fun basePointsForLength(length: Int): Int = when {
        length <= 3 -> threeLetterPoints
        length == 4 -> fourLetterPoints
        length == 5 -> fiveLetterPoints
        length == 6 -> sixLetterPoints
        length == 7 -> sevenLetterPoints
        else -> eightPlusPoints
    }
}

data class ScoreBreakdown(
    val wordPoints: Int,
    val streakBonus: Int,
    val completionBonus: Int,
    val perfectNoHintBonus: Int,
    val speedBonus: Int,
    val secretAndGoldenBonus: Int,
    val totalScore: Int,
    val starsEarned: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val accuracyPercent: Int
)

data class WorldThemeInfo(
    val id: Int,
    val name: String,
    val subtitle: String,
    val storyIntro: String,
    val levelStart: Int,
    val levelEnd: Int,
    val primaryCategory: WordCategory,
    val secondaryCategory: WordCategory,
    val emoji: String,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val accentColor: Color,
    val completionCoinReward: Int,
    val completionGemReward: Int
)

data class PlayerRankInfo(
    val level: Int,
    val title: String,
    val minXp: Int,
    val emoji: String,
    val badgeColor: Color,
    val coinReward: Int
)

data class BoardThemeOption(
    val id: String,
    val name: String,
    val description: String,
    val coinPrice: Int,
    val boardBg: Color,
    val cellBg: Color,
    val letterColor: Color,
    val frameColor: Color
)
