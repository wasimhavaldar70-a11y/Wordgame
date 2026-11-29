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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.remote.RemoteLeaderboardEntry
import com.example.engine.WorldCatalog
import com.example.ui.components.PlayfulBackground
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.viewmodel.AppUiState
import com.example.viewmodel.LeaderboardRowUi

@Composable
fun LeaderboardScreen(
    uiState: AppUiState,
    remoteEntries: List<RemoteLeaderboardEntry>?,
    onRefreshScope: (String) -> Unit
) {
    val scopes = listOf("GLOBAL", "WEEKLY", "DAILY", "WORLD")
    val labels = listOf("🌍 Global", "📅 Weekly", "✨ Daily", "🗺️ World")
    var selectedIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedIdx) {
        onRefreshScope(scopes[selectedIdx])
    }

    val rows: List<LeaderboardRowUi> = remember(remoteEntries, uiState.profile, selectedIdx) {
        if (!remoteEntries.isNullOrEmpty()) {
            remoteEntries.sortedByDescending { it.totalXp }.mapIndexed { i, entry ->
                LeaderboardRowUi(
                    position = i + 1,
                    displayName = entry.displayName,
                    avatarEmoji = entry.avatarEmoji,
                    rankTitle = entry.rankTitle,
                    scoreValue = entry.totalXp,
                    levelsCompleted = entry.levelsCompleted,
                    isCurrentPlayer = entry.playerId == uiState.profile.playerId
                )
            }
        } else {
            // Honest Offline Personal Standings (Player's real verified local score + personal daily records)
            val playerScore = when (selectedIdx) {
                2 -> uiState.dailyChallenges.firstOrNull()?.score ?: 0
                else -> uiState.profile.totalXp
            }
            listOf(
                LeaderboardRowUi(
                    position = 1,
                    displayName = "${uiState.profile.displayName} (You)",
                    avatarEmoji = uiState.profile.avatarEmoji,
                    rankTitle = uiState.currentRank.title,
                    scoreValue = playerScore,
                    levelsCompleted = uiState.profile.levelsCompletedCount,
                    isCurrentPlayer = true
                )
            )
        }
    }

    PlayfulBackground(
        gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5), Color(0xFF1E1B4B)),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Leaderboards",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = if (uiState.isSupabaseConfigured && !remoteEntries.isNullOrEmpty()) {
                        "Live Server-Validated Rankings"
                    } else {
                        "Local Explorer Standings · Link Supabase in Profile for Global Sync"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    labels.forEachIndexed { idx, label ->
                        val active = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedIdx = idx }
                                .testTag("leaderboard_tab_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) Color.White else Color.Transparent
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) InkDeep else Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rows, key = { "${it.position}_${it.displayName}" }) { row ->
                    val medal = when (row.position) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> "#${row.position}"
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = if (row.isCurrentPlayer) Color(0xFFFFFBEB) else Color.White,
                        border = if (row.isCurrentPlayer) BorderStroke(2.5.dp, CoinGold) else null,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = medal,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.width(38.dp),
                                textAlign = TextAlign.Center
                            )
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(SunnyAmber.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(row.avatarEmoji, fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.displayName, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                                Text(
                                    text = "${row.rankTitle} · ${row.levelsCompleted} Levels",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDeep.copy(alpha = 0.7f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${row.scoreValue}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = CandyIndigo
                                )
                                Text(
                                    text = if (selectedIdx == 2) "Daily Pts" else "Verified XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkDeep.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }

                // Permanent Rank Ladder Preview Card
                item {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🏅 Permanent Rank Milestones",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDeep
                            )
                            Text(
                                text = "Ranks are permanent based on XP and never drop when losing a timed round!",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkDeep.copy(alpha = 0.7f)
                            )
                            WorldCatalog.ranks.forEach { rank ->
                                val reached = uiState.profile.totalXp >= rank.minXp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (reached) Color(0xFFECFDF5) else Color(0xFFF8FAFC))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(rank.emoji, fontSize = 22.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rank.title, style = MaterialTheme.typography.titleSmall, color = InkDeep)
                                        Text("${rank.minXp} XP · Bonus +${rank.coinReward} 🪙", style = MaterialTheme.typography.labelSmall, color = InkDeep.copy(alpha = 0.65f))
                                    }
                                    Text(
                                        text = if (reached) "✓ Unlocked" else "Locked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reached) EmeraldPopDark else Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
