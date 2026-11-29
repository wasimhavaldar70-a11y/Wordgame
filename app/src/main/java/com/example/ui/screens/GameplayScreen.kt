package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.engine.GameMode
import com.example.engine.HintType
import com.example.engine.WorldCatalog
import com.example.ui.components.CelebrationConfetti
import com.example.ui.components.CurrencyPill
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.StarRatingRow
import com.example.ui.components.WordSearchBoard
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralPopDark
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.GrapeBurst
import com.example.ui.theme.GrapeBurstDark
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.InkDeep
import com.example.ui.theme.MagicGlow
import com.example.ui.theme.SkyBounce
import com.example.ui.theme.SkyBounceDark
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.WordHighlightPalette
import com.example.viewmodel.AppUiState
import com.example.viewmodel.GameplayUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameplayScreen(
    appState: AppUiState,
    gameState: GameplayUiState,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onTogglePause: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onRequestHint: (HintType) -> Unit,
    onDismissTutorial: () -> Unit,
    onDragStart: (com.example.engine.GridPoint) -> Unit,
    onDragMove: (com.example.engine.GridPoint) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onOpenStore: () -> Unit
) {
    BackHandler {
        if (gameState.isPaused) {
            onTogglePause(false)
        } else if (!gameState.isVictory && !gameState.isFailure) {
            onTogglePause(true)
        } else {
            onBack()
        }
    }

    val puzzle = gameState.puzzle ?: return
    val config = puzzle.config
    val world = WorldCatalog.worldById(config.worldId)
    val boardTheme = WorldCatalog.boardThemeById(appState.profile.selectedBoardThemeId)

    PlayfulBackground(
        gradientColors = listOf(
            world.gradientStart,
            world.gradientMid,
            Color(0xFF1E1B4B)
        ),
        reducedMotion = appState.settings.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. TOP HUD: Back, World/Level Title, Lives, Coins
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("gameplay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (config.gameMode == GameMode.CAMPAIGN) {
                            "${world.name} · Level ${config.levelNumber}"
                        } else {
                            config.title
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "${config.category.emoji} ${config.gridSize}×${config.gridSize} · ${config.complexityTierLabel} · ${gameState.liveScore} PTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }

                CurrencyPill(
                    icon = Icons.Rounded.Favorite,
                    iconTint = HeartCrimson,
                    value = "${appState.profile.lives}"
                )
                CurrencyPill(
                    icon = Icons.Rounded.Lightbulb,
                    iconTint = SunnyAmberDark,
                    value = "${appState.profile.hints}",
                    onClick = onOpenStore
                )
                CurrencyPill(
                    emoji = "🪙",
                    value = "${appState.profile.coins}",
                    onClick = onOpenStore
                )
            }

            Spacer(Modifier.height(8.dp))

            // 2. PROGRESS BAR, TIMER & ACTIVE SELECTION PREVIEW
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "${gameState.foundCount} / ${gameState.totalTargets} Words",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkDeep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                LinearProgressIndicator(
                    progress = { gameState.progressFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape),
                    color = SunnyAmber,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )

                if (gameState.currentStreak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralPop
                    ) {
                        Text(
                            text = "🔥 ${gameState.currentStreak}x",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                gameState.remainingTimerSeconds?.let { rem ->
                    val urgent = rem <= 20
                    val mins = rem / 60
                    val secs = rem % 60
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (urgent) CoralPop else Color.White.copy(alpha = 0.94f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Remaining time",
                                tint = if (urgent) Color.White else InkDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "%d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (urgent) Color.White else InkDeep
                            )
                        }
                    }
                }
            }

            // Guided Tutorial Tip OR Live Selected Word Preview Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                val preview = gameState.currentSelectedPreviewText
                if (preview.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CandyIndigo,
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 3.dp)
                        )
                    }
                } else if (gameState.bannerEvent != null) {
                    val ev = gameState.bannerEvent
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (ev.isSpecial) SunnyAmber else EmeraldPop,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = ev.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (ev.isSpecial) InkDeep else Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                } else if (gameState.showTutorialBanner && config.tutorialTip != null) {
                    Surface(
                        modifier = Modifier.clickable(onClick = onDismissTutorial),
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "💡 ${config.tutorialTip}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 3. INTERACTIVE SQUARE WORD SEARCH GRID
            WordSearchBoard(
                puzzle = puzzle,
                boardTheme = boardTheme,
                activeDragCells = gameState.activeDragCells,
                foundHighlights = gameState.foundHighlights,
                triggeredMagicCells = gameState.triggeredMagicCells,
                activeHint = gameState.activeHint,
                shakeCounter = gameState.shakeCounter,
                reducedMotion = appState.settings.reducedMotion,
                onDragStart = onDragStart,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            )

            Spacer(Modifier.height(10.dp))

            // 4. TARGET WORD LIST CARD (Compact scrollable FlowRow below the grid)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.45f, fill = true)
                    .heightIn(min = 96.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Find These Words",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDeep
                        )
                        if (puzzle.placedSecretWord != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (gameState.secretWordFound) MagicGlow else Color(0xFFF3E8FF)
                            ) {
                                Text(
                                    text = if (gameState.secretWordFound) {
                                        "🕵️ Secret Found!"
                                    } else {
                                        "🕵️ +1 Secret Word"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (gameState.secretWordFound) Color.White else MagicGlow,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            puzzle.placedTargetWords.forEachIndexed { idx, placed ->
                                val isFound = placed.word in gameState.foundTargetWords
                                val highlightColor = if (placed.isGolden) {
                                    CoinGold
                                } else {
                                    WordHighlightPalette[idx % WordHighlightPalette.size]
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isFound -> highlightColor.copy(alpha = 0.22f)
                                        placed.isGolden -> Color(0xFFFEF3C7)
                                        else -> Color(0xFFF1F5F9)
                                    },
                                    border = if (placed.isGolden && !isFound) {
                                        BorderStroke(1.5.dp, CoinGold)
                                    } else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (placed.isGolden) {
                                            Text("🌟", fontSize = 12.sp)
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = placed.word,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                textDecoration = if (isFound) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (isFound) highlightColor else InkDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 5. BOTTOM CONTROLS: 3-Tier Hint Buttons + Pause
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeHintType = gameState.activeHint?.type
                HintActionButton(
                    label = if (activeHintType == HintType.FIRST_LETTER) "Active" else "Letter",
                    costText = if (appState.profile.hints >= 1) "1💡" else "25🪙",
                    icon = Icons.Rounded.Lightbulb,
                    bgColor = SunnyAmber,
                    contentColor = InkDeep,
                    isActive = activeHintType == HintType.FIRST_LETTER,
                    canAfford = appState.profile.hints >= 1 || appState.profile.coins >= 25,
                    tag = "hint_first_letter_button",
                    onClick = { onRequestHint(HintType.FIRST_LETTER) },
                    modifier = Modifier.weight(1f)
                )
                HintActionButton(
                    label = if (activeHintType == HintType.BOOKENDS) "Active" else "Ends",
                    costText = if (appState.profile.hints >= 2) "2💡" else "45🪙",
                    icon = Icons.Rounded.Visibility,
                    bgColor = SkyBounce,
                    contentColor = Color.White,
                    isActive = activeHintType == HintType.BOOKENDS,
                    canAfford = appState.profile.hints >= 2 || appState.profile.coins >= 45,
                    tag = "hint_bookends_button",
                    onClick = { onRequestHint(HintType.BOOKENDS) },
                    modifier = Modifier.weight(1f)
                )
                HintActionButton(
                    label = if (activeHintType == HintType.FULL_PATH) "Active" else "Beam",
                    costText = if (appState.profile.hints >= 3) "3💡" else "75🪙",
                    icon = Icons.Rounded.AutoAwesome,
                    bgColor = GrapeBurst,
                    contentColor = Color.White,
                    isActive = activeHintType == HintType.FULL_PATH,
                    canAfford = appState.profile.hints >= 3 || appState.profile.coins >= 75,
                    tag = "hint_full_path_button",
                    onClick = { onRequestHint(HintType.FULL_PATH) },
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { onTogglePause(true) }
                        .testTag("gameplay_pause_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Confetti Celebration on Victory
        AnimatedVisibility(
            visible = gameState.isVictory,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CelebrationConfetti(reducedMotion = appState.settings.reducedMotion)
        }
    }

    // PAUSE DIALOG
    if (gameState.isPaused && !gameState.isVictory && !gameState.isFailure) {
        Dialog(onDismissRequest = { onTogglePause(false) }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⏸️", fontSize = 46.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Game Paused",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDeep
                    )
                    Spacer(Modifier.height(18.dp))
                    JuicyGameButton(
                        text = "Resume Puzzle",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onTogglePause(false) },
                        topColor = EmeraldPop,
                        lipColor = EmeraldPopDark,
                        tag = "pause_resume_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    JuicyGameButton(
                        text = "Restart Level",
                        icon = Icons.Rounded.Refresh,
                        onClick = onRestart,
                        topColor = SkyBounce,
                        lipColor = SkyBounceDark,
                        tag = "pause_restart_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    JuicyGameButton(
                        text = "Exit to Home",
                        onClick = onGoHome,
                        topColor = CoralPop,
                        lipColor = CoralPopDark,
                        tag = "pause_exit_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // VICTORY DIALOG
    if (gameState.isVictory && gameState.scoreBreakdown != null) {
        val bd = gameState.scoreBreakdown
        val save = gameState.saveResult
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                border = BorderStroke(3.dp, CoinGold),
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StarRatingRow(stars = bd.starsEarned, starSize = 46.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Level Complete!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDeep
                    )
                    Text(
                        text = "${bd.totalScore} Total Points · ${bd.accuracyPercent}% Accuracy",
                        style = MaterialTheme.typography.titleSmall,
                        color = CandyIndigo
                    )
                    Spacer(Modifier.height(12.dp))

                    // Reward summary pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFFEF3C7)) {
                            Text(
                                text = "+${bd.coinsEarned} 🪙",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDeep,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFE0E7FF)) {
                            Text(
                                text = "+${bd.xpEarned} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = CandyIndigo,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (save?.collectedTreasureLetter != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = if (save.completedTreasureWord) {
                                    "🏆 TREASURE COMPLETE! +350 🪙 & +3 💎!"
                                } else {
                                    "🗝️ Collected Treasure Letter '${save.collectedTreasureLetter}'!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPopDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Score Breakdown Box
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFF8FAFC)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ScoreRow("Word Points", "+${bd.wordPoints}")
                            ScoreRow("Completion Bonus", "+${bd.completionBonus}")
                            if (bd.streakBonus > 0) ScoreRow("Streak Multiplier", "+${bd.streakBonus}")
                            if (bd.perfectNoHintBonus > 0) ScoreRow("No-Hint Perfect Bonus", "+${bd.perfectNoHintBonus}")
                            if (bd.speedBonus > 0) ScoreRow("Speed Bonus", "+${bd.speedBonus}")
                            if (bd.secretAndGoldenBonus > 0) ScoreRow("Golden & Secret Bonus", "+${bd.secretAndGoldenBonus}")
                        }
                    }

                    // Educational Fun Fact of the Level
                    gameState.featuredFactWord?.takeIf { it.educationalFact.isNotBlank() }?.let { factWord ->
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF3E8FF)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "💡 Word Fact: ${factWord.text}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GrapeBurstDark
                                )
                                Text(
                                    text = factWord.educationalFact,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDeep.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    if (config.gameMode == GameMode.CAMPAIGN && config.levelNumber < 1000) {
                        JuicyGameButton(
                            text = "Next Level (${config.levelNumber + 1})",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onNextLevel(config.levelNumber + 1) },
                            topColor = EmeraldPop,
                            lipColor = EmeraldPopDark,
                            tag = "victory_next_level_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JuicyGameButton(
                            text = "Replay",
                            icon = Icons.Rounded.Refresh,
                            onClick = onRestart,
                            topColor = SunnyAmber,
                            lipColor = SunnyAmberDark,
                            textColor = InkDeep,
                            height = 48.dp,
                            tag = "victory_replay_button",
                            modifier = Modifier.weight(1f)
                        )
                        JuicyGameButton(
                            text = "Home",
                            onClick = onGoHome,
                            topColor = CandyIndigo,
                            lipColor = CandyIndigoDark,
                            height = 48.dp,
                            tag = "victory_home_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // FAILURE DIALOG (Timed challenge expired)
    if (gameState.isFailure) {
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = BorderStroke(3.dp, CoralPop),
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⏰", fontSize = 54.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Time's Up!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDeep
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "You found ${gameState.foundCount} of ${gameState.totalTargets} words! Give it another shot!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDeep.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    JuicyGameButton(
                        text = "Try Again",
                        icon = Icons.Rounded.Refresh,
                        onClick = onRestart,
                        topColor = EmeraldPop,
                        lipColor = EmeraldPopDark,
                        tag = "failure_retry_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    JuicyGameButton(
                        text = "Back to Home",
                        onClick = onGoHome,
                        topColor = CoralPop,
                        lipColor = CoralPopDark,
                        tag = "failure_home_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun HintActionButton(
    label: String,
    costText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    contentColor: Color,
    isActive: Boolean,
    canAfford: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = if (canAfford) bgColor else bgColor.copy(alpha = 0.45f),
        border = if (isActive) BorderStroke(2.5.dp, Color.White) else null,
        shadowElevation = if (isActive) 9.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = costText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = contentColor.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ScoreRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkDeep.copy(alpha = 0.72f))
        Text(value, style = MaterialTheme.typography.labelMedium, color = EmeraldPopDark)
    }
}
