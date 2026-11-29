package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        LevelCompletionEntity::class,
        WalletTransactionEntity::class,
        MissionProgressEntity::class,
        AchievementProgressEntity::class,
        DailyChallengeRecordEntity::class,
        PendingSyncEntity::class,
        GameSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WordHuntDatabase : RoomDatabase() {
    abstract fun dao(): WordHuntDao

    companion object {
        @Volatile
        private var INSTANCE: WordHuntDatabase? = null

        fun getInstance(context: Context): WordHuntDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordHuntDatabase::class.java,
                    "word_hunt_game.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
