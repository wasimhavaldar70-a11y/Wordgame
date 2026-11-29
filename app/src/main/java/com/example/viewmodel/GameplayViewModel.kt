package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameSoundEngine
import com.example.data.repository.HintSpendResult
import com.example.data.repository.LevelSaveResult
import com.example.data.repository.WordHuntRepository
import com.example.engine.ActiveHint
import com.example.engine.FoundWordHighlight
import com.example.engine.GameMode
import com.example.engine.GeneratedPuzzle
import com.example.engine.GridPoint
import com.example.engine.HintType
import com.example.engine.LevelCatalog
import com.example.engine.LevelConfig
import com.example.engine.PuzzleGenerator
import com.example.engine.ScoreBreakdown
import com.example.engine.SelectionOutcome
import com.example.engine.WordEntry
import com.example.engine.WordSelectionEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GameplayBannerEvent(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String,
    val isSpecial: Boolean = false
)

data class GameplayUiState(
    val puzzle: GeneratedPuzzle? = null,
    val activeDragCells: List<GridPoint> = emptyList(),
    val foundHighlights: List<FoundWordHighlight> = emptyList(),
    val foundTargetWords: Set<String> = emptySet(),
    val secretWordFound: Boolean = false,
    val triggeredMagicCells: Set<GridPoint> = emptySet(),
    val activeHint: ActiveHint? = null,
    val wordPoints: Int = 0,
    val streakBonusTotal: Int = 0,
    val secretAndGoldenBonus: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val wrongAttempts: Int = 0,
    val diagonalWordsFound: Int = 0,
    val goldenWordFound: Boolean = false,
    val hintsUsedCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val remainingTimerSeconds: Int? = null,
    val isPaused: Boolean = false,
    val isVictory: Boolean = false,
    val isFailure: Boolean = false,
    val scoreBreakdown: ScoreBreakdown? = null,
    val saveResult: LevelSaveResult? = null,
    val shakeCounter: Int = 0,
    val bannerEvent: GameplayBannerEvent? = null,
    val featuredFactWord: WordEntry? = null,
    val showTutorialBanner: Boolean = true
) {
    val totalTargets: Int get() = puzzle?.placedTargetWords?.size ?: 0
    val foundCount: Int get() = foundTargetWords.size
    val liveScore: Int get() = wordPoints + streakBonusTotal + secretAndGoldenBonus
    val progressFraction: Float
        get() = if (totalTargets == 0) 0f else foundCount.toFloat() / totalTargets.toFloat()
    val currentSelectedPreviewText: String
        get() {
            val p = puzzle ?: return ""
            if (activeDragCells.isEmpty()) return ""
            return WordSelectionEngine.extractWord(p.grid, activeDragCells)
        }
}

class GameplayViewModel(
    private val repository: WordHuntRepository,
    private val soundEngine: GameSoundEngine,
    private val onRankUp: (com.example.engine.PlayerRankInfo) -> Unit
) : ViewModel() {

    private val _state = MutableStateFlow(GameplayUiState())
    val state: StateFlow<GameplayUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var bannerJob: Job? = null
    private var hintClearJob: Job? = null
    private var dragStartCell: GridPoint? = null
    private var lastDraggedCell: GridPoint? = null

    fun startCampaignLevel(levelNumber: Int) {
        startWithConfig(LevelCatalog.getLevelConfig(levelNumber))
    }

    fun startDailyMystery() {
        startWithConfig(LevelCatalog.getDailyMysteryConfig())
    }

    fun startWordRush(durationSeconds: Int) {
        startWithConfig(LevelCatalog.getWordRushConfig(durationSeconds))
    }

    fun startBossChallenge(tier: Int = 1) {
        startWithConfig(LevelCatalog.getBossChallengeConfig(tier))
    }

    fun restartCurrentLevel() {
        val currentConfig = _state.value.puzzle?.config ?: return
        val freshConfig = if (currentConfig.gameMode == GameMode.WORD_RUSH) {
            LevelCatalog.getWordRushConfig(currentConfig.timerSeconds ?: 60)
        } else {
            currentConfig
        }
        startWithConfig(freshConfig)
    }

    private fun startWithConfig(config: LevelConfig) {
        timerJob?.cancel()
        bannerJob?.cancel()
        hintClearJob?.cancel()
        dragStartCell = null
        lastDraggedCell = null

        val generated = PuzzleGenerator.generate(config)
        _state.value = GameplayUiState(
            puzzle = generated,
            remainingTimerSeconds = config.timerSeconds,
            featuredFactWord = generated.placedTargetWords.firstOrNull()?.entry,
            showTutorialBanner = config.tutorialTip != null
        )
        startTimerLoop()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val s = _state.value
                if (s.isPaused || s.isVictory || s.isFailure || s.puzzle == null) continue

                val nextElapsed = s.elapsedSeconds + 1
                val rem = s.remainingTimerSeconds
                if (rem != null) {
                    val nextRem = (rem - 1).coerceAtLeast(0)
                    if (nextRem == 0) {
                        _state.update {
                            it.copy(
                                elapsedSeconds = nextElapsed,
                                remainingTimerSeconds = 0,
                                isFailure = true,
                                activeDragCells = emptyList()
                            )
                        }
                        soundEngine.playLevelFailure()
                        repository.consumeLifeOnTimedFailure()
                        break
                    } else {
                        if (nextRem in 1..10) {
                            soundEngine.playTimerTick(urgent = nextRem <= 5)
                        }
                        _state.update {
                            it.copy(elapsedSeconds = nextElapsed, remainingTimerSeconds = nextRem)
                        }
                    }
                } else {
                    _state.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    fun dismissTutorialBanner() {
        _state.update { it.copy(showTutorialBanner = false) }
    }

    fun togglePause(paused: Boolean) {
        _state.update { it.copy(isPaused = paused, activeDragCells = emptyList()) }
    }

    fun onDragStart(cell: GridPoint) {
        val s = _state.value
        if (s.isPaused || s.isVictory || s.isFailure || s.puzzle == null) return
        dragStartCell = cell
        lastDraggedCell = cell
        soundEngine.playLetterSelect(0)
        _state.update { it.copy(activeDragCells = listOf(cell)) }
    }

    fun onDragMove(cell: GridPoint) {
        val s = _state.value
        val puzzle = s.puzzle ?: return
        val start = dragStartCell ?: return
        if (s.isPaused || s.isVictory || s.isFailure) return
        if (cell == lastDraggedCell) return

        lastDraggedCell = cell
        val path = WordSelectionEngine.computeStraightLinePath(start, cell, puzzle.gridSize)
        if (path != s.activeDragCells) {
            soundEngine.playLetterSelect((path.size - 1).coerceAtLeast(0))
            _state.update { it.copy(activeDragCells = path) }
        }
    }

    fun onDragCancel() {
        dragStartCell = null
        lastDraggedCell = null
        _state.update { it.copy(activeDragCells = emptyList()) }
    }

    fun onDragEnd() {
        val s = _state.value
        val puzzle = s.puzzle
        val cells = s.activeDragCells
        dragStartCell = null
        lastDraggedCell = null

        if (puzzle == null || cells.size < 2 || s.isPaused || s.isVictory || s.isFailure) {
            _state.update { it.copy(activeDragCells = emptyList()) }
            return
        }

        when (
            val outcome = WordSelectionEngine.evaluateSelection(
                puzzle = puzzle,
                selectedCells = cells,
                alreadyFoundWords = s.foundTargetWords,
                secretWordAlreadyFound = s.secretWordFound,
                currentStreak = s.currentStreak,
                triggeredMagicCells = s.triggeredMagicCells
            )
        ) {
            is SelectionOutcome.TargetWordFound -> handleTargetWordFound(outcome)
            is SelectionOutcome.SecretWordFound -> handleSecretWordFound(outcome)
            is SelectionOutcome.AlreadyFound -> {
                _state.update { it.copy(activeDragCells = emptyList()) }
            }
            SelectionOutcome.Invalid -> {
                soundEngine.playInvalidWord()
                _state.update {
                    it.copy(
                        activeDragCells = emptyList(),
                        currentStreak = 0,
                        wrongAttempts = it.wrongAttempts + 1,
                        shakeCounter = it.shakeCounter + 1
                    )
                }
            }
        }
    }

    private fun handleTargetWordFound(outcome: SelectionOutcome.TargetWordFound) {
        val s = _state.value
        val puzzle = s.puzzle ?: return
        val word = outcome.placedWord.word
        val nextFoundWords = s.foundTargetWords + word
        val colorIdx = s.foundHighlights.size
        val highlight = FoundWordHighlight(
            word = word,
            cells = outcome.selectedCells,
            colorIndex = colorIdx,
            isGolden = outcome.isGolden,
            isSecret = false
        )

        val newlyTriggeredMagic = if (outcome.triggeredMagicLetter) {
            outcome.selectedCells.filter { it in puzzle.magicCells }.toSet()
        } else emptySet()

        // Magic Letter gives an instant +15 Coin sparkle bonus (NEVER auto-activates a Letter Hint!)
        if (outcome.triggeredMagicLetter) {
            viewModelScope.launch {
                repository.awardInstantBonusCoins(15, "MAGIC_LETTER")
            }
        }

        if (outcome.isGolden || outcome.triggeredMagicLetter) {
            soundEngine.playGoldenOrMagicSparkle()
        } else {
            soundEngine.playWordFound(outcome.streakCount)
        }

        val bannerTitle = when {
            outcome.isGolden -> "🌟 GOLDEN WORD! +${outcome.pointsAwarded} PTS & +50 COINS!"
            outcome.triggeredMagicLetter -> "✨ MAGIC LETTER! +${outcome.pointsAwarded} PTS & +15 🪙!"
            outcome.streakCount >= 2 -> "🔥 ${outcome.streakCount}x STREAK! +${outcome.pointsAwarded + outcome.streakBonus} PTS"
            else -> "✨ $word FOUND! +${outcome.pointsAwarded} PTS"
        }
        val bannerSubtitle = outcome.placedWord.entry.definition.ifBlank { "Awesome find!" }
        postBanner(bannerTitle, bannerSubtitle, isSpecial = outcome.isGolden || outcome.triggeredMagicLetter)

        // Clear any player-activated hint once its target word has been found
        val updatedActiveHint = if (s.activeHint?.targetWord == word) null else s.activeHint

        val allFound = nextFoundWords.size >= puzzle.placedTargetWords.size
        val updatedWordPoints = s.wordPoints + outcome.pointsAwarded
        val updatedStreakBonus = s.streakBonusTotal + outcome.streakBonus
        val updatedSpecialBonus = s.secretAndGoldenBonus + if (outcome.isGolden) 90 else 0
        val updatedBestStreak = maxOf(s.bestStreak, outcome.streakCount)
        val updatedDiagonals = s.diagonalWordsFound + if (outcome.isDiagonal) 1 else 0
        val updatedGoldenFound = s.goldenWordFound || outcome.isGolden

        _state.update {
            it.copy(
                activeDragCells = emptyList(),
                foundHighlights = it.foundHighlights + highlight,
                foundTargetWords = nextFoundWords,
                triggeredMagicCells = it.triggeredMagicCells + newlyTriggeredMagic,
                activeHint = updatedActiveHint,
                wordPoints = updatedWordPoints,
                streakBonusTotal = updatedStreakBonus,
                secretAndGoldenBonus = updatedSpecialBonus,
                currentStreak = outcome.streakCount,
                bestStreak = updatedBestStreak,
                diagonalWordsFound = updatedDiagonals,
                goldenWordFound = updatedGoldenFound,
                featuredFactWord = outcome.placedWord.entry
            )
        }

        if (allFound) {
            completeLevel()
        }
    }

    private fun handleSecretWordFound(outcome: SelectionOutcome.SecretWordFound) {
        soundEngine.playGoldenOrMagicSparkle()
        val s = _state.value
        val highlight = FoundWordHighlight(
            word = outcome.placedWord.word,
            cells = outcome.selectedCells,
            colorIndex = 3,
            isGolden = false,
            isSecret = true
        )
        postBanner(
            title = "🕵️ SECRET WORD: ${outcome.placedWord.word}!",
            subtitle = "+${outcome.bonusPoints} PTS & +${outcome.bonusCoins} BONUS COINS!",
            isSpecial = true
        )
        _state.update {
            it.copy(
                activeDragCells = emptyList(),
                foundHighlights = it.foundHighlights + highlight,
                secretWordFound = true,
                secretAndGoldenBonus = it.secretAndGoldenBonus + outcome.bonusPoints,
                featuredFactWord = outcome.placedWord.entry
            )
        }
    }

    private fun completeLevel() {
        timerJob?.cancel()
        val s = _state.value
        val puzzle = s.puzzle ?: return
        val breakdown = WordSelectionEngine.calculateCompletionBreakdown(
            config = puzzle.config,
            wordPoints = s.wordPoints,
            streakBonus = s.streakBonusTotal,
            secretAndGoldenBonus = s.secretAndGoldenBonus,
            hintsUsed = s.hintsUsedCount,
            wrongAttempts = s.wrongAttempts,
            wordsFoundCount = s.foundTargetWords.size,
            elapsedSeconds = s.elapsedSeconds,
            remainingTimerSeconds = s.remainingTimerSeconds
        )

        soundEngine.playLevelVictory()
        _state.update {
            it.copy(
                isVictory = true,
                scoreBreakdown = breakdown
            )
        }

        viewModelScope.launch {
            val saveRes = repository.recordLevelCompletion(
                config = puzzle.config,
                breakdown = breakdown,
                wordsFoundCount = s.foundTargetWords.size + if (s.secretWordFound) 1 else 0,
                diagonalWordsCount = s.diagonalWordsFound,
                goldenFound = s.goldenWordFound,
                secretFound = s.secretWordFound,
                hintsUsed = s.hintsUsedCount,
                bestStreakInLevel = s.bestStreak,
                elapsedSeconds = s.elapsedSeconds
            )
            _state.update { it.copy(saveResult = saveRes) }
            if (saveRes.newRank.level > saveRes.previousRank.level) {
                onRankUp(saveRes.newRank)
            }
        }
    }

    fun requestHint(type: HintType, onInsufficientBalance: () -> Unit) {
        val s = _state.value
        val puzzle = s.puzzle ?: return
        if (s.isPaused || s.isVictory || s.isFailure) return

        val remainingWords = puzzle.placedTargetWords.filter { it.word !in s.foundTargetWords }
        if (remainingWords.isEmpty()) return

        // If this exact hint is already glowing on a word, pick the next unhinted word (or avoid double-charging!)
        val currentHint = s.activeHint
        val targetWord = if (currentHint != null && currentHint.type == type) {
            val another = remainingWords.firstOrNull { it.word != currentHint.targetWord }
            if (another == null) {
                postBanner("💡 Already Revealed!", "Find \"${currentHint.targetWord}\" on the board!", isSpecial = false)
                return
            }
            another
        } else {
            remainingWords.first()
        }

        viewModelScope.launch {
            val spendResult = repository.spendHint(type)
            if (spendResult is HintSpendResult.InsufficientCredits) {
                onInsufficientBalance()
                return@launch
            }

            soundEngine.playHintActivate()
            val cellsToReveal = when (type) {
                HintType.FIRST_LETTER -> listOf(targetWord.cells.first())
                HintType.BOOKENDS -> listOf(targetWord.cells.first(), targetWord.cells.last()).distinct()
                HintType.FULL_PATH -> targetWord.cells
            }

            val hint = ActiveHint(type, targetWord.word, cellsToReveal)
            _state.update {
                it.copy(
                    activeHint = hint,
                    hintsUsedCount = it.hintsUsedCount + 1
                )
            }

            val costTag = when (spendResult) {
                is HintSpendResult.SpentHints -> "-${spendResult.spent} 💡 (${spendResult.remainingHints} left)"
                is HintSpendResult.SpentCoins -> "-${spendResult.spent} 🪙 (${spendResult.remainingCoins} left)"
                HintSpendResult.InsufficientCredits -> ""
            }
            postBanner(
                title = "💡 ${type.title}! $costTag",
                subtitle = "Look closely for \"${targetWord.word}\"!",
                isSpecial = true
            )

            // Full-path beam glows temporarily (4.5s) then fades cleanly; letter/bookend stays until found
            if (type == HintType.FULL_PATH) {
                hintClearJob?.cancel()
                hintClearJob = viewModelScope.launch {
                    delay(4500L)
                    _state.update { current ->
                        if (current.activeHint?.createdAtMs == hint.createdAtMs) {
                            current.copy(activeHint = null)
                        } else current
                    }
                }
            }
        }
    }

    private fun postBanner(title: String, subtitle: String, isSpecial: Boolean) {
        bannerJob?.cancel()
        val event = GameplayBannerEvent(title = title, subtitle = subtitle, isSpecial = isSpecial)
        _state.update { it.copy(bannerEvent = event) }
        bannerJob = viewModelScope.launch {
            delay(2600L)
            _state.update { current ->
                if (current.bannerEvent?.id == event.id) current.copy(bannerEvent = null) else current
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        bannerJob?.cancel()
        hintClearJob?.cancel()
        super.onCleared()
    }
}
