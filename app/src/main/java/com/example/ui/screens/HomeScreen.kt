package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.repository.WordHuntRepository
import com.example.engine.LevelCatalog
import com.example.engine.WorldCatalog
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.TopHudBar
import com.example.ui.theme.BerryPink
import com.example.ui.theme.BerryPinkDark
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralPopDark
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.GrapeBurst
import com.example.ui.theme.GrapeBurstDark
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SkyBounce
import com.example.ui.theme.SkyBounceDark
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.viewmodel.AppUiState

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onPlayCampaignLevel: (Int) -> Unit,
    onPlayDailyMystery: () -> Unit,
    onPlayWordRush: (Int) -> Unit,
    onPlayBossChallenge: () -> Unit,
    onOpenMysteryChest: () -> Unit,
    onNavigateToWorlds: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToStore: () -> Unit,
    onNavigateToRankDetails: () -> Unit
) {
    val profile = uiState.profile
    val currentWorld = WorldCatalog.worldForLevel(profile.highestUnlockedLevel)
    val nextLevelConfig = remember(profile.highestUnlockedLevel) {
        LevelCatalog.getLevelConfig(profile.highestUnlockedLevel)
    }
    var showRushDialog by remember { mutableStateOf(false) }

    PlayfulBackground(
        gradientColors = listOf(
            currentWorld.gradientStart,
            currentWorld.gradientMid,
            Color(0xFF312E81)
        ),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Currency & Lives HUD
            item {
                TopHudBar(
                    lives = profile.lives,
                    millisToNextLife = uiState.millisToNextLife,
                    coins = profile.coins,
                    gems = profile.gems,
                    hints = profile.hints,
                    onStoreClick = onNavigateToStore
                )
            }

            // 2. Explorer Rank Card + Daily Reward Shortcut
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToRankDetails)
                            .testTag("home_rank_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(uiState.currentRank.badgeColor.copy(alpha = 0.2f))
                                    .border(2.dp, uiState.currentRank.badgeColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(profile.avatarEmoji, fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkDeep,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(uiState.currentRank.emoji, fontSize = 14.sp)
                                }
                                Text(
                                    text = "${uiState.currentRank.title} · ${profile.totalXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CandyIndigo
                                )
                                val nextXp = uiState.nextRank?.minXp ?: (profile.totalXp + 1)
                                val baseXp = uiState.currentRank.minXp
                                val frac = if (uiState.nextRank == null) 1f else {
                                    ((profile.totalXp - baseXp).toFloat() / (nextXp - baseXp).coerceAtLeast(1)).coerceIn(0f, 1f)
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = uiState.currentRank.badgeColor,
                                    trackColor = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    // Daily Reward Bell / Gift Pill
                    Surface(
                        modifier = Modifier
                            .size(64.dp)
                            .clickable(onClick = onNavigateToRewards)
                            .testTag("home_daily_reward_button"),
                        shape = RoundedCornerShape(22.dp),
                        color = if (uiState.isDailyRewardClaimableToday) SunnyAmber else Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = "Daily Rewards",
                                tint = InkDeep,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = if (uiState.isDailyRewardClaimableToday) "CLAIM!" else "Gifts",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = InkDeep
                            )
                        }
                    }
                }
            }

            // 3. HERO PLAY CARD — Current World & Next Level
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White,
                    border = BorderStroke(3.dp, Color.White.copy(alpha = 0.85f)),
                    shadowElevation = 12.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = currentWorld.gradientStart.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${currentWorld.emoji} WORLD ${currentWorld.id} · ${currentWorld.name.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = currentWorld.gradientStart,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "⭐ ${profile.totalStars}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Level ${profile.highestUnlockedLevel}: ${nextLevelConfig.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkDeep
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${nextLevelConfig.category.emoji} ${nextLevelConfig.category.displayName} · ${nextLevelConfig.gridSize}×${nextLevelConfig.gridSize} Grid · ${nextLevelConfig.targetWords.size} Words · ${nextLevelConfig.complexityTierLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDeep.copy(alpha = 0.72f)
                        )

                        Spacer(Modifier.height(16.dp))

                        JuicyGameButton(
                            text = "PLAY LEVEL ${profile.highestUnlockedLevel}",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onPlayCampaignLevel(profile.highestUnlockedLevel) },
                            topColor = EmeraldPop,
                            lipColor = EmeraldPopDark,
                            height = 60.dp,
                            tag = "home_play_next_level_button",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            JuicyGameButton(
                                text = "World Map",
                                emoji = "🗺️",
                                onClick = onNavigateToWorlds,
                                topColor = SkyBounce,
                                lipColor = SkyBounceDark,
                                height = 48.dp,
                                tag = "home_world_map_button",
                                modifier = Modifier.weight(1f)
                            )
                            JuicyGameButton(
                                text = "Hint Shop",
                                icon = Icons.Rounded.Storefront,
                                onClick = onNavigateToStore,
                                topColor = GrapeBurst,
                                lipColor = GrapeBurstDark,
                                height = 48.dp,
                                tag = "home_store_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. MYSTERY CHEST & HIDDEN TREASURE ROW
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (uiState.isMysteryChestReady) onOpenMysteryChest()
                        }
                        .testTag("home_mystery_chest_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = if (uiState.isMysteryChestReady) Color(0xFFFFFBEB) else Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(
                        width = if (uiState.isMysteryChestReady) 3.dp else 1.5.dp,
                        color = if (uiState.isMysteryChestReady) CoinGold else Color.White
                    ),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isMysteryChestReady) "🎁✨" else "🧰",
                            fontSize = 36.sp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isMysteryChestReady) "Mystery Chest Ready!" else "Mystery Chest Milestone",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDeep
                            )
                            Text(
                                text = if (uiState.isMysteryChestReady) {
                                    "Tap to burst open coins, gems & hints!"
                                } else {
                                    "Complete ${WordHuntRepository.LEVELS_PER_CHEST - profile.chestProgress} more levels to unlock!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkDeep.copy(alpha = 0.7f)
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = {
                                    (profile.chestProgress.toFloat() / WordHuntRepository.LEVELS_PER_CHEST).coerceIn(0f, 1f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = SunnyAmber,
                                trackColor = Color(0xFFE2E8F0)
                            )
                        }
                        if (uiState.isMysteryChestReady) {
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SunnyAmber
                            ) {
                                Text(
                                    text = "OPEN!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkDeep,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. HIDDEN TREASURE WORD COLLECTOR (T-R-E-A-S-U-R-E)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 5.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🗝️ Hidden Treasure Hunt",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDeep
                            )
                            Text(
                                text = "+350 🪙 +3 💎",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunnyAmberDark
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WorldCatalog.TREASURE_WORD.forEachIndexed { idx, ch ->
                                val collected = (profile.treasureCollectedMask and (1 shl idx)) != 0
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (collected) {
                                                Brush.verticalGradient(listOf(SunnyAmber, SunnyAmberDark))
                                            } else {
                                                Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0)))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (collected) Color.White else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. SPECIAL MODES: DAILY MYSTERY, WORD RUSH, BOSS CHALLENGE
            item {
                Text(
                    text = "Special Challenges",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Daily Mystery Card
                    SpecialModeCard(
                        title = "Daily Mystery",
                        subtitle = if (uiState.isDailyMysteryCompletedToday) "Completed Today! ✓" else "Global puzzle · +1 💎",
                        emoji = "📅",
                        gradient = listOf(Color(0xFF06B6D4), Color(0xFF2563EB)),
                        tag = "home_daily_mystery_card",
                        onClick = onPlayDailyMystery,
                        modifier = Modifier.weight(1f)
                    )

                    // Word Rush Timed Mode Card
                    SpecialModeCard(
                        title = "Word Rush",
                        subtitle = "60s · 120s · 180s Sprint",
                        emoji = "⚡",
                        gradient = listOf(CoralPop, BerryPink),
                        tag = "home_word_rush_card",
                        onClick = { showRushDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                // Boss Word Challenge Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPlayBossChallenge)
                        .testTag("home_boss_challenge_card"),
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFDB2777), Color(0xFFF59E0B)))
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👑", fontSize = 40.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Boss Word Challenge",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Conquer a giant 12×12 board for double XP & bonus Gems!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = null,
                            tint = SunnyAmber,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }

    if (showRushDialog) {
        WordRushPickerDialog(
            lives = profile.lives,
            onDismiss = { showRushDialog = false },
            onSelectSeconds = { sec ->
                showRushDialog = false
                onPlayWordRush(sec)
            }
        )
    }
}

@Composable
private fun SpecialModeCard(
    title: String,
    subtitle: String,
    emoji: String,
    gradient: List<Color>,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun WordRushPickerDialog(
    lives: Int,
    onDismiss: () -> Unit,
    onSelectSeconds: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("⚡", fontSize = 46.sp)
                Text(
                    text = "Word Rush Mode",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDeep
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (lives > 0) "Pick a countdown challenge! Losing a rush uses 1 life." else "You have 0 lives! Wait for regen or refill in Shop.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkDeep.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(16.dp))
                JuicyGameButton(
                    text = "60s Quick Blitz (8×8)",
                    icon = Icons.Rounded.Bolt,
                    enabled = lives > 0,
                    onClick = { onSelectSeconds(60) },
                    topColor = EmeraldPop,
                    lipColor = EmeraldPopDark,
                    tag = "rush_60_btn",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                JuicyGameButton(
                    text = "120s Classic Rush (10×10)",
                    icon = Icons.Rounded.CalendarMonth,
                    enabled = lives > 0,
                    onClick = { onSelectSeconds(120) },
                    topColor = CoralPop,
                    lipColor = CoralPopDark,
                    tag = "rush_120_btn",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                JuicyGameButton(
                    text = "180s Mega Sprint (12×12)",
                    icon = Icons.Rounded.Whatshot,
                    enabled = lives > 0,
                    onClick = { onSelectSeconds(180) },
                    topColor = CandyIndigo,
                    lipColor = CandyIndigoDark,
                    tag = "rush_180_btn",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                JuicyGameButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    topColor = BerryPink,
                    lipColor = BerryPinkDark,
                    height = 46.dp,
                    tag = "rush_cancel_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
