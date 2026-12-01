package com.Luzrifi2.Pevnod.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.SurfaceHud

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    accent: Color = AccentSecondary,
    fill: Color = SurfaceHud.copy(alpha = 0.72f),
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.5.dp, accent.copy(alpha = 0.28f), shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val arm = 16.dp.toPx()
            val thickness = 1.8.dp.toPx()
            val w = size.width
            val h = size.height
            drawLine(accent, Offset(0f, 0f), Offset(arm, 0f), thickness)
            drawLine(accent, Offset(0f, 0f), Offset(0f, arm), thickness)
            drawLine(accent, Offset(w, 0f), Offset(w - arm, 0f), thickness)
            drawLine(accent, Offset(w, 0f), Offset(w, arm), thickness)
            drawLine(accent, Offset(0f, h), Offset(arm, h), thickness)
            drawLine(accent, Offset(0f, h), Offset(0f, h - arm), thickness)
            drawLine(accent, Offset(w, h), Offset(w - arm, h), thickness)
            drawLine(accent, Offset(w, h), Offset(w, h - arm), thickness)
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}
