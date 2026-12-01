package com.Luzrifi2.Pevnod.presentation.game.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.MonoMedium
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TrackIdle
import com.Luzrifi2.Pevnod.presentation.game.GamePhase
import com.Luzrifi2.Pevnod.presentation.game.GameUiState
import kotlin.math.floor

@Composable
fun RouteBoardStack(
    state: GameUiState,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val boardMax = min(maxWidth, 380.dp)
        val frame = 8.dp
        val tile = floor(((boardMax - frame * 2) / GameConfig.COLS).value).dp
        val boardSize = tile * GameConfig.COLS + frame * 2
        Column(
            modifier = Modifier.width(boardSize).align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LaunchRail(state = state, tile = tile, frame = frame)
            Spacer(modifier = Modifier.height(6.dp))
            RouteBoard(
                state = state,
                tile = tile,
                frame = frame,
                boardSize = boardSize,
                onTileTap = onTileTap
            )
            Spacer(modifier = Modifier.height(6.dp))
            PocketStrip(state = state, tile = tile, frame = frame)
        }
    }
}

@Composable
private fun LaunchRail(state: GameUiState, tile: Dp, frame: Dp) {
    Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            val y = size.height - 4f
            drawLine(
                AccentSecondary.copy(alpha = 0.3f),
                Offset(0f, y),
                Offset(size.width, y),
                1.5f * density
            )
            val x = frame.toPx() + (state.launchColumn + 0.5f) * tile.toPx()
            drawLine(
                AccentSecondary,
                Offset(x, y - 10f * density),
                Offset(x, y),
                1.8f * density
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_nozzle),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = frame + tile * state.launchColumn + (tile - 20.dp) / 2)
                .size(20.dp)
                .alpha(0.45f)
        )
    }
}

@Composable
private fun RouteBoard(
    state: GameUiState,
    tile: Dp,
    frame: Dp,
    boardSize: Dp,
    onTileTap: (Int) -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    val stepMs = if (state.fastCascade) {
        GameConfig.CASCADE_FAST_MS.toInt()
    } else {
        GameConfig.CASCADE_NORMAL_MS.toInt()
    }
    val visualRow = state.orbRow.coerceIn(0, GameConfig.ROWS - 1)
    val orbX by animateDpAsState(
        targetValue = frame + tile * state.orbColumn,
        animationSpec = tween(stepMs, easing = LinearEasing),
        label = "orb_x"
    )
    val orbY by animateDpAsState(
        targetValue = frame + tile * visualRow,
        animationSpec = tween(stepMs, easing = LinearEasing),
        label = "orb_y"
    )
    val coreColor = Color(state.coreTint)

    Box(
        modifier = Modifier
            .size(boardSize)
            .clip(shape)
            .background(SurfaceAlt.copy(alpha = 0.74f))
            .border(2.dp, AccentSecondary.copy(alpha = 0.3f), shape)
    ) {
        Column(modifier = Modifier.padding(frame)) {
            for (row in 0 until GameConfig.ROWS) {
                Row {
                    for (column in 0 until GameConfig.COLS) {
                        val index = row * GameConfig.COLS + column
                        val segment = state.cells.getOrNull(index)
                        if (segment != null) {
                            RotorTile(
                                segment = segment,
                                row = row,
                                column = column,
                                tile = tile,
                                locked = state.boardLocked,
                                highContrast = state.highContrast,
                                shaking = state.shakeIndex == index,
                                shakeTick = state.shakeTick,
                                onTap = { onTileTap(index) }
                            )
                        } else {
                            Spacer(modifier = Modifier.size(tile))
                        }
                    }
                }
            }
        }
        Canvas(modifier = Modifier.matchParentSize()) {
            val framePx = frame.toPx()
            val tilePx = tile.toPx()
            val traceWidth = if (state.highContrast) 4f else 2f
            if (state.traceVisible && state.tracePath.size > 1) {
                val effect = PathEffect.dashPathEffect(
                    floatArrayOf(10f * density, 8f * density)
                )
                for (index in 0 until state.tracePath.size - 1) {
                    val from = state.tracePath[index]
                    val to = state.tracePath[index + 1]
                    drawLine(
                        color = AccentSecondary.copy(alpha = 0.85f),
                        start = Offset(
                            framePx + (from.column + 0.5f) * tilePx,
                            framePx + (from.row + 0.5f) * tilePx
                        ),
                        end = Offset(
                            framePx + (to.column + 0.5f) * tilePx,
                            framePx + (to.row + 0.5f) * tilePx
                        ),
                        strokeWidth = traceWidth * density,
                        pathEffect = effect,
                        cap = StrokeCap.Round
                    )
                }
            }
            if (state.trail.size > 1) {
                for (index in 0 until state.trail.size - 1) {
                    val from = state.trail[index]
                    val to = state.trail[index + 1]
                    drawLine(
                        color = coreColor,
                        start = Offset(
                            framePx + (from.column + 0.5f) * tilePx,
                            framePx + (from.row + 0.5f) * tilePx
                        ),
                        end = Offset(
                            framePx + (to.column + 0.5f) * tilePx,
                            framePx + (to.row + 0.5f) * tilePx
                        ),
                        strokeWidth = 2.6f * density,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        if (state.phase != GamePhase.IDLE && state.orbRow >= 0) {
            Box(
                modifier = Modifier
                    .offset(x = orbX, y = orbY)
                    .size(tile),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_orb),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(tile * 0.56f)
                )
            }
        }
    }
}

@Composable
private fun PocketStrip(state: GameUiState, tile: Dp, frame: Dp) {
    Row(modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = frame)) {
        for (column in 0 until GameConfig.COLS) {
            val isTarget = column == state.targetPocket
            val landed = column == state.landedColumn
            val accent = if (isTarget) AccentPrimary else TrackIdle
            Box(
                modifier = Modifier.size(width = tile, height = 54.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = if (isTarget) {
                        stringResource(R.string.cd_target_pocket, column + 1)
                    } else {
                        stringResource(R.string.cd_pocket, column + 1)
                    },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(tile - 16.dp)
                        .alpha(
                            when {
                                isTarget -> 1f
                                landed -> 0.8f
                                else -> 0.35f
                            }
                        )
                )
                Text(
                    text = stringResource(R.string.pocket_label, column + 1),
                    style = MonoMedium,
                    color = accent,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
