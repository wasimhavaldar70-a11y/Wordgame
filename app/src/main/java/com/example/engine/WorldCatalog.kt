package com.example.engine

import androidx.compose.ui.graphics.Color

data class DailyRewardTier(
    val day: Int,
    val title: String,
    val coins: Int = 0,
    val hints: Int = 0,
    val gems: Int = 0,
    val isMysteryChest: Boolean = false,
    val emoji: String
)

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val isWeekly: Boolean,
    val targetCount: Int,
    val coinReward: Int,
    val xpReward: Int,
    val emoji: String
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val coinReward: Int,
    val gemReward: Int,
    val emoji: String
)

object WorldCatalog {

    val worlds: List<WorldThemeInfo> = listOf(
        WorldThemeInfo(
            id = 1,
            name = "Nature Valley",
            subtitle = "Lush meadows, sparkling rivers & blooming trails",
            storyIntro = "Restore the enchanted valley by uncovering hidden words of nature and harvest!",
            levelStart = 1,
            levelEnd = 100,
            primaryCategory = WordCategory.NATURE,
            secondaryCategory = WordCategory.FRUITS,
            emoji = "🌿",
            gradientStart = Color(0xFF059669),
            gradientMid = Color(0xFF10B981),
            gradientEnd = Color(0xFF84CC16),
            accentColor = Color(0xFFFEF08A),
            completionCoinReward = 500,
            completionGemReward = 5
        ),
        WorldThemeInfo(
            id = 2,
            name = "Animal Kingdom",
            subtitle = "Wild savannas, jungle canopies & clever creatures",
            storyIntro = "Track pawprints across sunlit savannas and discover wild creatures hidden in every grid!",
            levelStart = 101,
            levelEnd = 200,
            primaryCategory = WordCategory.ANIMALS,
            secondaryCategory = WordCategory.VEGETABLES,
            emoji = "🦁",
            gradientStart = Color(0xFFEA580C),
            gradientMid = Color(0xFFF59E0B),
            gradientEnd = Color(0xFFFBBF24),
            accentColor = Color(0xFFFFEDD5),
            completionCoinReward = 650,
            completionGemReward = 6
        ),
        WorldThemeInfo(
            id = 3,
            name = "Ocean Mystery",
            subtitle = "Glowing coral reefs & sunken sunken treasures",
            storyIntro = "Dive beneath turquoise waves where pearls, tridents, and ocean secrets shimmer!",
            levelStart = 201,
            levelEnd = 300,
            primaryCategory = WordCategory.GENERAL_KNOWLEDGE,
            secondaryCategory = WordCategory.TRAVEL,
            emoji = "🐚",
            gradientStart = Color(0xFF0284C7),
            gradientMid = Color(0xFF06B6D4),
            gradientEnd = Color(0xFF2DD4BF),
            accentColor = Color(0xFFCFFAFE),
            completionCoinReward = 800,
            completionGemReward = 8
        ),
        WorldThemeInfo(
            id = 4,
            name = "Ancient Egypt",
            subtitle = "Golden pyramids, pharaohs & sacred scrolls",
            storyIntro = "Decode papyrus scrolls and unlock the mysteries of the Nile's timeless temples!",
            levelStart = 301,
            levelEnd = 400,
            primaryCategory = WordCategory.HISTORY,
            secondaryCategory = WordCategory.COUNTRIES,
            emoji = "🏺",
            gradientStart = Color(0xFFB45309),
            gradientMid = Color(0xFFD97706),
            gradientEnd = Color(0xFF4338CA),
            accentColor = Color(0xFFFDE68A),
            completionCoinReward = 950,
            completionGemReward = 10
        ),
        WorldThemeInfo(
            id = 5,
            name = "Space Explorer",
            subtitle = "Nebula trails, pulsars & cosmic voyages",
            storyIntro = "Launch past Saturn's rings into sparkling galaxies filled with cosmic vocabulary!",
            levelStart = 401,
            levelEnd = 500,
            primaryCategory = WordCategory.SPACE,
            secondaryCategory = WordCategory.SCIENCE,
            emoji = "🚀",
            gradientStart = Color(0xFF4C1D95),
            gradientMid = Color(0xFF7C3AED),
            gradientEnd = Color(0xFFEC4899),
            accentColor = Color(0xFFF5D0FE),
            completionCoinReward = 1100,
            completionGemReward = 12
        ),
        WorldThemeInfo(
            id = 6,
            name = "Fantasy Kingdom",
            subtitle = "Crystal castles, dragons & glowing spells",
            storyIntro = "Step through enchanted portals to awaken magical words and mythical legends!",
            levelStart = 501,
            levelEnd = 600,
            primaryCategory = WordCategory.GENERAL_KNOWLEDGE,
            secondaryCategory = WordCategory.ENGLISH_VOCABULARY,
            emoji = "🏰",
            gradientStart = Color(0xFFBE185D),
            gradientMid = Color(0xFFF43F5E),
            gradientEnd = Color(0xFF9333EA),
            accentColor = Color(0xFFFFE4E6),
            completionCoinReward = 1250,
            completionGemReward = 14
        ),
        WorldThemeInfo(
            id = 7,
            name = "World Explorer",
            subtitle = "Iconic capitals, cuisine & global wonders",
            storyIntro = "Stamp your passport across continents from Kyoto shrines to Parisian boulevards!",
            levelStart = 601,
            levelEnd = 700,
            primaryCategory = WordCategory.CITIES,
            secondaryCategory = WordCategory.FOOD,
            emoji = "🌍",
            gradientStart = Color(0xFF0369A1),
            gradientMid = Color(0xFF0EA5E9),
            gradientEnd = Color(0xFFF97316),
            accentColor = Color(0xFFE0F2FE),
            completionCoinReward = 1400,
            completionGemReward = 16
        ),
        WorldThemeInfo(
            id = 8,
            name = "Technology City",
            subtitle = "Neon circuits, robotics & brilliant inventions",
            storyIntro = "Power up the futuristic skyline by solving high-voltage tech & invention grids!",
            levelStart = 701,
            levelEnd = 800,
            primaryCategory = WordCategory.TECHNOLOGY,
            secondaryCategory = WordCategory.FAMOUS_INVENTIONS,
            emoji = "🤖",
            gradientStart = Color(0xFF0F766E),
            gradientMid = Color(0xFF14B8A6),
            gradientEnd = Color(0xFF4F46E5),
            accentColor = Color(0xFFCCFBF1),
            completionCoinReward = 1600,
            completionGemReward = 18
        ),
        WorldThemeInfo(
            id = 9,
            name = "Mystery Island",
            subtitle = "Hidden coves, sports, science & secret relics",
            storyIntro = "Follow glowing compass clues across uncharted cliffs to claim ancient treasures!",
            levelStart = 801,
            levelEnd = 900,
            primaryCategory = WordCategory.SPORTS,
            secondaryCategory = WordCategory.VEHICLES,
            emoji = "🏝️",
            gradientStart = Color(0xFF047857),
            gradientMid = Color(0xFF0D9488),
            gradientEnd = Color(0xFFEA580C),
            accentColor = Color(0xFFD1FAE5),
            completionCoinReward = 1800,
            completionGemReward = 20
        ),
        WorldThemeInfo(
            id = 10,
            name = "Legendary Universe",
            subtitle = "Grand master gauntlets & timeless vocabulary",
            storyIntro = "Only true Word Masters reach this starlit realm of epic 18x18 grids and legendary words!",
            levelStart = 901,
            levelEnd = 1000,
            primaryCategory = WordCategory.ENGLISH_VOCABULARY,
            secondaryCategory = WordCategory.PROFESSIONS,
            emoji = "👑",
            gradientStart = Color(0xFF312E81),
            gradientMid = Color(0xFF6D28D9),
            gradientEnd = Color(0xFFEAB308),
            accentColor = Color(0xFFFEF9C3),
            completionCoinReward = 2500,
            completionGemReward = 35
        )
    )

    fun worldForLevel(levelNumber: Int): WorldThemeInfo {
        return worlds.firstOrNull { levelNumber in it.levelStart..it.levelEnd } ?: worlds.first()
    }

    fun worldById(worldId: Int): WorldThemeInfo {
        return worlds.firstOrNull { it.id == worldId } ?: worlds.first()
    }

    // 10 Permanent Ranks (Calculated from verified XP; never decrease)
    val ranks: List<PlayerRankInfo> = listOf(
        PlayerRankInfo(1, "New Explorer", 0, "🧭", Color(0xFF10B981), 50),
        PlayerRankInfo(2, "Word Seeker", 250, "🔎", Color(0xFF0EA5E9), 100),
        PlayerRankInfo(3, "Bronze Scholar", 700, "🥉", Color(0xFFCD7F32), 150),
        PlayerRankInfo(4, "Silver Scholar", 1500, "🥈", Color(0xFF94A3B8), 200),
        PlayerRankInfo(5, "Gold Scholar", 2800, "🥇", Color(0xFFF59E0B), 300),
        PlayerRankInfo(6, "Platinum Master", 4800, "💠", Color(0xFF06B6D4), 400),
        PlayerRankInfo(7, "Diamond Master", 7500, "💎", Color(0xFF38BDF8), 550),
        PlayerRankInfo(8, "Word Champion", 11500, "🏆", Color(0xFFF97316), 750),
        PlayerRankInfo(9, "Legendary Hunter", 17000, "⚡", Color(0xFF8B5CF6), 1000),
        PlayerRankInfo(10, "Ultimate Word Master", 25000, "👑", Color(0xFFEAB308), 1500)
    )

    fun rankForXp(xp: Int): PlayerRankInfo {
        return ranks.lastOrNull { xp >= it.minXp } ?: ranks.first()
    }

    fun nextRankForXp(xp: Int): PlayerRankInfo? {
        return ranks.firstOrNull { xp < it.minXp }
    }

    // 7-Day Daily Login Reward Calendar
    val dailyRewards: List<DailyRewardTier> = listOf(
        DailyRewardTier(1, "100 Coins", coins = 100, emoji = "🪙"),
        DailyRewardTier(2, "1 Hint", hints = 1, emoji = "💡"),
        DailyRewardTier(3, "150 Coins", coins = 150, emoji = "🪙"),
        DailyRewardTier(4, "2 Hints", hints = 2, emoji = "✨"),
        DailyRewardTier(5, "250 Coins", coins = 250, emoji = "💰"),
        DailyRewardTier(6, "1 Gem", gems = 1, emoji = "💎"),
        DailyRewardTier(7, "Mystery Chest", coins = 400, hints = 2, gems = 2, isMysteryChest = true, emoji = "🎁")
    )

    // Daily & Weekly Missions
    val missions: List<MissionDefinition> = listOf(
        MissionDefinition("daily_find_10_words", "Word Collector", "Find 10 hidden words", false, 10, 80, 60, "🔤"),
        MissionDefinition("daily_complete_3_levels", "Triple Victory", "Complete 3 puzzle levels", false, 3, 120, 100, "⭐"),
        MissionDefinition("daily_bonus_word", "Secret Seeker", "Find 1 Golden or Secret word", false, 1, 100, 80, "🌟"),
        MissionDefinition("daily_no_hints", "Pure Genius", "Complete 1 puzzle without hints", false, 1, 90, 75, "🧠"),
        MissionDefinition("daily_diagonal_5", "Diagonal Dash", "Find 5 diagonal words", false, 5, 110, 90, "↗️"),
        MissionDefinition("weekly_25_levels", "Grand Voyager", "Complete 25 levels this week", true, 25, 450, 350, "🗺️"),
        MissionDefinition("weekly_30_stars", "Star Harvester", "Earn 30 stars this week", true, 30, 400, 300, "✨"),
        MissionDefinition("weekly_5_daily", "Daily Devotee", "Complete 5 Daily Mysteries", true, 5, 500, 400, "📅"),
        MissionDefinition("weekly_20_bonus", "Treasure Hunter", "Find 20 bonus or golden words", true, 20, 550, 450, "💰")
    )

    // Achievements Catalog
    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("ach_first_word", "First Word", "Find your very first hidden word", 1, 50, 1, "🎉"),
        AchievementDefinition("ach_word_master", "Word Master", "Complete 100 levels", 100, 600, 10, "👑"),
        AchievementDefinition("ach_perfect_hunter", "Perfect Hunter", "Complete 10 levels without hints", 10, 250, 3, "🎯"),
        AchievementDefinition("ach_diagonal_expert", "Diagonal Expert", "Find 100 diagonal words", 100, 350, 5, "↗️"),
        AchievementDefinition("ach_speed_hunter", "Speed Hunter", "Complete a timed Word Rush puzzle", 1, 150, 2, "⚡"),
        AchievementDefinition("ach_golden_discovery", "Golden Discovery", "Find 25 Golden Words", 25, 400, 6, "🌟"),
        AchievementDefinition("ach_secret_finder", "Secret Sleuth", "Discover 10 Secret Bonus Words", 10, 300, 4, "🕵️"),
        AchievementDefinition("ach_streak_hero", "Unstoppable Streak", "Reach a 5x Word Streak", 5, 180, 2, "🔥"),
        AchievementDefinition("ach_legendary_explorer", "Legendary Explorer", "Complete all 100 levels in a World", 100, 1000, 15, "🌍")
    )

    // Unlockable Board Themes (Purchasable with earned Coins — no real money needed!)
    val boardThemes: List<BoardThemeOption> = listOf(
        BoardThemeOption(
            id = "sunny_parchment",
            name = "Sunny Parchment",
            description = "Warm playful storybook tiles",
            coinPrice = 0,
            boardBg = Color(0xFFFFFBF0),
            cellBg = Color(0xFFFFFFFF),
            letterColor = Color(0xFF1E1B4B),
            frameColor = Color(0xFFFFD166)
        ),
        BoardThemeOption(
            id = "mint_meadow",
            name = "Mint Meadow",
            description = "Crisp botanical green freshness",
            coinPrice = 200,
            boardBg = Color(0xFFECFDF5),
            cellBg = Color(0xFFFFFFFF),
            letterColor = Color(0xFF064E3B),
            frameColor = Color(0xFF34D399)
        ),
        BoardThemeOption(
            id = "bubblegum_pop",
            name = "Bubblegum Pop",
            description = "Sweet pastel candy tile frame",
            coinPrice = 300,
            boardBg = Color(0xFFFDF2F8),
            cellBg = Color(0xFFFFFFFF),
            letterColor = Color(0xFF831843),
            frameColor = Color(0xFFF472B6)
        ),
        BoardThemeOption(
            id = "cosmic_neon",
            name = "Cosmic Neon",
            description = "Deep galaxy slate with glowing letters",
            coinPrice = 450,
            boardBg = Color(0xFF1E1B4B),
            cellBg = Color(0xFF2E2A6B),
            letterColor = Color(0xFFF8FAFC),
            frameColor = Color(0xFFA78BFA)
        )
    )

    fun boardThemeById(id: String): BoardThemeOption =
        boardThemes.firstOrNull { it.id == id } ?: boardThemes.first()

    const val TREASURE_WORD = "TREASURE"
}
