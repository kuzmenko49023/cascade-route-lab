package com.Luzrifi2.Pevnod.presentation.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.AccentTertiary
import com.Luzrifi2.Pevnod.core.theme.BgDeep
import com.Luzrifi2.Pevnod.core.theme.MonoMedium
import com.Luzrifi2.Pevnod.core.theme.SurfaceAlt
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.theme.TextSecondary
import com.Luzrifi2.Pevnod.core.theme.TrackIdle
import com.Luzrifi2.Pevnod.core.ui.FluxBadge
import com.Luzrifi2.Pevnod.core.ui.HudPanel
import com.Luzrifi2.Pevnod.core.ui.PrimaryButton
import com.Luzrifi2.Pevnod.core.ui.SecondaryButton
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.StarRow
import com.Luzrifi2.Pevnod.core.ui.StatEntry
import com.Luzrifi2.Pevnod.core.ui.StatRow

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onProgress: () -> Unit,
    onCollection: () -> Unit,
    onDaily: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onProgress = onProgress,
        onCollection = onCollection,
        onDaily = onDaily,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onProgress: () -> Unit,
    onCollection: () -> Unit,
    onDaily: () -> Unit,
    onSettings: () -> Unit
) {
    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.88f),
            SurfaceAlt.copy(alpha = 0.62f),
            BgDeep.copy(alpha = 0.94f)
        )
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            FluxBadge(amount = state.flux)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HudPanel(modifier = Modifier.fillMaxWidth().height(184.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (state.lastRoute > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.menu_last_route, state.lastRoute),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                        StarRow(earned = state.lastStars, size = MaterialTheme.typography.bodyLarge.fontSize)
                    }
                } else {
                    Text(
                        text = stringResource(R.string.menu_no_route),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NavTile(
                labelRes = R.string.tile_progress,
                valueText = stringResource(
                    R.string.tile_cleared_of,
                    state.clearedCount,
                    state.totalRoutes
                ),
                accent = AccentSecondary,
                artRes = R.drawable.sprite_2,
                onClick = onProgress,
                modifier = Modifier.weight(1f).height(100.dp)
            )
            NavTile(
                labelRes = R.string.tile_collection,
                valueText = stringResource(
                    R.string.tile_cores_of,
                    state.ownedCores,
                    state.totalCores
                ),
                accent = AccentTertiary,
                artRes = R.drawable.sprite_5,
                onClick = onCollection,
                modifier = Modifier.weight(1f).height(100.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HudPanel(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .clickable(onClick = onDaily),
            accent = AccentPrimary
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.tile_daily),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.label_streak, state.streak),
                        style = MonoMedium,
                        color = AccentPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                StreakStrip(history = state.streakHistory)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        StatRow(
            entries = listOf(
                StatEntry(
                    labelRes = R.string.stat_routes_cleared,
                    value = state.clearedCount,
                    accent = AccentSecondary,
                    padded = true
                ),
                StatEntry(
                    labelRes = R.string.stat_best_efficiency,
                    value = state.bestEfficiency,
                    accent = AccentTertiary,
                    percent = true
                )
            ),
            height = 78.dp
        )

        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.play_hint, state.currentLevel, state.totalRoutes),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryButton(
            text = stringResource(R.string.play),
            onClick = { onPlay(state.currentLevel) },
            icon = painterResource(R.drawable.ic_play),
            height = 92.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        SecondaryButton(
            text = stringResource(R.string.settings),
            onClick = onSettings,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun NavTile(
    labelRes: Int,
    valueText: String,
    accent: Color,
    artRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudPanel(
        modifier = modifier.clickable(onClick = onClick),
        accent = accent
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(artRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valueText,
                style = MonoMedium,
                color = accent
            )
        }
    }
}

@Composable
private fun StreakStrip(history: List<Int>, modifier: Modifier = Modifier) {
    val cells = if (history.isEmpty()) List(7) { 0 } else history
    val caption = stringResource(R.string.daily_streak_caption)
    Row(
        modifier = modifier.semantics {
            contentDescription = caption
        },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (value in cells) {
            val color = when (value) {
                1 -> AccentSecondary
                2 -> AccentPrimary.copy(alpha = 0.45f)
                else -> TrackIdle
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape)
            )
        }
    }
}
