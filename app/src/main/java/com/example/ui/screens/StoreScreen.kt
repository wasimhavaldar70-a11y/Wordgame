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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.WorldCatalog
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.components.TopHudBar
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralPopDark
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.viewmodel.AppUiState

@Composable
fun StoreScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onBuyHintPack: (hints: Int, coins: Int) -> Unit,
    onRefillLives: () -> Unit,
    onSelectOrUnlockTheme: (String) -> Unit
) {
    val profile = uiState.profile
    val unlockedThemes = profile.unlockedThemeIdsCsv.split(",").toSet()

    PlayfulBackground(
        gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5), Color(0xFF1E1B4B)),
        reducedMotion = uiState.settings.reducedMotion
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("store_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Hint Shop & Themes", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text("Spend earned Coins · Zero Ads · Free-to-Play!", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }

            item {
                TopHudBar(
                    lives = profile.lives,
                    millisToNextLife = uiState.millisToNextLife,
                    coins = profile.coins,
                    gems = profile.gems,
                    hints = profile.hints,
                    onStoreClick = {}
                )
            }

            // Hint Packs Section
            item {
                Text("💡 Hint Packs", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StorePackCard(
                        emoji = "💡",
                        title = "1 Hint",
                        priceText = "30 🪙",
                        tag = "buy_hint_1",
                        onClick = { onBuyHintPack(1, 30) },
                        modifier = Modifier.weight(1f)
                    )
                    StorePackCard(
                        emoji = "✨",
                        title = "4 Hints",
                        priceText = "100 🪙",
                        tag = "buy_hint_4",
                        onClick = { onBuyHintPack(4, 100) },
                        modifier = Modifier.weight(1f)
                    )
                    StorePackCard(
                        emoji = "🌟",
                        title = "10 Hints",
                        priceText = "220 🪙",
                        tag = "buy_hint_10",
                        onClick = { onBuyHintPack(10, 220) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Lives Refill Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("❤️", fontSize = 36.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Full Life Refill", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                            Text("Restore all 5 hearts instantly (or wait 30m per heart)", style = MaterialTheme.typography.bodySmall, color = InkDeep.copy(alpha = 0.7f))
                        }
                        Spacer(Modifier.width(8.dp))
                        JuicyGameButton(
                            text = if (profile.lives >= 5) "Full" else "120 🪙",
                            enabled = profile.lives < 5,
                            onClick = onRefillLives,
                            topColor = CoralPop,
                            lipColor = CoralPopDark,
                            height = 44.dp,
                            tag = "store_refill_lives_button"
                        )
                    }
                }
            }

            // Board Themes Section
            item {
                Text("🎨 Colorful Board Themes", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }

            items(WorldCatalog.boardThemes, key = { it.id }) { theme ->
                val isUnlocked = theme.id in unlockedThemes || theme.coinPrice == 0
                val isEquipped = profile.selectedBoardThemeId == theme.id

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = if (isEquipped) BorderStroke(3.dp, EmeraldPop) else null,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini theme preview tile
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.boardBg)
                                .border(3.dp, theme.frameColor, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "W",
                                style = MaterialTheme.typography.titleLarge,
                                color = theme.letterColor
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theme.name, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                            Text(theme.description, style = MaterialTheme.typography.bodySmall, color = InkDeep.copy(alpha = 0.7f))
                        }
                        Spacer(Modifier.width(8.dp))
                        JuicyGameButton(
                            text = when {
                                isEquipped -> "Active"
                                isUnlocked -> "Equip"
                                else -> "${theme.coinPrice} 🪙"
                            },
                            enabled = !isEquipped,
                            onClick = { onSelectOrUnlockTheme(theme.id) },
                            topColor = if (isUnlocked) EmeraldPop else CandyIndigo,
                            lipColor = if (isUnlocked) EmeraldPopDark else CandyIndigoDark,
                            height = 42.dp,
                            tag = "store_theme_${theme.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StorePackCard(
    emoji: String,
    title: String,
    priceText: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = InkDeep)
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SunnyAmber
            ) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
