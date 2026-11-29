package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerId: String = "local_explorer",
    val displayName: String = "Word Explorer",
    val avatarEmoji: String = "🦊",
    val email: String? = null,
    val isCloudLinked: Boolean = false,
    val highestUnlockedLevel: Int = 1,
    val currentWorldId: Int = 1,
    val totalXp: Int = 0,
    val totalStars: Int = 0,
    val levelsCompletedCount: Int = 0,
    val coins: Int = 250,
    val gems: Int = 5,
    val hints: Int = 4,
    val lives: Int = 5,
    val lastLifeRegenEpochMs: Long = System.currentTimeMillis(),
    val chestProgress: Int = 0,
    val treasureCollectedMask: Int = 0, // 8-bit mask for T-R-E-A-S-U-R-E
    val dailyLoginStreak: Int = 0,
    val lastDailyClaimDate: String = "",
    val selectedBoardThemeId: String = "sunny_parchment",
    val unlockedThemeIdsCsv: String = "sunny_parchment",
    val hasCompletedOnboarding: Boolean = false,
    val wordsFoundTotal: Int = 0,
    val diagonalWordsTotal: Int = 0,
    val goldenWordsTotal: Int = 0,
    val secretWordsTotal: Int = 0,
    val noHintLevelsTotal: Int = 0,
    val speedWinsTotal: Int = 0,
    val bestStreak: Int = 0,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "level_completions")
data class LevelCompletionEntity(
    @PrimaryKey val levelNumber: Int,
    val worldId: Int,
    val bestScore: Int,
    val bestStars: Int,
    val bestTimeSeconds: Int,
    val bestAccuracy: Int,
    val completedWithoutHints: Boolean,
    val validationStatus: String = "UNVERIFIED", // UNVERIFIED or VERIFIED
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val idempotencyKey: String,
    val currency: String, // COINS, GEMS, HINTS, XP
    val amount: Int,
    val transactionType: String,
    val referenceId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val periodKey: String, // YYYY-MM-DD for daily or YYYY-Www for weekly
    val progress: Int = 0,
    val isClaimed: Boolean = false
)

@Entity(tableName = "achievement_progress")
data class AchievementProgressEntity(
    @PrimaryKey val achievementId: String,
    val progress: Int = 0,
    val isClaimed: Boolean = false,
    val unlockedAtMs: Long? = null
)

@Entity(tableName = "daily_challenge_records")
data class DailyChallengeRecordEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val score: Int,
    val timeSeconds: Int,
    val wordsFound: Int,
    val completedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "pending_sync_queue")
data class PendingSyncEntity(
    @PrimaryKey val idempotencyKey: String,
    val actionType: String,
    val payloadJson: String,
    val status: String = "PENDING", // PENDING, SYNCED, FAILED
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_settings")
data class GameSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val darkTheme: Boolean = false
)
