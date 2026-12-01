package com.Luzrifi2.Pevnod.presentation.gameover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.AccentTertiary
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.theme.TextSecondary
import com.Luzrifi2.Pevnod.core.theme.TrackIdle
import com.Luzrifi2.Pevnod.core.ui.HudPanel
import com.Luzrifi2.Pevnod.core.ui.PrimaryButton
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SecondaryButton
import com.Luzrifi2.Pevnod.core.ui.StarRow
import com.Luzrifi2.Pevnod.core.ui.StatEntry
import com.Luzrifi2.Pevnod.core.ui.StatRow
import com.Luzrifi2.Pevnod.domain.model.DropOutcome
import com.Luzrifi2.Pevnod.domain.model.RunResult

@Composable
fun GameOverScreen(
    result: RunResult,
    onPlayAgain: () -> Unit,
    onNextRoute: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.refresh()
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(result) {
        revealed = true
    }
    val verdictScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "verdict_scale"
    )

    val won = result.outcome == DropOutcome.LOCKED
    val verdictRes = when (result.outcome) {
        DropOutcome.LOCKED -> R.string.verdict_locked
        DropOutcome.SEALED -> R.string.verdict_sealed
        DropOutcome.OFF_TARGET -> R.string.verdict_off_target
    }
    val verdictColor = if (won) AccentSecondary else AccentPrimary

    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.92f),
            if (won) AccentPrimary.copy(alpha = 0.20f) else SurfaceAlt.copy(alpha = 0.78f),
            BgDeep.copy(alpha = 0.96f)
        )
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(verdictRes),
            style = MaterialTheme.typography.headlineMedium,
            color = verdictColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .scale(verdictScale)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.verdict_landed, result.landedColumn + 1),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(22.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
        StarRow(
            earned = result.stars,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            size = MaterialTheme.typography.headlineMedium.fontSize
        )

        Spacer(modifier = Modifier.height(14.dp))
        HudPanel(
            modifier = Modifier.fillMaxWidth().weight(1f),
            accent = verdictColor
        ) {
            ReplayCanvas(result = result, coreTint = state.coreTint)
        }

        Spacer(modifier = Modifier.height(12.dp))
        StatRow(
            entries = listOf(
                StatEntry(
                    labelRes = R.string.stat_moves_left,
                    value = result.movesLeft,
                    accent = AccentSecondary,
                    padded = true
                ),
                StatEntry(
                    labelRes = R.string.stat_flux_gained,
                    value = result.fluxGained,
                    accent = AccentTertiary
                )
            ),
            height = 80.dp
        )

        Spacer(modifier = Modifier.height(12.dp))
        if (won && result.levelIndex < GameConfig.TOTAL_ROUTES) {
            SecondaryButton(
                text = stringResource(R.string.next_route),
                onClick = onNextRoute,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        PrimaryButton(
            text = stringResource(R.string.play_again),
            onClick = onPlayAgain,
            icon = painterResource(R.drawable.ic_play),
            height = 92.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        SecondaryButton(
            text = stringResource(R.string.menu),
            onClick = onMenu,
            leading = painterResource(R.drawable.icon_home),
            height = 48.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ReplayCanvas(result: RunResult, coreTint: Long) {
    val trail = Color(coreTint)
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / GameConfig.COLS
                val cellH = size.height / GameConfig.ROWS
                for (row in 0 until GameConfig.ROWS) {
                    for (column in 0 until GameConfig.COLS) {
                        drawRect(
                            color = TrackIdle.copy(alpha = 0.55f),
                            topLeft = Offset(column * cellW + 2f, row * cellH + 2f),
                            size = Size(cellW - 4f, cellH - 4f),
                            style = Stroke(width = 1f * density)
                        )
                    }
                }
                drawRect(
                    color = AccentPrimary.copy(alpha = 0.8f),
                    topLeft = Offset(result.targetPocket * cellW + 2f, (GameConfig.ROWS - 1) * cellH + 2f),
                    size = Size(cellW - 4f, cellH - 4f),
                    style = Stroke(width = 2f * density)
                )
                val path = result.path
                for (index in 0 until path.size - 1) {
                    val from = path[index]
                    val to = path[index + 1]
                    val fromRow = if (from.row >= GameConfig.ROWS) GameConfig.ROWS - 1 else from.row
                    val toRow = if (to.row >= GameConfig.ROWS) GameConfig.ROWS - 1 else to.row
                    drawLine(
                        color = trail,
                        start = Offset((from.column + 0.5f) * cellW, (fromRow + 0.5f) * cellH),
                        end = Offset((to.column + 0.5f) * cellW, (toRow + 0.5f) * cellH),
                        strokeWidth = 2.6f * density,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(30.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            for (column in 0 until GameConfig.COLS) {
                Box(
                    modifier = Modifier.weight(1f).height(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (column == result.landedColumn) {
                        Image(
                            painter = painterResource(R.drawable.sprite_1),
                            contentDescription = stringResource(R.string.cd_orb),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.pocket_label, column + 1),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (column == result.targetPocket) AccentPrimary else TextPrimary.copy(alpha = 0.35f)
                        )
                    }
                }
            }
        }
    }
}
