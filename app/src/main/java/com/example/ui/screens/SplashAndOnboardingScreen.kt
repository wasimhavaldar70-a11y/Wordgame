package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoralPop
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.GrapeBurst
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isLoaded: Boolean,
    hasCompletedOnboarding: Boolean,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val logoScale = remember { Animatable(0.4f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(isLoaded, hasCompletedOnboarding) {
        if (isLoaded) {
            delay(1100L)
            if (hasCompletedOnboarding) {
                onNavigateToHome()
            } else {
                onNavigateToOnboarding()
            }
        }
    }

    PlayfulBackground(
        gradientColors = listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF7C3AED))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(164.dp)
                    .scale(logoScale.value),
                shape = RoundedCornerShape(36.dp),
                border = BorderStroke(4.dp, SunnyAmber),
                shadowElevation = 18.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_word_hunt_foreground_1795887194829),
                    contentDescription = stringResource(R.string.cd_word_hunt_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "WORD HUNT",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = SunnyAmber
            ) {
                Text(
                    text = "Find the Words. Unlock the Mystery.",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDeep,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onFinish: (playerName: String, avatarEmoji: String) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var playerName by remember { mutableStateOf("Word Explorer") }
    var selectedAvatar by remember { mutableStateOf("🦊") }
    val avatars = remember { listOf("🦊", "🐼", "🦁", "🦄", "🐸", "🦉", "🐙", "🚀") }

    val pageBg = when (step) {
        0 -> listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5), Color(0xFF7C3AED))
        1 -> listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF4338CA))
        else -> listOf(Color(0xFF10B981), Color(0xFF0EA5E9), Color(0xFF4F46E5))
    }

    PlayfulBackground(gradientColors = pageBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .size(width = if (idx == step) 28.dp else 10.dp, height = 10.dp)
                                .clip(CircleShape)
                                .background(if (idx == step) SunnyAmber else Color.White.copy(alpha = 0.4f))
                        )
                    }
                }
                TextButton(
                    onClick = { onFinish(playerName, selectedAvatar) },
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color.White,
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (step) {
                        0 -> {
                            Text("🔎✨", fontSize = 64.sp)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Swipe Across 8 Directions!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDeep,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Drag smoothly horizontally, vertically, diagonally—even backwards! Watch every found word glow in candy colors.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkDeep.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                        1 -> {
                            Text("🎁🌟🔥", fontSize = 62.sp)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Magic Letters & Secret Words",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDeep,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Sparkle Magic Letters, hunt rare Golden & Secret Words, beat Daily Mysteries, and unlock 10 themed Worlds with 1,000+ levels!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkDeep.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                        else -> {
                            Text(selectedAvatar, fontSize = 64.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Choose Your Explorer!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkDeep,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = playerName,
                                onValueChange = { if (it.length <= 20) playerName = it },
                                label = { Text("Explorer Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CandyIndigo,
                                    focusedLabelColor = CandyIndigo
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )
                            Spacer(Modifier.height(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                avatars.forEach { emoji ->
                                    val chosen = emoji == selectedAvatar
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(if (chosen) SunnyAmber.copy(alpha = 0.35f) else Color(0xFFF1F5F9))
                                            .border(
                                                width = if (chosen) 3.dp else 1.dp,
                                                color = if (chosen) CandyIndigo else Color(0xFFE2E8F0),
                                                shape = CircleShape
                                            )
                                            .clickable { selectedAvatar = emoji },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 26.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            JuicyGameButton(
                text = if (step < 2) "Next Adventure" else "Start Playing!",
                emoji = if (step < 2) "👉" else "🎮",
                onClick = {
                    if (step < 2) step++ else onFinish(playerName, selectedAvatar)
                },
                topColor = if (step < 2) SunnyAmber else EmeraldPop,
                lipColor = if (step < 2) SunnyAmberDark else EmeraldPopDark,
                textColor = if (step < 2) InkDeep else Color.White,
                tag = "onboarding_next_button",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
