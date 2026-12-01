package com.Luzrifi2.Pevnod.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.core.theme.MonoLarge
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.theme.TextSecondary
import com.Luzrifi2.Pevnod.core.ui.HudPanel
import com.Luzrifi2.Pevnod.core.ui.PrimaryButton
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SecondaryButton
import com.Luzrifi2.Pevnod.domain.model.RunResult
import com.Luzrifi2.Pevnod.presentation.dialog.PauseDialog
import com.Luzrifi2.Pevnod.presentation.game.components.RouteBoardStack

@Composable
fun GameScreen(
    levelIndex: Int,
    daily: Boolean,
    token: Int,
    onGameOver: (RunResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        gameViewModel.prepare(levelIndex, daily, token)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
                is GameEvent.LeaveToMenu -> onMenu()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onTileTap = { index -> gameViewModel.onTileTap(index) },
        onTrace = { gameViewModel.onTrace() },
        onDrop = { gameViewModel.onDrop() },
        onPause = { gameViewModel.openPause() },
        onMenu = onMenu
    )

    if (state.paused) {
        PauseDialog(
            onResume = { gameViewModel.resume() },
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTileTap: (Int) -> Unit,
    onTrace: () -> Unit,
    onDrop: () -> Unit,
    onPause: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.94f),
            SurfaceAlt.copy(alpha = 0.72f),
            BgDeep.copy(alpha = 0.96f)
        )
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                leading = painterResource(R.drawable.icon_home),
                height = 48.dp
            )
            Text(
                text = stringResource(R.string.level_label, state.levelIndex),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        SurfaceAlt.copy(alpha = 0.7f),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.5.dp,
                        AccentSecondary.copy(alpha = 0.35f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onPause),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HudPanel(modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.moves_label, state.movesLeft),
                    style = MonoLarge,
                    color = TextPrimary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.flux_label, state.flux),
                        style = MonoLarge,
                        color = AccentSecondary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                Text(
                    text = stringResource(R.string.target_label, state.targetPocket + 1),
                    style = MonoLarge,
                    color = AccentPrimary
                )
            }
        }

        if (state.fallback) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.fallback_banner),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceAlt.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                    .height(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        RouteBoardStack(state = state, onTileTap = onTileTap)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(state.statusRes),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )

        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.trace),
                onClick = onTrace,
                enabled = state.canTrace,
                leading = painterResource(R.drawable.ic_trace),
                height = 56.dp,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = stringResource(R.string.drop),
                onClick = onDrop,
                enabled = state.canDrop,
                icon = painterResource(R.drawable.ic_drop),
                height = 56.dp,
                modifier = Modifier.weight(1.4f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(
                R.string.ticker,
                state.seed,
                state.attempt,
                state.traceCost
            ),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().height(32.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))
    }
}
