package com.Luzrifi2.Pevnod.presentation.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.sp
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
import com.Luzrifi2.Pevnod.core.theme.SurfaceHud
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TrackIdle
import com.Luzrifi2.Pevnod.core.ui.ScreenHeader
import com.Luzrifi2.Pevnod.core.ui.ScreenScaffold
import com.Luzrifi2.Pevnod.core.ui.SectionLabel
import com.Luzrifi2.Pevnod.core.ui.StarRow
import com.Luzrifi2.Pevnod.core.ui.StatEntry
import com.Luzrifi2.Pevnod.core.ui.StatRow

@Composable
fun ProgressPanel(onMenu: () -> Unit) {
    val progressViewModel: ProgressViewModel = viewModel(factory = ServiceLocator.factory)
    val state by progressViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        progressViewModel.refresh()
    }

    ScreenScaffold(
        overlay = listOf(
            BgDeep.copy(alpha = 0.93f),
            SurfaceAlt.copy(alpha = 0.7f),
            BgDeep.copy(alpha = 0.95f)
        )
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ScreenHeader(titleRes = R.string.progress_title, onMenu = onMenu)
        Spacer(modifier = Modifier.height(12.dp))
        StatRow(
            entries = listOf(
                StatEntry(R.string.stat_routes_cleared, state.clearedCount, AccentSecondary, padded = true),
                StatEntry(R.string.stat_total_stars, state.totalStars, AccentTertiary)
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        StatRow(
            entries = listOf(
                StatEntry(R.string.stat_total_flux, state.flux, AccentSecondary),
                StatEntry(R.string.stat_daily_streak, state.streak, AccentPrimary)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        SectionLabel(textRes = R.string.progress_log)
        Spacer(modifier = Modifier.height(10.dp))
        if (state.clearedCount == 0) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.progress_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val rows = (1..state.totalRoutes).chunked(4)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rows) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (level in row) {
                            RouteChip(
                                level = level,
                                stars = state.starsByLevel[level] ?: 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun RouteChip(level: Int, stars: Int, modifier: Modifier = Modifier) {
    val cleared = stars > 0
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .height(66.dp)
            .background(SurfaceHud.copy(alpha = 0.72f), shape)
            .border(
                1.5.dp,
                if (cleared) AccentSecondary.copy(alpha = 0.6f) else TrackIdle,
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.value_padded, level),
                style = MonoMedium,
                color = if (cleared) AccentSecondary else TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            StarRow(earned = stars, size = 10.sp)
        }
    }
}
