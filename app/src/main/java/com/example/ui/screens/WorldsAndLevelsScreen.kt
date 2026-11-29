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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.DifficultySystem
import com.example.engine.WorldCatalog
import com.example.ui.components.PlayfulBackground
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoralPop
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.viewmodel.AppUiState

@Composable
fun WorldMapScreen(
    uiState: AppUiState,
    onSelectWorld: (Int) -> Unit
) {
    val highest = uiState.profile.highestUnlockedLevel

    PlayfulBackground(
        gradientColors = listOf(Color(0xFF312E81), Color(0xFF4F46E5), Color(0xFF0EA5E9)),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "World Journey",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Text(
                        text = "10 Escalating Worlds · Grids Grow 6×6 → 18×18 with Richer Vocabulary",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            items(WorldCatalog.worlds, key = { it.id }) { world ->
                val isUnlocked = highest >= world.levelStart || world.id == 1
                val diffProfile = DifficultySystem.profileForWorld(world.id)
                val completedInWorld = uiState.completionsByLevel.values.count { it.worldId == world.id }
                val starsInWorld = uiState.completionsByLevel.values
                    .filter { it.worldId == world.id }
                    .sumOf { it.bestStars }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectWorld(world.id) }
                        .testTag("world_card_${world.id}"),
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(world.gradientStart, world.gradientMid, world.gradientEnd)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(world.emoji, fontSize = 32.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WORLD ${world.id} · LEVELS ${world.levelStart}–${world.levelEnd}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = world.accentColor
                                )
                                Text(
                                    text = world.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = world.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            if (!isUnlocked) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.28f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked world",
                                        tint = Color.White,
                                        modifier = Modifier.padding(10.dp).size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Escalating Difficulty Spec Chips (Tier, Grid Size, Word Complexity)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.95f)
                            ) {
                                Text(
                                    text = "${diffProfile.tierEmoji} ${diffProfile.tierLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkDeep,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.24f)
                            ) {
                                Text(
                                    text = "📐 ${diffProfile.gridRangeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.24f)
                            ) {
                                Text(
                                    text = "🔤 ${diffProfile.wordLengthLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = world.storyIntro,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$completedInWorld / 100 Levels",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Text(
                                text = "⭐ $starsInWorld / 300 · Reward: +${world.completionCoinReward} 🪙",
                                style = MaterialTheme.typography.labelSmall,
                                color = world.accentColor
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (completedInWorld / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = SunnyAmber,
                            trackColor = Color.White.copy(alpha = 0.28f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LevelSelectionScreen(
    worldId: Int,
    uiState: AppUiState,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit
) {
    val world = WorldCatalog.worldById(worldId)
    val diffProfile = DifficultySystem.profileForWorld(worldId)
    val levels = (world.levelStart..world.levelEnd).toList()
    val highest = uiState.profile.highestUnlockedLevel

    PlayfulBackground(
        gradientColors = listOf(world.gradientStart, world.gradientMid, Color(0xFF1E1B4B)),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_select_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${world.emoji} ${world.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Levels ${world.levelStart}–${world.levelEnd} · Tap any unlocked level to play!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            // World Difficulty Overview Pill Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("world_difficulty_banner"),
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${diffProfile.tierEmoji} ${diffProfile.tierLabel} Difficulty",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Grid ${diffProfile.gridRangeLabel} (Boss ${diffProfile.bossGridSize}×${diffProfile.bossGridSize}) · ${diffProfile.wordLengthLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = diffProfile.directionSummary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 76.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(levels, key = { it }) { lvl ->
                    val completion = uiState.completionsByLevel[lvl]
                    // Allow playing unlocked levels + World 1 preview levels so players can explore freely!
                    val isUnlocked = lvl <= highest || lvl <= 3
                    val isCurrent = lvl == highest
                    val isBoss = lvl % 25 == 0 || (lvl <= 50 && lvl % 10 == 0)
                    val levelSpec = DifficultySystem.specForCampaignLevel(lvl, isBossOverride = isBoss)

                    Surface(
                        modifier = Modifier
                            .aspectRatio(0.95f)
                            .clickable(enabled = isUnlocked) { onSelectLevel(lvl) }
                            .testTag("level_tile_$lvl"),
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isCurrent -> SunnyAmber
                            completion != null -> Color.White
                            isUnlocked -> Color.White.copy(alpha = 0.92f)
                            else -> Color.White.copy(alpha = 0.24f)
                        },
                        border = BorderStroke(
                            width = if (isCurrent || isBoss) 2.5.dp else 1.dp,
                            color = when {
                                isCurrent -> Color.White
                                isBoss && isUnlocked -> CoralPop
                                else -> Color.White.copy(alpha = 0.5f)
                            }
                        ),
                        shadowElevation = if (isUnlocked) 5.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (isBoss && isUnlocked) {
                                Text("👑", fontSize = 12.sp)
                            }
                            if (isUnlocked) {
                                Text(
                                    text = "$lvl",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkDeep
                                )
                                Spacer(Modifier.height(2.dp))
                                if (completion != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                        for (s in 1..3) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = if (s <= completion.bestStars) CoinGold else Color(0xFFCBD5E1),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = if (isCurrent) "PLAY · ${levelSpec.gridSize}×${levelSpec.gridSize}" else "${levelSpec.gridSize}×${levelSpec.gridSize}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (isCurrent) InkDeep else EmeraldPop
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked level $lvl",
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "$lvl",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
