package com.Luzrifi2.Pevnod.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.MonoLarge
import com.Luzrifi2.Pevnod.core.theme.TextMuted

data class StatEntry(
    val labelRes: Int,
    val value: Int,
    val accent: Color = AccentSecondary,
    val percent: Boolean = false,
    val padded: Boolean = false
)

@Composable
fun StatCard(entry: StatEntry, modifier: Modifier = Modifier, height: Dp = 80.dp) {
    val valueText = when {
        entry.percent -> stringResource(R.string.value_percent, entry.value)
        entry.padded -> stringResource(R.string.value_padded, entry.value)
        else -> stringResource(R.string.value_plain, entry.value)
    }
    HudPanel(
        modifier = modifier.height(height),
        accent = entry.accent
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(entry.accent, CircleShape)
            )
            Text(
                text = valueText,
                style = MonoLarge,
                color = entry.accent,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(entry.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatRow(entries: List<StatEntry>, modifier: Modifier = Modifier, height: Dp = 80.dp) {
    val visible = entries.filter { entry -> entry.value > 0 }
    if (visible.size < 2) {
        return
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (entry in visible) {
            StatCard(entry = entry, modifier = Modifier.weight(1f), height = height)
        }
    }
}
