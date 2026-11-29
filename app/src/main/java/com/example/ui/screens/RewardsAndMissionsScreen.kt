package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WorldCatalog
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.GrapeBurst
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.viewmodel.AppUiState

@Composable
fun RewardsAndMissionsScreen(
    uiState: AppUiState,
    onClaimDailyReward: () -> Unit,
    onClaimMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🎁 Daily", "🎯 Missions", "🏆 Badges")

    PlayfulBackground(
        gradientColors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF312E81)),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Rewards & Quests",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(10.dp))

                // Playful Segmented Pill Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == selectedTab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = idx }
                                .testTag("rewards_tab_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) Color.White else Color.Transparent
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) InkDeep else Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> DailyRewardsTab(uiState, onClaimDailyReward)
                1 -> MissionsTab(uiState, onClaimMission)
                else -> AchievementsTab(uiState, onClaimAchievement)
            }
        }
    }
}

@Composable
private fun DailyRewardsTab(
    uiState: AppUiState,
    onClaimDailyReward: () -> Unit
) {
    val streak = uiState.profile.dailyLoginStreak
    val nextDay = (streak % 7) + 1
    val canClaim = uiState.isDailyRewardClaimableToday

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "7-Day Adventure Calendar",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDeep
                    )
                    Text(
                        text = "Current Login Streak: $streak Days · Come back daily for the Day 7 Mystery Chest!",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkDeep.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))

                    val tiers = WorldCatalog.dailyRewards
                    // Days 1..6 in 2 rows of 3
                    for (rowIdx in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (colIdx in 0..2) {
                                val tier = tiers[rowIdx * 3 + colIdx]
                                val claimed = tier.day <= streak && !(canClaim && tier.day == nextDay)
                                val isToday = canClaim && tier.day == nextDay
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        isToday -> Color(0xFFFEF3C7)
                                        claimed -> Color(0xFFDCFCE7)
                                        else -> Color(0xFFF8FAFC)
                                    },
                                    border = BorderStroke(
                                        width = if (isToday) 2.5.dp else 1.dp,
                                        color = if (isToday) CoinGold else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "DAY ${tier.day}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CandyIndigo
                                        )
                                        Text(tier.emoji, fontSize = 26.sp)
                                        Text(
                                            text = tier.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkDeep,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (claimed) "✓ Claimed" else if (isToday) "TODAY!" else "Locked",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (claimed) EmeraldPopDark else InkDeep.copy(alpha = 0.55f)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // Day 7 Grand Mystery Chest Banner
                    val day7 = tiers[6]
                    val day7Active = canClaim && nextDay == 7
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (day7Active) Color(0xFFFEF3C7) else Color(0xFFF3E8FF),
                        border = BorderStroke(2.dp, if (day7Active) CoinGold else GrapeBurst.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(day7.emoji, fontSize = 36.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("DAY 7 GRAND REWARD", style = MaterialTheme.typography.labelSmall, color = GrapeBurst)
                                Text("Mystery Chest (400 🪙 + 2 💎 + 2 💡)", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    JuicyGameButton(
                        text = if (canClaim) "Claim Day $nextDay Reward!" else "Come Back Tomorrow!",
                        emoji = if (canClaim) "🎁" else "✅",
                        enabled = canClaim,
                        onClick = onClaimDailyReward,
                        topColor = SunnyAmber,
                        lipColor = SunnyAmberDark,
                        textColor = InkDeep,
                        tag = "claim_daily_reward_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MissionsTab(
    uiState: AppUiState,
    onClaimMission: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(WorldCatalog.missions, key = { it.id }) { mission ->
            val progressEntity = uiState.missions[mission.id]
            val current = progressEntity?.progress ?: 0
            val claimed = progressEntity?.isClaimed == true
            val ready = current >= mission.targetCount && !claimed

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = if (ready) BorderStroke(2.5.dp, EmeraldPop) else null,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (mission.isWeekly) Color(0xFFF3E8FF) else Color(0xFFE0F2FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(mission.emoji, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(mission.title, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (mission.isWeekly) Color(0xFFF3E8FF) else Color(0xFFDCFCE7)
                            ) {
                                Text(
                                    text = if (mission.isWeekly) "WEEKLY" else "DAILY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (mission.isWeekly) GrapeBurst else EmeraldPopDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${mission.description} (${minOf(current, mission.targetCount)}/${mission.targetCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDeep.copy(alpha = 0.7f)
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (current.toFloat() / mission.targetCount).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = if (ready || claimed) EmeraldPop else CandyIndigo,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (claimed) {
                        Text("✓ Done", style = MaterialTheme.typography.labelMedium, color = EmeraldPopDark)
                    } else if (ready) {
                        JuicyGameButton(
                            text = "Claim",
                            onClick = { onClaimMission(mission.id) },
                            topColor = EmeraldPop,
                            lipColor = EmeraldPopDark,
                            height = 42.dp,
                            tag = "claim_mission_${mission.id}"
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("+${mission.coinReward} 🪙", style = MaterialTheme.typography.labelMedium, color = SunnyAmberDark)
                            Text("+${mission.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = CandyIndigo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsTab(
    uiState: AppUiState,
    onClaimAchievement: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(WorldCatalog.achievements, key = { it.id }) { ach ->
            val progressEntity = uiState.achievements[ach.id]
            val current = progressEntity?.progress ?: 0
            val claimed = progressEntity?.isClaimed == true
            val ready = current >= ach.targetCount && !claimed

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = if (ready) BorderStroke(2.5.dp, CoinGold) else null,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (current >= ach.targetCount) Color(0xFFFEF3C7) else Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ach.emoji, fontSize = 26.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.title, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                        Text(
                            text = "${ach.description} (${minOf(current, ach.targetCount)}/${ach.targetCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDeep.copy(alpha = 0.7f)
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (current.toFloat() / ach.targetCount).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = CoinGold,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (claimed) {
                        Text("🏅 Earned", style = MaterialTheme.typography.labelMedium, color = EmeraldPopDark)
                    } else if (ready) {
                        JuicyGameButton(
                            text = "Claim",
                            onClick = { onClaimAchievement(ach.id) },
                            topColor = SunnyAmber,
                            lipColor = SunnyAmberDark,
                            textColor = InkDeep,
                            height = 42.dp,
                            tag = "claim_ach_${ach.id}"
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("+${ach.coinReward} 🪙", style = MaterialTheme.typography.labelMedium, color = SunnyAmberDark)
                            Text("+${ach.gemReward} 💎", style = MaterialTheme.typography.labelSmall, color = CandyIndigo)
                        }
                    }
                }
            }
        }
    }
}
