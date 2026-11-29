package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.repository.ChestRewardResult
import com.example.engine.PlayerRankInfo
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CandyIndigoDark
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldEdge
import com.example.ui.theme.EmeraldPop
import com.example.ui.theme.EmeraldPopDark
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.InkDeep
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberDark
import com.example.ui.theme.WordHighlightPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Playful chunky 3D tactile button with glossy top sheen, darker 3D lip, and spring press bounce.
 */
@Composable
fun JuicyGameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = EmeraldPop,
    lipColor: Color = EmeraldPopDark,
    textColor: Color = Color.White,
    icon: ImageVector? = null,
    emoji: String? = null,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    tag: String = "juicy_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )
    val lipHeight = if (pressed && enabled) 2.dp else 5.dp

    Box(
        modifier = modifier
            .scale(scale)
            .heightIn(min = height)
            .testTag(tag)
            .clip(RoundedCornerShape(20.dp))
            .background(if (enabled) lipColor else Color(0xFF94A3B8))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(bottom = lipHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = height - 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = if (enabled) {
                            listOf(topColor.copy(alpha = 0.94f), topColor)
                        } else {
                            listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                        }
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (emoji != null) {
                    Text(text = emoji, fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FredokaFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CurrencyPill(
    emoji: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = CoinGold,
    value: String,
    subtitle: String? = null,
    containerColor: Color = Color.White.copy(alpha = 0.92f),
    borderColor: Color = Color.White,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (emoji != null) {
                Text(text = emoji, fontSize = 15.sp)
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkDeep
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = InkDeep.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

@Composable
fun TopHudBar(
    lives: Int,
    millisToNextLife: Long,
    coins: Int,
    gems: Int,
    hints: Int,
    onStoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lifeSub = if (lives < 5 && millisToNextLife > 0L) {
        val totalSec = (millisToNextLife / 1000L).toInt()
        val m = totalSec / 60
        val s = totalSec % 60
        "%d:%02d".format(m, s)
    } else null

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyPill(
            icon = Icons.Rounded.Favorite,
            iconTint = HeartCrimson,
            value = "$lives",
            subtitle = lifeSub,
            borderColor = HeartCrimson.copy(alpha = 0.35f),
            onClick = onStoreClick
        )
        CurrencyPill(
            emoji = "🪙",
            value = "$coins",
            borderColor = CoinGoldEdge.copy(alpha = 0.45f),
            onClick = onStoreClick
        )
        CurrencyPill(
            emoji = "💎",
            value = "$gems",
            borderColor = GemCyan.copy(alpha = 0.5f),
            onClick = onStoreClick
        )
        Spacer(Modifier.weight(1f))
        CurrencyPill(
            icon = Icons.Rounded.Lightbulb,
            iconTint = SunnyAmberDark,
            value = "$hints",
            borderColor = SunnyAmber.copy(alpha = 0.6f),
            onClick = onStoreClick
        )
    }
}

/**
 * Playful gradient backdrop with subtle floating bokeh circles & twinkling shapes.
 */
@Composable
fun PlayfulBackground(
    gradientColors: List<Color>,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .drawBehind {
                val w = size.width
                val h = size.height
                val offsetA = sin(drift) * 18f
                val offsetB = cos(drift) * 22f
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = w * 0.34f,
                    center = Offset(w * 0.12f + offsetA, h * 0.10f + offsetB)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.92f - offsetB, h * 0.28f + offsetA)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = w * 0.28f,
                    center = Offset(w * 0.2f + offsetB, h * 0.82f - offsetA)
                )
            }
    ) {
        content()
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    starSize: Dp = 44.dp,
    animatePop: Boolean = true
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val earned = i <= stars
            val scaleAnim = remember { Animatable(if (animatePop && earned) 0.2f else 1f) }
            LaunchedEffect(earned) {
                if (animatePop && earned) {
                    kotlinx.coroutines.delay((i - 1) * 140L)
                    scaleAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
            val verticalShift = if (i == 2) (-8).dp else 0.dp
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = if (earned) "Earned star $i" else "Empty star $i",
                tint = if (earned) CoinGold else Color(0xFFCBD5E1),
                modifier = Modifier
                    .offset(y = verticalShift)
                    .size(if (i == 2) starSize + 8.dp else starSize)
                    .scale(scaleAnim.value)
            )
        }
    }
}

@Composable
fun CelebrationConfetti(
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (reducedMotion) return
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_t"
    )
    val seeds = remember {
        List(28) { idx ->
            Triple(
                (idx * 37 % 100) / 100f,
                (idx * 53 % 100) / 100f,
                WordHighlightPalette[idx % WordHighlightPalette.size]
            )
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        seeds.forEachIndexed { i, (xFrac, startY, color) ->
            val y = ((startY + progress) % 1f) * size.height
            val sway = sin((progress * 6.28f + i).toDouble()).toFloat() * 18f
            val x = xFrac * size.width + sway
            drawCircle(
                color = color.copy(alpha = 0.85f),
                radius = if (i % 2 == 0) 7f else 5f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun MysteryChestDialog(
    reward: ChestRewardResult,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale.value),
            shape = RoundedCornerShape(30.dp),
            color = Color.White,
            border = BorderStroke(3.dp, CoinGold),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🎁", fontSize = 60.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Mystery Chest Opened!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDeep,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "You unlocked awesome treasure rewards!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDeep.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RewardBadgeTile("🪙", "+${reward.coins}", "Coins", Color(0xFFFEF3C7))
                    RewardBadgeTile("💎", "+${reward.gems}", "Gems", Color(0xFFE0F2FE))
                    RewardBadgeTile("💡", "+${reward.hints}", "Hints", Color(0xFFF3E8FF))
                }
                Spacer(Modifier.height(22.dp))
                JuicyGameButton(
                    text = "Collect Treasure!",
                    onClick = onDismiss,
                    topColor = SunnyAmber,
                    lipColor = SunnyAmberDark,
                    textColor = InkDeep,
                    tag = "collect_chest_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RankUpDialog(
    rank: PlayerRankInfo,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = Color.White,
            border = BorderStroke(3.dp, rank.badgeColor),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(rank.badgeColor.copy(alpha = 0.18f))
                        .border(3.dp, rank.badgeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = rank.emoji, fontSize = 44.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "RANK UP!",
                    style = MaterialTheme.typography.labelLarge,
                    color = CandyIndigo
                )
                Text(
                    text = rank.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDeep,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Permanent rank achieved! Bonus +${rank.coinReward} Coins awarded!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDeep.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                JuicyGameButton(
                    text = "Awesome!",
                    onClick = onDismiss,
                    topColor = CandyIndigo,
                    lipColor = CandyIndigoDark,
                    tag = "rank_up_ok_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RewardBadgeTile(emoji: String, amount: String, label: String, bg: Color) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = InkDeep
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkDeep.copy(alpha = 0.7f)
            )
        }
    }
}
