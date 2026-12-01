package com.Luzrifi2.Pevnod.presentation.game.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Luzrifi2.Pevnod.R
import com.Luzrifi2.Pevnod.core.config.GameConfig
import com.Luzrifi2.Pevnod.core.theme.AccentSecondary
import com.Luzrifi2.Pevnod.core.theme.LockTint
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.domain.model.Segment
import com.Luzrifi2.Pevnod.domain.model.TileKind

fun angleFor(segment: Segment): Float = when (segment.kind) {
    TileKind.WALL -> 0f
    TileKind.SLIDE -> if (segment.state == 0) 0f else 90f
    TileKind.FUNNEL, TileKind.NODE -> when (segment.state) {
        0 -> 0f
        1 -> 90f
        2 -> 270f
        else -> 180f
    }
}

fun artFor(segment: Segment): Int = when (segment.kind) {
    TileKind.SLIDE -> R.drawable.sprite_2
    TileKind.NODE -> R.drawable.sprite_4
    else -> R.drawable.sprite_3
}

fun stateLabelFor(segment: Segment): Int = when {
    segment.kind == TileKind.WALL -> R.string.sd_wall
    segment.locked -> R.string.sd_bolted
    segment.kind == TileKind.SLIDE -> if (segment.state == 0) R.string.sd_blade_right else R.string.sd_blade_left
    segment.state == 0 -> R.string.sd_spout_down
    segment.state == 1 -> R.string.sd_spout_left
    segment.state == 2 -> R.string.sd_spout_right
    else -> R.string.sd_spout_up
}

@Composable
fun RotorTile(
    segment: Segment,
    row: Int,
    column: Int,
    tile: Dp,
    locked: Boolean,
    highContrast: Boolean,
    shaking: Boolean,
    shakeTick: Int,
    onTap: () -> Unit
) {
    val angle by animateFloatAsState(
        targetValue = angleFor(segment),
        animationSpec = tween(GameConfig.ROTATE_ANIM_MS, easing = FastOutSlowInEasing),
        label = "tile_rotation"
    )
    val nudge = remember { Animatable(0f) }
    LaunchedEffect(shakeTick) {
        if (!shaking) {
            return@LaunchedEffect
        }
        nudge.animateTo(4f, tween(60))
        nudge.animateTo(-4f, tween(60))
        nudge.animateTo(0f, tween(60))
    }

    val bolted = segment.locked || segment.kind == TileKind.WALL
    val markerColor = if (highContrast) TextPrimary else AccentSecondary
    val description = stringResource(R.string.cd_rotor, row + 1, column + 1)
    val stateLabel = stringResource(stateLabelFor(segment))

    Box(
        modifier = Modifier
            .size(tile)
            .offset(x = nudge.value.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (bolted) LockTint.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.04f)
            )
            .clickable(enabled = !locked && !bolted, onClick = onTap)
            .semantics {
                contentDescription = description
                stateDescription = stateLabel
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(artFor(segment)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = if (segment.kind == TileKind.WALL) {
                ColorFilter.tint(LockTint)
            } else {
                null
            },
            modifier = Modifier
                .size(tile - 14.dp)
                .alpha(if (bolted) 0.72f else 1f)
                .rotate(angle)
        )
        if (segment.kind != TileKind.WALL) {
            Canvas(modifier = Modifier.size(tile).rotate(angle)) {
                val mid = size.width / 2f
                val thickness = if (highContrast) 2.6f else 1.8f
                val arm = size.width * 0.16f
                val base = size.height * 0.82f
                drawLine(
                    markerColor,
                    Offset(mid - arm, base - arm),
                    Offset(mid, base),
                    thickness * density
                )
                drawLine(
                    markerColor,
                    Offset(mid + arm, base - arm),
                    Offset(mid, base),
                    thickness * density
                )
            }
        }
        if (bolted) {
            Canvas(modifier = Modifier.size(tile)) {
                val inset = size.width * 0.14f
                val radius = 2.2f * density
                val tint = TextMuted
                drawCircle(tint, radius, Offset(inset, inset))
                drawCircle(tint, radius, Offset(size.width - inset, inset))
                drawCircle(tint, radius, Offset(inset, size.height - inset))
                drawCircle(tint, radius, Offset(size.width - inset, size.height - inset))
            }
        }
    }
}
