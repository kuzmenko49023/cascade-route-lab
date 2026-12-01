package com.Luzrifi2.Pevnod.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Luzrifi2.Pevnod.core.theme.AccentTertiary
import com.Luzrifi2.Pevnod.core.theme.TrackIdle

private const val STAR = "★"

@Composable
fun StarRow(
    earned: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
    size: TextUnit = 18.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (index in 0 until total) {
            Text(
                text = STAR,
                fontSize = size,
                fontWeight = FontWeight.Bold,
                color = if (index < earned) AccentTertiary else TrackIdle
            )
        }
    }
}
