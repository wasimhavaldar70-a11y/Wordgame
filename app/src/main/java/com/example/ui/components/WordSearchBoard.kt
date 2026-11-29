package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ActiveHint
import com.example.engine.BoardThemeOption
import com.example.engine.FoundWordHighlight
import com.example.engine.GeneratedPuzzle
import com.example.engine.GridPoint
import com.example.engine.HintType
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.CandyIndigo
import com.example.ui.theme.CoinGold
import com.example.ui.theme.MagicGlow
import com.example.ui.theme.WordHighlightPalette
import kotlin.math.roundToInt

/**
 * Interactive, high-FPS Canvas Word Search Board supporting dynamic 6x6 to 18x18 grids,
 * 8-direction ray-snapped finger dragging, colorful glossy word pills, Magic Letters,
 * Active Hint beams, and subtle shake feedback on invalid selection.
 */
@Composable
fun WordSearchBoard(
    puzzle: GeneratedPuzzle,
    boardTheme: BoardThemeOption,
    activeDragCells: List<GridPoint>,
    foundHighlights: List<FoundWordHighlight>,
    triggeredMagicCells: Set<GridPoint>,
    activeHint: ActiveHint?,
    shakeCounter: Int,
    reducedMotion: Boolean,
    onDragStart: (GridPoint) -> Unit,
    onDragMove: (GridPoint) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridSize = puzzle.gridSize
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeCounter) {
        if (shakeCounter > 0 && !reducedMotion) {
            val sequence = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, animationSpec = tween(38))
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "board_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (reducedMotion) 2000 else 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_val"
    )

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .testTag("word_search_board"),
        shape = RoundedCornerShape(26.dp),
        color = boardTheme.boardBg,
        border = BorderStroke(4.dp, boardTheme.frameColor),
        shadowElevation = 10.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            val boardSidePx = with(density) { minOf(maxWidth, maxHeight).toPx() }
            val cellSizePx = boardSidePx / gridSize.toFloat()

            // Dynamically scale Baloo 2 font size cleanly so letters NEVER overlap (6x6 -> 18x18)
            val fontSizeSp = remember(cellSizePx, gridSize) {
                val scaleFactor = when {
                    gridSize >= 16 -> 0.50f
                    gridSize >= 13 -> 0.52f
                    else -> 0.54f
                }
                val pxTarget = (cellSizePx * scaleFactor).coerceIn(15f, 84f)
                with(density) { pxTarget.toSp() }
            }

            val letterStyle = remember(fontSizeSp, boardTheme.letterColor) {
                TextStyle(
                    fontFamily = BalooFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSizeSp,
                    color = boardTheme.letterColor
                )
            }

            fun offsetToCell(offset: Offset): GridPoint? {
                val col = (offset.x / cellSizePx).toInt()
                val row = (offset.y / cellSizePx).toInt()
                return if (row in 0 until gridSize && col in 0 until gridSize) {
                    GridPoint(row, col)
                } else null
            }

            fun cellCenter(pt: GridPoint): Offset = Offset(
                x = (pt.col + 0.5f) * cellSizePx,
                y = (pt.row + 0.5f) * cellSizePx
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(boardTheme.boardBg, RoundedCornerShape(18.dp))
                    .pointerInput(puzzle.usedSeed, gridSize, cellSizePx) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            val startCell = offsetToCell(down.position)
                            if (startCell != null) {
                                onDragStart(startCell)
                            }
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    onDragEnd()
                                    break
                                }
                                change.consume()
                                val currentCell = offsetToCell(change.position)
                                if (currentCell != null) {
                                    onDragMove(currentCell)
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellGap = when {
                        gridSize >= 16 -> 1.0f
                        gridSize >= 13 -> 1.8f
                        else -> 3f
                    }
                    val cellCorner = when {
                        gridSize >= 16 -> 4f
                        gridSize >= 13 -> 7f
                        else -> 12f
                    }
                    val activeSet = activeDragCells.toSet()

                    // 1. Draw rounded subtle letter tiles
                    for (r in 0 until gridSize) {
                        for (c in 0 until gridSize) {
                            val left = c * cellSizePx + cellGap
                            val top = r * cellSizePx + cellGap
                            val side = (cellSizePx - cellGap * 2f).coerceAtLeast(2f)
                            drawRoundRect(
                                color = boardTheme.cellBg,
                                topLeft = Offset(left, top),
                                size = Size(side, side),
                                cornerRadius = CornerRadius(cellCorner, cellCorner)
                            )
                        }
                    }

                    // 2. Subtle tiny purple corner dot for Magic Letters (never looks like a Letter Hint circle!)
                    for (magicCell in puzzle.magicCells) {
                        if (magicCell !in triggeredMagicCells) {
                            val dotX = (magicCell.col + 0.80f) * cellSizePx
                            val dotY = (magicCell.row + 0.22f) * cellSizePx
                            drawCircle(
                                color = MagicGlow.copy(alpha = 0.72f),
                                radius = (cellSizePx * 0.075f).coerceIn(2.5f, 5.5f),
                                center = Offset(dotX, dotY)
                            )
                        }
                    }

                    // 3. Draw discovered word highlight capsules (pill ribbons)
                    val capsuleStroke = cellSizePx * 0.72f
                    for (hl in foundHighlights) {
                        if (hl.cells.isEmpty()) continue
                        val startPos = cellCenter(hl.cells.first())
                        val endPos = cellCenter(hl.cells.last())
                        val baseColor = when {
                            hl.isGolden -> CoinGold
                            hl.isSecret -> MagicGlow
                            else -> WordHighlightPalette[hl.colorIndex % WordHighlightPalette.size]
                        }
                        // Outer soft glow
                        drawLine(
                            color = baseColor.copy(alpha = 0.22f),
                            start = startPos,
                            end = endPos,
                            strokeWidth = capsuleStroke * 1.14f,
                            cap = StrokeCap.Round
                        )
                        // Vibrant solid translucent capsule
                        drawLine(
                            color = baseColor.copy(alpha = 0.56f),
                            start = startPos,
                            end = endPos,
                            strokeWidth = capsuleStroke,
                            cap = StrokeCap.Round
                        )
                    }

                    // 4. Draw Active Hint highlights (beacon rings or full magic beam)
                    if (activeHint != null && activeHint.revealedCells.isNotEmpty()) {
                        if (activeHint.type == HintType.FULL_PATH && activeHint.revealedCells.size >= 2) {
                            drawLine(
                                color = CoinGold.copy(alpha = 0.55f * pulse),
                                start = cellCenter(activeHint.revealedCells.first()),
                                end = cellCenter(activeHint.revealedCells.last()),
                                strokeWidth = capsuleStroke * 0.92f,
                                cap = StrokeCap.Round
                            )
                        } else {
                            for (hintCell in activeHint.revealedCells) {
                                val c = cellCenter(hintCell)
                                drawCircle(
                                    color = CoinGold.copy(alpha = 0.40f * pulse),
                                    radius = cellSizePx * 0.45f,
                                    center = c
                                )
                                drawCircle(
                                    color = Color(0xFFFF6D00).copy(alpha = pulse),
                                    radius = cellSizePx * 0.42f,
                                    center = c,
                                    style = Stroke(width = 4f)
                                )
                            }
                        }
                    }

                    // 5. Draw active finger-drag selection trail
                    if (activeDragCells.isNotEmpty()) {
                        val startPos = cellCenter(activeDragCells.first())
                        val endPos = cellCenter(activeDragCells.last())
                        // Outer glow
                        drawLine(
                            color = CandyIndigo.copy(alpha = 0.28f),
                            start = startPos,
                            end = endPos,
                            strokeWidth = capsuleStroke * 1.18f,
                            cap = StrokeCap.Round
                        )
                        // Active vibrant ribbon
                        drawLine(
                            color = CandyIndigo.copy(alpha = 0.78f),
                            start = startPos,
                            end = endPos,
                            strokeWidth = capsuleStroke * 0.95f,
                            cap = StrokeCap.Round
                        )
                        // Glowing start anchor dot
                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = cellSizePx * 0.40f,
                            center = startPos
                        )
                    }

                    // 6. Draw every letter cleanly centered in its square cell
                    for (r in 0 until gridSize) {
                        for (c in 0 until gridSize) {
                            val pt = GridPoint(r, c)
                            val ch = puzzle.grid[r][c].toString()
                            val isSelected = pt in activeSet
                            val styleForCell = if (isSelected) {
                                letterStyle.copy(color = Color.White)
                            } else {
                                letterStyle
                            }
                            val layoutResult = textMeasurer.measure(text = ch, style = styleForCell)
                            val center = cellCenter(pt)
                            drawText(
                                textLayoutResult = layoutResult,
                                topLeft = Offset(
                                    x = center.x - layoutResult.size.width / 2f,
                                    y = center.y - layoutResult.size.height / 2f
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
