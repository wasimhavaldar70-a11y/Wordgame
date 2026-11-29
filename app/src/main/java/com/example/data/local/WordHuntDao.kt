package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordHuntDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM level_completions ORDER BY levelNumber ASC")
    fun observeCompletions(): Flow<List<LevelCompletionEntity>>

    @Query("SELECT * FROM level_completions WHERE levelNumber = :levelNumber")
    suspend fun getCompletion(levelNumber: Int): LevelCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletion(completion: LevelCompletionEntity)

    @Query("SELECT * FROM wallet_transactions WHERE idempotencyKey = :key")
    suspend fun getTransaction(key: String): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTransaction(tx: WalletTransactionEntity): Long

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAtMs DESC LIMIT 30")
    fun observeRecentTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM mission_progress")
    fun observeMissionProgress(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId")
    suspend fun getMissionProgress(missionId: String): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionProgress(progress: MissionProgressEntity)

    @Query("SELECT * FROM achievement_progress")
    fun observeAchievementProgress(): Flow<List<AchievementProgressEntity>>

    @Query("SELECT * FROM achievement_progress WHERE achievementId = :id")
    suspend fun getAchievementProgress(id: String): AchievementProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievementProgress(progress: AchievementProgressEntity)

    @Query("SELECT * FROM daily_challenge_records ORDER BY dateKey DESC")
    fun observeDailyChallenges(): Flow<List<DailyChallengeRecordEntity>>

    @Query("SELECT * FROM daily_challenge_records WHERE dateKey = :dateKey")
    suspend fun getDailyChallenge(dateKey: String): DailyChallengeRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(record: DailyChallengeRecordEntity)

    @Query("SELECT * FROM pending_sync_queue WHERE status = 'PENDING' ORDER BY createdAtMs ASC")
    suspend fun getPendingSyncItems(): List<PendingSyncEntity>

    @Query("SELECT COUNT(*) FROM pending_sync_queue WHERE status = 'PENDING'")
    fun observePendingSyncCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueueSyncItem(item: PendingSyncEntity)

    @Query("UPDATE pending_sync_queue SET status = :status WHERE idempotencyKey = :key")
    suspend fun updateSyncStatus(key: String, status: String)

    @Query("SELECT * FROM game_settings WHERE id = 1")
    fun observeSettings(): Flow<GameSettingsEntity?>

    @Query("SELECT * FROM game_settings WHERE id = 1")
    suspend fun getSettingsOnce(): GameSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: GameSettingsEntity)
}
