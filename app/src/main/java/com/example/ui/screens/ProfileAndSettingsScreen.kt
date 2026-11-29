package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.JuicyGameButton
import com.example.ui.components.PlayfulBackground
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoralPop
import com.example.ui.theme.CoralPopDark
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SkyBounce
import com.example.ui.theme.SkyBounceDark
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.viewmodel.AppUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndSettingsScreen(
    uiState: AppUiState,
    isAuthBusy: Boolean,
    onUpdateIdentity: (String, String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSignInSupabase: (String, String) -> Unit,
    onSignUpSupabase: (String, String) -> Unit,
    onSignOutSupabase: () -> Unit,
    onSyncNow: () -> Unit
) {
    val profile = uiState.profile
    val settings = uiState.settings
    var editName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var editAvatar by remember(profile.avatarEmoji) { mutableStateOf(profile.avatarEmoji) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val avatars = remember { listOf("🦊", "🐼", "🦁", "🦄", "🐸", "🦉", "🐙", "🚀") }

    PlayfulBackground(
        gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFF1E1B4B)),
        reducedMotion = settings.reducedMotion
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Explorer Profile",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
            }

            // 1. Player Stats & Identity Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(uiState.currentRank.badgeColor.copy(alpha = 0.22f))
                                    .border(3.dp, uiState.currentRank.badgeColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(editAvatar, fontSize = 34.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.displayName, style = MaterialTheme.typography.headlineSmall, color = InkDeep)
                                Text(
                                    text = "${uiState.currentRank.emoji} ${uiState.currentRank.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CandyIndigo
                                )
                                Text(
                                    text = "${profile.totalXp} XP · ⭐ ${profile.totalStars} Stars",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDeep.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatTile("Levels", "${profile.levelsCompletedCount}", Modifier.weight(1f))
                            MiniStatTile("Words", "${profile.wordsFoundTotal}", Modifier.weight(1f))
                            MiniStatTile("Best Streak", "${profile.bestStreak}x", Modifier.weight(1f))
                            MiniStatTile("Golden", "${profile.goldenWordsTotal}", Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { if (it.length <= 20) editName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_field")
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            avatars.forEach { emoji ->
                                val selected = emoji == editAvatar
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) SunnyAmber.copy(alpha = 0.35f) else Color(0xFFF1F5F9))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) CandyIndigo else Color(0xFFE2E8F0),
                                            shape = CircleShape
                                        )
                                        .clickable { editAvatar = emoji },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 22.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        JuicyGameButton(
                            text = "Save Profile",
                            onClick = { onUpdateIdentity(editName, editAvatar) },
                            topColor = EmeraldPop,
                            lipColor = EmeraldPopDark,
                            height = 46.dp,
                            tag = "profile_save_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 2. Game Settings Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("⚙️ Audio & Accessibility", style = MaterialTheme.typography.titleLarge, color = InkDeep)
                        SettingSwitchRow("🔊 Sound Effects", settings.soundEnabled, onToggleSound, "setting_sound")
                        SettingSwitchRow("🎵 Background Ambience", settings.musicEnabled, onToggleMusic, "setting_music")
                        SettingSwitchRow("📳 Haptic Feedback", settings.hapticsEnabled, onToggleHaptics, "setting_haptics")
                        SettingSwitchRow("🌿 Reduced Motion", settings.reducedMotion, onToggleReducedMotion, "setting_reduced_motion")
                        SettingSwitchRow("🌙 Cosmic Dark Surfaces", settings.darkTheme, onToggleDarkTheme, "setting_dark_theme")
                    }
                }
            }

            // 3. Supabase Account & Cloud Sync Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, if (profile.isCloudLinked) EmeraldPop else CandyIndigo.copy(alpha = 0.25f)),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("☁️ Supabase Cloud Account", style = MaterialTheme.typography.titleLarge, color = InkDeep)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (profile.isCloudLinked) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = if (profile.isCloudLinked) "LINKED" else "OFFLINE MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (profile.isCloudLinked) EmeraldPopDark else SunnyAmberDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = if (profile.isCloudLinked) {
                                "Signed in as ${profile.email ?: "Explorer"}. Pending local sync items: ${uiState.pendingSyncCount}."
                            } else if (uiState.isSupabaseConfigured) {
                                "Sign in or register to sync your levels, wallet ledger, and leaderboard scores to Supabase."
                            } else {
                                "Playing in Offline Explorer Mode (all progress saved locally!). Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets to activate live Supabase Cloud Sync."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDeep.copy(alpha = 0.72f)
                        )

                        if (profile.isCloudLinked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                JuicyGameButton(
                                    text = "Sync Now (${uiState.pendingSyncCount})",
                                    onClick = onSyncNow,
                                    topColor = SkyBounce,
                                    lipColor = SkyBounceDark,
                                    height = 46.dp,
                                    tag = "supabase_sync_button",
                                    modifier = Modifier.weight(1f)
                                )
                                JuicyGameButton(
                                    text = "Sign Out",
                                    onClick = onSignOutSupabase,
                                    topColor = CoralPop,
                                    lipColor = CoralPopDark,
                                    height = 46.dp,
                                    tag = "supabase_signout_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("supabase_email_input")
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("supabase_password_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                JuicyGameButton(
                                    text = "Sign In",
                                    enabled = !isAuthBusy && email.contains("@") && password.length >= 6,
                                    onClick = { onSignInSupabase(email.trim(), password) },
                                    topColor = CandyIndigo,
                                    lipColor = CandyIndigoDark,
                                    height = 46.dp,
                                    tag = "supabase_signin_button",
                                    modifier = Modifier.weight(1f)
                                )
                                JuicyGameButton(
                                    text = "Sign Up",
                                    enabled = !isAuthBusy && email.contains("@") && password.length >= 6,
                                    onClick = { onSignUpSupabase(email.trim(), password) },
                                    topColor = SunnyAmber,
                                    lipColor = SunnyAmberDark,
                                    textColor = InkDeep,
                                    height = 46.dp,
                                    tag = "supabase_signup_button",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF1F5F9)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = CandyIndigo)
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkDeep.copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = InkDeep)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldPop
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
