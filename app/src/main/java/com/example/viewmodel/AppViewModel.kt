package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameSoundEngine
import com.example.data.local.AchievementProgressEntity
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.GameSettingsEntity
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.WordHuntDatabase
import com.example.data.remote.RemoteLeaderboardEntry
import com.example.data.remote.SupabaseCloudClient
import com.example.data.repository.ChestRewardResult
import com.example.data.repository.WordHuntRepository
import com.example.engine.PlayerRankInfo
import com.example.engine.WorldCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

data class LeaderboardRowUi(
    val position: Int,
    val displayName: String,
    val avatarEmoji: String,
    val rankTitle: String,
    val scoreValue: Int,
    val levelsCompleted: Int,
    val isCurrentPlayer: Boolean
)

data class AppUiState(
    val isLoaded: Boolean = false,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val completionsByLevel: Map<Int, LevelCompletionEntity> = emptyMap(),
    val missions: Map<String, MissionProgressEntity> = emptyMap(),
    val achievements: Map<String, AchievementProgressEntity> = emptyMap(),
    val dailyChallenges: List<DailyChallengeRecordEntity> = emptyList(),
    val settings: GameSettingsEntity = GameSettingsEntity(),
    val pendingSyncCount: Int = 0,
    val millisToNextLife: Long = 0L,
    val isSupabaseConfigured: Boolean = false
) {
    val currentRank: PlayerRankInfo get() = WorldCatalog.rankForXp(profile.totalXp)
    val nextRank: PlayerRankInfo? get() = WorldCatalog.nextRankForXp(profile.totalXp)
    val isDailyRewardClaimableToday: Boolean
        get() = profile.lastDailyClaimDate != LocalDate.now().toString()
    val isDailyMysteryCompletedToday: Boolean
        get() = dailyChallenges.any { it.dateKey == LocalDate.now().toString() }
    val isMysteryChestReady: Boolean
        get() = profile.chestProgress >= WordHuntRepository.LEVELS_PER_CHEST
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = WordHuntDatabase.getInstance(application)
    val cloudClient = SupabaseCloudClient()
    val repository = WordHuntRepository(database.dao(), cloudClient)
    val soundEngine = GameSoundEngine(application)

    private val _millisToNextLife = MutableStateFlow(0L)
    private val _isLoaded = MutableStateFlow(false)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _chestRewardEvent = MutableStateFlow<ChestRewardResult?>(null)
    val chestRewardEvent: StateFlow<ChestRewardResult?> = _chestRewardEvent.asStateFlow()

    private val _rankUpEvent = MutableStateFlow<PlayerRankInfo?>(null)
    val rankUpEvent: StateFlow<PlayerRankInfo?> = _rankUpEvent.asStateFlow()

    private val _remoteLeaderboard = MutableStateFlow<List<RemoteLeaderboardEntry>?>(null)
    val remoteLeaderboard: StateFlow<List<RemoteLeaderboardEntry>?> = _remoteLeaderboard.asStateFlow()

    private val _isAuthBusy = MutableStateFlow(false)
    val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

    private data class ProgressSnapshot(
        val profile: PlayerProfileEntity,
        val completions: List<LevelCompletionEntity>,
        val missions: List<MissionProgressEntity>,
        val achievements: List<AchievementProgressEntity>,
        val dailies: List<DailyChallengeRecordEntity>
    )

    private val progressFlow = combine(
        repository.profileFlow,
        repository.completionsFlow,
        repository.missionsFlow,
        repository.achievementsFlow,
        repository.dailyChallengesFlow
    ) { profile, completions, missions, achievements, dailies ->
        ProgressSnapshot(profile, completions, missions, achievements, dailies)
    }

    val uiState: StateFlow<AppUiState> = combine(
        progressFlow,
        repository.settingsFlow,
        repository.pendingSyncCountFlow,
        _millisToNextLife,
        _isLoaded
    ) { snap, settings, pendingCount, nextLifeMs, loaded ->
        soundEngine.soundEnabled = settings.soundEnabled
        soundEngine.hapticsEnabled = settings.hapticsEnabled
        AppUiState(
            isLoaded = loaded,
            profile = snap.profile,
            completionsByLevel = snap.completions.associateBy { it.levelNumber },
            missions = snap.missions.associateBy { it.missionId },
            achievements = snap.achievements.associateBy { it.achievementId },
            dailyChallenges = snap.dailies,
            settings = settings,
            pendingSyncCount = pendingCount,
            millisToNextLife = nextLifeMs,
            isSupabaseConfigured = cloudClient.isConfigured
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            _isLoaded.value = true
        }
        // Live 1-second ticker for life regeneration countdown
        viewModelScope.launch {
            while (isActive) {
                val prof = repository.refreshRegeneratedLives()
                _millisToNextLife.value = repository.millisUntilNextLife(prof)
                delay(1000L)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun dismissChestDialog() {
        _chestRewardEvent.value = null
    }

    fun notifyRankUp(rank: PlayerRankInfo) {
        _rankUpEvent.value = rank
    }

    fun dismissRankUpDialog() {
        _rankUpEvent.value = null
    }

    fun completeOnboarding(name: String, avatar: String) {
        viewModelScope.launch {
            repository.completeOnboarding(name, avatar)
        }
    }

    fun updateProfileIdentity(name: String, avatar: String) {
        viewModelScope.launch {
            repository.updateProfileIdentity(name, avatar)
            showToast("Profile updated!")
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            repository.claimDailyReward().fold(
                onSuccess = { msg ->
                    soundEngine.playCoinReward()
                    showToast(msg)
                },
                onFailure = { err -> showToast(err.message ?: "Already claimed") }
            )
        }
    }

    fun openMysteryChest() {
        viewModelScope.launch {
            val reward = repository.openMysteryChest()
            if (reward != null) {
                soundEngine.playChestOpen()
                _chestRewardEvent.value = reward
            } else {
                showToast("Complete 3 levels to unlock the Mystery Chest!")
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            repository.claimMissionReward(missionId).fold(
                onSuccess = { msg ->
                    soundEngine.playCoinReward()
                    showToast(msg)
                },
                onFailure = { showToast(it.message ?: "Cannot claim yet") }
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        viewModelScope.launch {
            repository.claimAchievementReward(achievementId).fold(
                onSuccess = { msg ->
                    soundEngine.playGoldenOrMagicSparkle()
                    showToast(msg)
                },
                onFailure = { showToast(it.message ?: "Cannot claim yet") }
            )
        }
    }

    fun buyHintPack(hints: Int, coins: Int) {
        viewModelScope.launch {
            repository.buyHintPack(hints, coins).fold(
                onSuccess = { msg ->
                    soundEngine.playCoinReward()
                    showToast(msg)
                },
                onFailure = { showToast(it.message ?: "Purchase failed") }
            )
        }
    }

    fun refillLives() {
        viewModelScope.launch {
            repository.refillLivesWithCoins().fold(
                onSuccess = { msg ->
                    soundEngine.playGoldenOrMagicSparkle()
                    showToast(msg)
                },
                onFailure = { showToast(it.message ?: "Unable to refill lives") }
            )
        }
    }

    fun selectOrUnlockTheme(themeId: String) {
        viewModelScope.launch {
            repository.selectOrUnlockBoardTheme(themeId).fold(
                onSuccess = { msg ->
                    soundEngine.playCoinReward()
                    showToast(msg)
                },
                onFailure = { showToast(it.message ?: "Unable to unlock theme") }
            )
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(soundEnabled = enabled) } }
    }

    fun toggleMusic(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(musicEnabled = enabled) } }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(hapticsEnabled = enabled) } }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(reducedMotion = enabled) } }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings { it.copy(darkTheme = enabled) } }
    }

    fun signInSupabase(email: String, password: String) {
        viewModelScope.launch {
            _isAuthBusy.value = true
            repository.signInSupabase(email, password).fold(
                onSuccess = { showToast(it) },
                onFailure = { showToast(it.message ?: "Sign-in failed") }
            )
            _isAuthBusy.value = false
        }
    }

    fun signUpSupabase(email: String, password: String) {
        viewModelScope.launch {
            _isAuthBusy.value = true
            repository.signUpSupabase(email, password).fold(
                onSuccess = { showToast(it) },
                onFailure = { showToast(it.message ?: "Sign-up failed") }
            )
            _isAuthBusy.value = false
        }
    }

    fun signOutSupabase() {
        viewModelScope.launch {
            repository.signOutSupabase()
            showToast("Signed out. Switched to Local Offline Mode.")
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            repository.syncPendingToCloud().fold(
                onSuccess = { count -> showToast("Synced $count records to Supabase!") },
                onFailure = { showToast(it.message ?: "Sync unavailable offline") }
            )
        }
    }

    fun refreshLeaderboard(scope: String) {
        viewModelScope.launch {
            _remoteLeaderboard.value = repository.fetchRemoteLeaderboardOrNull(scope)
        }
    }
}
