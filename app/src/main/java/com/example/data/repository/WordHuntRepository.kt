package com.example.data.repository

import com.example.data.local.AchievementProgressEntity
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.GameSettingsEntity
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PendingSyncEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.local.WordHuntDao
import com.example.data.remote.RemoteLeaderboardEntry
import com.example.data.remote.SupabaseCloudClient
import com.example.engine.GameMode
import com.example.engine.HintType
import com.example.engine.LevelConfig
import com.example.engine.PlayerRankInfo
import com.example.engine.ScoreBreakdown
import com.example.engine.WorldCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import java.util.UUID

data class ChestRewardResult(
    val coins: Int,
    val gems: Int,
    val hints: Int
)

sealed class HintSpendResult {
    data class SpentHints(val spent: Int, val remainingHints: Int) : HintSpendResult()
    data class SpentCoins(val spent: Int, val remainingCoins: Int) : HintSpendResult()
    data object InsufficientCredits : HintSpendResult()
}

data class LevelSaveResult(
    val unlockedNextLevel: Int,
    val previousRank: PlayerRankInfo,
    val newRank: PlayerRankInfo,
    val collectedTreasureLetter: Char?,
    val completedTreasureWord: Boolean,
    val chestReadyToOpen: Boolean
)

class WordHuntRepository(
    private val dao: WordHuntDao,
    val cloudClient: SupabaseCloudClient
) {
    companion object {
        const val MAX_LIVES = 5
        const val LIFE_REGEN_MS = 30L * 60L * 1000L // 30 minutes per life
        const val LEVELS_PER_CHEST = 3
    }

    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val completionsFlow: Flow<List<LevelCompletionEntity>> = dao.observeCompletions()
    val missionsFlow: Flow<List<MissionProgressEntity>> = dao.observeMissionProgress()
    val achievementsFlow: Flow<List<AchievementProgressEntity>> = dao.observeAchievementProgress()
    val dailyChallengesFlow: Flow<List<DailyChallengeRecordEntity>> = dao.observeDailyChallenges()
    val settingsFlow: Flow<GameSettingsEntity> = dao.observeSettings().map { it ?: GameSettingsEntity() }
    val pendingSyncCountFlow: Flow<Int> = dao.observePendingSyncCount()

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        if (dao.getSettingsOnce() == null) {
            dao.upsertSettings(GameSettingsEntity())
        }
        refreshRegeneratedLives()
    }

    /**
     * Regenerates lives strictly using timestamps (1 life every 30 min, capped at 5, never negative).
     */
    suspend fun refreshRegeneratedLives(nowMs: Long = System.currentTimeMillis()): PlayerProfileEntity {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity().also { dao.upsertProfile(it) }
        if (current.lives >= MAX_LIVES) {
            return current
        }
        val elapsed = (nowMs - current.lastLifeRegenEpochMs).coerceAtLeast(0L)
        val restored = (elapsed / LIFE_REGEN_MS).toInt()
        if (restored <= 0) return current

        val newLives = (current.lives + restored).coerceAtMost(MAX_LIVES)
        val newTimestamp = if (newLives >= MAX_LIVES) {
            nowMs
        } else {
            current.lastLifeRegenEpochMs + restored * LIFE_REGEN_MS
        }
        val updated = current.copy(
            lives = newLives,
            lastLifeRegenEpochMs = newTimestamp,
            updatedAtMs = nowMs
        )
        dao.upsertProfile(updated)
        return updated
    }

    fun millisUntilNextLife(profile: PlayerProfileEntity, nowMs: Long = System.currentTimeMillis()): Long {
        if (profile.lives >= MAX_LIVES) return 0L
        val elapsed = (nowMs - profile.lastLifeRegenEpochMs).coerceAtLeast(0L)
        val remainder = elapsed % LIFE_REGEN_MS
        return (LIFE_REGEN_MS - remainder).coerceAtLeast(0L)
    }

    suspend fun consumeLifeOnTimedFailure(): PlayerProfileEntity {
        val profile = refreshRegeneratedLives()
        val now = System.currentTimeMillis()
        val nextLives = (profile.lives - 1).coerceAtLeast(0)
        val nextTimestamp = if (profile.lives == MAX_LIVES) now else profile.lastLifeRegenEpochMs
        val updated = profile.copy(
            lives = nextLives,
            lastLifeRegenEpochMs = nextTimestamp,
            updatedAtMs = now
        )
        dao.upsertProfile(updated)
        return updated
    }

    suspend fun completeOnboarding(playerName: String, avatarEmoji: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                displayName = playerName.trim().ifBlank { "Word Explorer" },
                avatarEmoji = avatarEmoji,
                hasCompletedOnboarding = true,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateProfileIdentity(displayName: String, avatarEmoji: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                displayName = displayName.trim().ifBlank { current.displayName },
                avatarEmoji = avatarEmoji,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSettings(transform: (GameSettingsEntity) -> GameSettingsEntity) {
        val current = dao.getSettingsOnce() ?: GameSettingsEntity()
        dao.upsertSettings(transform(current))
    }

    /**
     * Records a verified/local level completion with idempotent wallet ledger entries,
     * mission updates, achievement progress, Hidden Treasure letter tracking, and rank calculation.
     */
    suspend fun recordLevelCompletion(
        config: LevelConfig,
        breakdown: ScoreBreakdown,
        wordsFoundCount: Int,
        diagonalWordsCount: Int,
        goldenFound: Boolean,
        secretFound: Boolean,
        hintsUsed: Int,
        bestStreakInLevel: Int,
        elapsedSeconds: Int
    ): LevelSaveResult {
        val profile = refreshRegeneratedLives()
        val prevRank = WorldCatalog.rankForXp(profile.totalXp)
        val now = System.currentTimeMillis()
        val attemptKey = "level_${config.gameMode.name}_${config.levelNumber}_${UUID.randomUUID()}"

        var coinsDelta = breakdown.coinsEarned
        if (goldenFound) coinsDelta += 50
        if (secretFound) coinsDelta += 40

        var gemsDelta = if (config.isBossLevel) 1 else 0
        val xpDelta = breakdown.xpEarned

        // Update level completion record if Campaign
        var newlyCompletedLevel = false
        var newHighestUnlocked = profile.highestUnlockedLevel
        var addedStars = 0
        if (config.gameMode == GameMode.CAMPAIGN && config.levelNumber > 0) {
            val existing = dao.getCompletion(config.levelNumber)
            newlyCompletedLevel = existing == null
            val prevStars = existing?.bestStars ?: 0
            val bestStars = maxOf(prevStars, breakdown.starsEarned)
            addedStars = (bestStars - prevStars).coerceAtLeast(0)

            dao.upsertCompletion(
                LevelCompletionEntity(
                    levelNumber = config.levelNumber,
                    worldId = config.worldId,
                    bestScore = maxOf(existing?.bestScore ?: 0, breakdown.totalScore),
                    bestStars = bestStars,
                    bestTimeSeconds = if (existing == null) elapsedSeconds else minOf(existing.bestTimeSeconds, elapsedSeconds),
                    bestAccuracy = maxOf(existing?.bestAccuracy ?: 0, breakdown.accuracyPercent),
                    completedWithoutHints = (existing?.completedWithoutHints == true) || (hintsUsed == 0),
                    validationStatus = if (profile.isCloudLinked && cloudClient.isConfigured) "PENDING_SYNC" else "UNVERIFIED",
                    completedAtMs = now
                )
            )
            if (config.levelNumber >= profile.highestUnlockedLevel) {
                newHighestUnlocked = (config.levelNumber + 1).coerceAtMost(1000)
            }
        }

        // Daily Mystery completion tracking (idempotent per calendar date)
        val todayKey = LocalDate.now().toString()
        if (config.gameMode == GameMode.DAILY_MYSTERY) {
            val existingDaily = dao.getDailyChallenge(todayKey)
            if (existingDaily == null) {
                dao.upsertDailyChallenge(
                    DailyChallengeRecordEntity(
                        dateKey = todayKey,
                        score = breakdown.totalScore,
                        timeSeconds = elapsedSeconds,
                        wordsFound = wordsFoundCount,
                        completedAtMs = now
                    )
                )
                gemsDelta += 1
            } else {
                // Already rewarded today: keep best score, prevent duplicate daily bonus
                coinsDelta = 15
                dao.upsertDailyChallenge(
                    existingDaily.copy(
                        score = maxOf(existingDaily.score, breakdown.totalScore),
                        timeSeconds = minOf(existingDaily.timeSeconds, elapsedSeconds)
                    )
                )
            }
        }

        // Hidden Treasure letter collection (T-R-E-A-S-U-R-E)
        var collectedTreasureLetter: Char? = null
        var completedTreasureWord = false
        var newTreasureMask = profile.treasureCollectedMask
        if (config.treasureLetter != null) {
            val treasure = WorldCatalog.TREASURE_WORD
            val nextUncollectedIdx = (0 until treasure.length).firstOrNull { idx ->
                (newTreasureMask and (1 shl idx)) == 0
            }
            if (nextUncollectedIdx != null) {
                newTreasureMask = newTreasureMask or (1 shl nextUncollectedIdx)
                collectedTreasureLetter = treasure[nextUncollectedIdx]
                if (newTreasureMask == (1 shl treasure.length) - 1) {
                    completedTreasureWord = true
                    coinsDelta += 350
                    gemsDelta += 3
                    newTreasureMask = 0 // Reset for next treasure hunt!
                }
            }
        }

        // Check rank up bonus
        val newXp = profile.totalXp + xpDelta
        val newRank = WorldCatalog.rankForXp(newXp)
        if (newRank.level > prevRank.level) {
            coinsDelta += newRank.coinReward
        }

        // Write immutable ledger entries
        recordWalletLedger("${attemptKey}_coins", "COINS", coinsDelta, "LEVEL_COMPLETE", "level_${config.levelNumber}")
        if (gemsDelta > 0) {
            recordWalletLedger("${attemptKey}_gems", "GEMS", gemsDelta, "LEVEL_BONUS", "level_${config.levelNumber}")
        }
        recordWalletLedger("${attemptKey}_xp", "XP", xpDelta, "LEVEL_XP", "level_${config.levelNumber}")

        val newChestProgress = (profile.chestProgress + 1).coerceAtMost(LEVELS_PER_CHEST)
        val newWorldId = WorldCatalog.worldForLevel(newHighestUnlocked).id

        val updatedProfile = profile.copy(
            highestUnlockedLevel = newHighestUnlocked,
            currentWorldId = maxOf(profile.currentWorldId, newWorldId),
            totalXp = newXp,
            totalStars = profile.totalStars + addedStars,
            levelsCompletedCount = profile.levelsCompletedCount + if (newlyCompletedLevel) 1 else 0,
            coins = profile.coins + coinsDelta,
            gems = profile.gems + gemsDelta,
            chestProgress = newChestProgress,
            treasureCollectedMask = newTreasureMask,
            wordsFoundTotal = profile.wordsFoundTotal + wordsFoundCount,
            diagonalWordsTotal = profile.diagonalWordsTotal + diagonalWordsCount,
            goldenWordsTotal = profile.goldenWordsTotal + if (goldenFound) 1 else 0,
            secretWordsTotal = profile.secretWordsTotal + if (secretFound) 1 else 0,
            noHintLevelsTotal = profile.noHintLevelsTotal + if (hintsUsed == 0) 1 else 0,
            speedWinsTotal = profile.speedWinsTotal + if (config.timerSeconds != null) 1 else 0,
            bestStreak = maxOf(profile.bestStreak, bestStreakInLevel),
            updatedAtMs = now
        )
        dao.upsertProfile(updatedProfile)

        // Update missions & achievements
        updateMissionsAfterLevel(
            wordsFound = wordsFoundCount,
            diagonalWords = diagonalWordsCount,
            bonusWords = (if (goldenFound) 1 else 0) + (if (secretFound) 1 else 0),
            noHints = hintsUsed == 0,
            starsEarned = breakdown.starsEarned,
            isDailyMystery = config.gameMode == GameMode.DAILY_MYSTERY
        )
        updateAchievements(updatedProfile)

        // Queue offline sync payload for Supabase
        val payloadJson = """{"level":${config.levelNumber},"score":${breakdown.totalScore},"stars":${breakdown.starsEarned},"seed":${config.seed}}"""
        dao.enqueueSyncItem(
            PendingSyncEntity(
                idempotencyKey = attemptKey,
                actionType = "LEVEL_COMPLETION",
                payloadJson = payloadJson
            )
        )

        return LevelSaveResult(
            unlockedNextLevel = newHighestUnlocked,
            previousRank = prevRank,
            newRank = newRank,
            collectedTreasureLetter = collectedTreasureLetter,
            completedTreasureWord = completedTreasureWord,
            chestReadyToOpen = newChestProgress >= LEVELS_PER_CHEST
        )
    }

    suspend fun spendHint(type: HintType): HintSpendResult {
        val profile = dao.getProfileOnce() ?: return HintSpendResult.InsufficientCredits
        return if (profile.hints >= type.hintCost) {
            val remaining = (profile.hints - type.hintCost).coerceAtLeast(0)
            dao.upsertProfile(profile.copy(hints = remaining, updatedAtMs = System.currentTimeMillis()))
            recordWalletLedger("hint_${UUID.randomUUID()}", "HINTS", -type.hintCost, "HINT_USE", type.name)
            HintSpendResult.SpentHints(type.hintCost, remaining)
        } else if (profile.coins >= type.coinCost) {
            val remaining = (profile.coins - type.coinCost).coerceAtLeast(0)
            dao.upsertProfile(profile.copy(coins = remaining, updatedAtMs = System.currentTimeMillis()))
            recordWalletLedger("hint_coin_${UUID.randomUUID()}", "COINS", -type.coinCost, "HINT_PURCHASE", type.name)
            HintSpendResult.SpentCoins(type.coinCost, remaining)
        } else {
            HintSpendResult.InsufficientCredits
        }
    }

    suspend fun awardInstantBonusCoins(amount: Int, reason: String) {
        if (amount <= 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + amount,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        recordWalletLedger("bonus_${reason}_${UUID.randomUUID()}", "COINS", amount, reason, reason)
    }

    suspend fun openMysteryChest(): ChestRewardResult? {
        val profile = dao.getProfileOnce() ?: return null
        if (profile.chestProgress < LEVELS_PER_CHEST) return null

        val reward = ChestRewardResult(coins = 180, gems = 1, hints = 2)
        val key = "chest_${System.currentTimeMillis()}_${UUID.randomUUID()}"
        recordWalletLedger("${key}_coins", "COINS", reward.coins, "MYSTERY_CHEST", "chest")
        recordWalletLedger("${key}_gems", "GEMS", reward.gems, "MYSTERY_CHEST", "chest")
        recordWalletLedger("${key}_hints", "HINTS", reward.hints, "MYSTERY_CHEST", "chest")

        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + reward.coins,
                gems = profile.gems + reward.gems,
                hints = profile.hints + reward.hints,
                chestProgress = 0,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return reward
    }

    suspend fun claimDailyReward(): Result<String> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val today = LocalDate.now().toString()
        if (profile.lastDailyClaimDate == today) {
            return Result.failure(IllegalStateException("Today's reward was already claimed!"))
        }

        val idempotencyKey = "daily_reward_$today"
        if (dao.getTransaction(idempotencyKey) != null) {
            return Result.failure(IllegalStateException("Duplicate claim blocked"))
        }

        val nextDay = (profile.dailyLoginStreak % 7) + 1
        val tier = WorldCatalog.dailyRewards[nextDay - 1]

        recordWalletLedger(idempotencyKey, "COINS", tier.coins, "DAILY_REWARD", "day_$nextDay")
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + tier.coins,
                gems = profile.gems + tier.gems,
                hints = profile.hints + tier.hints,
                dailyLoginStreak = nextDay,
                lastDailyClaimDate = today,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("Claimed Day $nextDay: ${tier.title}!")
    }

    suspend fun claimMissionReward(missionId: String): Result<String> {
        val def = WorldCatalog.missions.firstOrNull { it.id == missionId }
            ?: return Result.failure(IllegalArgumentException("Unknown mission"))
        val progress = dao.getMissionProgress(missionId)
            ?: return Result.failure(IllegalStateException("Mission not completed yet"))
        if (progress.isClaimed) return Result.failure(IllegalStateException("Already claimed"))
        if (progress.progress < def.targetCount) return Result.failure(IllegalStateException("Keep going to finish this mission!"))

        val idempotencyKey = "mission_${missionId}_${progress.periodKey}"
        if (dao.getTransaction(idempotencyKey) != null) {
            return Result.failure(IllegalStateException("Duplicate reward blocked"))
        }

        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        recordWalletLedger(idempotencyKey, "COINS", def.coinReward, "MISSION_REWARD", missionId)
        dao.upsertMissionProgress(progress.copy(isClaimed = true))
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + def.coinReward,
                totalXp = profile.totalXp + def.xpReward,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("+${def.coinReward} Coins & +${def.xpReward} XP!")
    }

    suspend fun claimAchievementReward(achievementId: String): Result<String> {
        val def = WorldCatalog.achievements.firstOrNull { it.id == achievementId }
            ?: return Result.failure(IllegalArgumentException("Unknown achievement"))
        val progress = dao.getAchievementProgress(achievementId)
            ?: return Result.failure(IllegalStateException("Achievement not unlocked"))
        if (progress.isClaimed) return Result.failure(IllegalStateException("Already claimed"))
        if (progress.progress < def.targetCount) return Result.failure(IllegalStateException("Not yet completed"))

        val idempotencyKey = "achievement_$achievementId"
        if (dao.getTransaction(idempotencyKey) != null) {
            return Result.failure(IllegalStateException("Duplicate claim blocked"))
        }

        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        recordWalletLedger(idempotencyKey, "COINS", def.coinReward, "ACHIEVEMENT_REWARD", achievementId)
        dao.upsertAchievementProgress(progress.copy(isClaimed = true))
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + def.coinReward,
                gems = profile.gems + def.gemReward,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("Unlocked ${def.title}: +${def.coinReward} Coins & +${def.gemReward} Gems!")
    }

    suspend fun buyHintPack(hintsCount: Int, coinPrice: Int): Result<String> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (profile.coins < coinPrice) return Result.failure(IllegalStateException("Not enough coins!"))
        recordWalletLedger("buy_hints_${UUID.randomUUID()}", "COINS", -coinPrice, "STORE_HINT_PACK", "hints_$hintsCount")
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - coinPrice,
                hints = profile.hints + hintsCount,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("Added +$hintsCount Hints!")
    }

    suspend fun refillLivesWithCoins(coinPrice: Int = 120): Result<String> {
        val profile = refreshRegeneratedLives()
        if (profile.lives >= MAX_LIVES) return Result.failure(IllegalStateException("Lives are already full!"))
        if (profile.coins < coinPrice) return Result.failure(IllegalStateException("Need $coinPrice coins to refill lives!"))
        recordWalletLedger("refill_lives_${UUID.randomUUID()}", "COINS", -coinPrice, "STORE_LIFE_REFILL", "full_lives")
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - coinPrice,
                lives = MAX_LIVES,
                lastLifeRegenEpochMs = System.currentTimeMillis(),
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("All 5 lives restored!")
    }

    suspend fun selectOrUnlockBoardTheme(themeId: String): Result<String> {
        val theme = WorldCatalog.boardThemeById(themeId)
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val unlocked = profile.unlockedThemeIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()

        if (theme.id in unlocked) {
            dao.upsertProfile(profile.copy(selectedBoardThemeId = theme.id, updatedAtMs = System.currentTimeMillis()))
            return Result.success("Equipped ${theme.name}!")
        }

        if (profile.coins < theme.coinPrice) {
            return Result.failure(IllegalStateException("Need ${theme.coinPrice} coins to unlock ${theme.name}!"))
        }

        unlocked.add(theme.id)
        recordWalletLedger("theme_${theme.id}", "COINS", -theme.coinPrice, "STORE_THEME", theme.id)
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins - theme.coinPrice,
                selectedBoardThemeId = theme.id,
                unlockedThemeIdsCsv = unlocked.joinToString(","),
                updatedAtMs = System.currentTimeMillis()
            )
        )
        return Result.success("Unlocked & equipped ${theme.name}!")
    }

    suspend fun syncPendingToCloud(): Result<Int> {
        if (!cloudClient.isConfigured) {
            return Result.failure(IllegalStateException("Offline Mode active. Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets to sync."))
        }
        val items = dao.getPendingSyncItems()
        var synced = 0
        for (item in items) {
            val ok = cloudClient.pushPendingSync(item.idempotencyKey, item.actionType, item.payloadJson)
            if (ok) {
                dao.updateSyncStatus(item.idempotencyKey, "SYNCED")
                synced++
            }
        }
        return Result.success(synced)
    }

    suspend fun signInSupabase(email: String, password: String): Result<String> {
        val result = cloudClient.signIn(email, password)
        return result.fold(
            onSuccess = { resp ->
                val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
                dao.upsertProfile(
                    profile.copy(
                        playerId = resp.user?.id ?: profile.playerId,
                        email = resp.user?.email ?: email,
                        isCloudLinked = true,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
                syncPendingToCloud()
                Result.success("Signed in as ${resp.user?.email ?: email}!")
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun signUpSupabase(email: String, password: String): Result<String> {
        val result = cloudClient.signUp(email, password)
        return result.fold(
            onSuccess = { resp ->
                val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
                dao.upsertProfile(
                    profile.copy(
                        playerId = resp.user?.id ?: profile.playerId,
                        email = resp.user?.email ?: email,
                        isCloudLinked = true,
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
                Result.success("Account created! Check email if confirmation is enabled.")
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun signOutSupabase() {
        cloudClient.signOut()
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(isCloudLinked = false, email = null))
    }

    suspend fun fetchRemoteLeaderboardOrNull(scope: String): List<RemoteLeaderboardEntry>? {
        return cloudClient.fetchLeaderboard(scope)
    }

    private suspend fun recordWalletLedger(
        key: String,
        currency: String,
        amount: Int,
        type: String,
        refId: String
    ) {
        dao.insertTransaction(
            WalletTransactionEntity(
                idempotencyKey = key,
                currency = currency,
                amount = amount,
                transactionType = type,
                referenceId = refId
            )
        )
    }

    private suspend fun updateMissionsAfterLevel(
        wordsFound: Int,
        diagonalWords: Int,
        bonusWords: Int,
        noHints: Boolean,
        starsEarned: Int,
        isDailyMystery: Boolean
    ) {
        val today = LocalDate.now()
        val dailyKey = today.toString()
        val weekNum = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear())
        val weeklyKey = "${today.year}-W$weekNum"

        suspend fun bump(missionId: String, periodKey: String, delta: Int) {
            if (delta <= 0) return
            val existing = dao.getMissionProgress(missionId)
            val base = if (existing != null && existing.periodKey == periodKey) existing else {
                MissionProgressEntity(missionId, periodKey, 0, false)
            }
            dao.upsertMissionProgress(base.copy(progress = base.progress + delta))
        }

        bump("daily_find_10_words", dailyKey, wordsFound)
        bump("daily_complete_3_levels", dailyKey, 1)
        bump("daily_bonus_word", dailyKey, bonusWords)
        if (noHints) bump("daily_no_hints", dailyKey, 1)
        bump("daily_diagonal_5", dailyKey, diagonalWords)

        bump("weekly_25_levels", weeklyKey, 1)
        bump("weekly_30_stars", weeklyKey, starsEarned)
        if (isDailyMystery) bump("weekly_5_daily", weeklyKey, 1)
        bump("weekly_20_bonus", weeklyKey, bonusWords)
    }

    private suspend fun updateAchievements(profile: PlayerProfileEntity) {
        val updates = listOf(
            "ach_first_word" to profile.wordsFoundTotal,
            "ach_word_master" to profile.levelsCompletedCount,
            "ach_perfect_hunter" to profile.noHintLevelsTotal,
            "ach_diagonal_expert" to profile.diagonalWordsTotal,
            "ach_speed_hunter" to profile.speedWinsTotal,
            "ach_golden_discovery" to profile.goldenWordsTotal,
            "ach_secret_finder" to profile.secretWordsTotal,
            "ach_streak_hero" to profile.bestStreak,
            "ach_legendary_explorer" to profile.levelsCompletedCount
        )
        val now = System.currentTimeMillis()
        for ((id, value) in updates) {
            val existing = dao.getAchievementProgress(id)
            val def = WorldCatalog.achievements.firstOrNull { it.id == id } ?: continue
            val unlocked = if (value >= def.targetCount) existing?.unlockedAtMs ?: now else null
            dao.upsertAchievementProgress(
                AchievementProgressEntity(
                    achievementId = id,
                    progress = value,
                    isClaimed = existing?.isClaimed == true,
                    unlockedAtMs = unlocked
                )
            )
        }
    }
}
