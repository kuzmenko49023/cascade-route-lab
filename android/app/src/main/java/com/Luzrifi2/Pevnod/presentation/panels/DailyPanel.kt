package com.Luzrifi2.Pevnod.presentation.panels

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.di.ServiceLocator
import com.Luzrifi2.Pevnod.core.theme.AccentPrimary
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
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
import com.Luzrifi2.Pevnod.core.ui.ScreenHeader
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SectionLabel
import com.Luzrifi2.Pevnod.core.ui.StarRow

@Composable
fun DailyPanel(onMenu: () -> Unit, onStartDaily: (Int) -> Unit) {
    val dailyViewModel: DailyViewModel = viewModel(factory = ServiceLocator.factory)
    val state by dailyViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        dailyViewModel.refresh()
    }

    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.93f),
            SurfaceAlt.copy(alpha = 0.7f),
            BgDeep.copy(alpha = 0.95f)
        )
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ScreenHeader(titleRes = R.string.daily_title, onMenu = onMenu) {
            FluxBadge(amount = state.flux)
        }

        Spacer(modifier = Modifier.height(14.dp))
        HudPanel(modifier = Modifier.fillMaxWidth().height(168.dp), accent = AccentPrimary) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.daily_day, state.epochDay % 100000L),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.daily_seed, state.seed),
                    style = MonoMedium,
                    color = AccentSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.daily_one_attempt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.daily_reward),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.level_label, state.levelIndex),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionLabel(textRes = R.string.daily_streak_caption)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val cells = if (state.history.isEmpty()) List(7) { 0 } else state.history
            for (value in cells) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            when (value) {
                                1 -> AccentSecondary
                                2 -> AccentPrimary.copy(alpha = 0.4f)
                                else -> TrackIdle
                            },
                            RoundedCornerShape(6.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.label_streak, state.streak),
            style = MonoMedium,
            color = AccentSecondary
        )

        if (state.corrupted) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.daily_error),
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(SurfaceAlt.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    .clickable { dailyViewModel.rebuild() }
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        if (state.playedToday) {
            Row(
                modifier = Modifier.fillMaxWidth().height(32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.daily_completed),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                StarRow(earned = state.stars)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        PrimaryButton(
            text = stringResource(R.string.daily_start),
            onClick = { onStartDaily(state.levelIndex) },
            enabled = !state.playedToday,
            height = 56.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
