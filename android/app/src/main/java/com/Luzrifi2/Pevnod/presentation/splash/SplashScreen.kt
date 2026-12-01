package com.Luzrifi2.Pevnod.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.Luzrifi2.Pevnod.core.theme.BgRaised
import com.Luzrifi2.Pevnod.core.theme.TextMuted
import com.Luzrifi2.Pevnod.core.theme.TextPrimary
import com.Luzrifi2.Pevnod.core.theme.TrackIdle

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) {
            onFinished()
        }
    }

    val transition = rememberInfiniteTransition(label = "splash_decor")
    val ringAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "splash_ring"
    )
    val drift by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_drift"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2700, easing = LinearEasing)),
        label = "splash_pulse"
    )

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(BgDeep, BgRaised, Color(0xFF050509))
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 36.dp.toPx()
            val gridColor = AccentSecondary.copy(alpha = 0.10f)
            val limit = size.height * 0.62f
            var y = 0f
            while (y < limit) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                y += gridStep
            }
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, limit), 1f)
                x += gridStep
            }
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(AccentPrimary.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.25f),
                    radius = size.minDimension * 0.7f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(AccentSecondary.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.72f),
                    radius = size.minDimension * 0.7f
                )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(200.dp)
                        .rotate(ringAngle)
                ) {
                    val stroke = Stroke(width = 1.8.dp.toPx())
                    val inset = 6.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    for (index in 0 until 4) {
                        drawArc(
                            color = AccentSecondary.copy(alpha = 0.55f),
                            startAngle = index * 90f + 8f,
                            sweepAngle = 74f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                    }
                }
                Canvas(modifier = Modifier.size(200.dp)) {
                    val arm = 18.dp.toPx()
                    val thickness = 1.8.dp.toPx()
                    val bracket = AccentPrimary.copy(alpha = 0.75f)
                    drawLine(bracket, Offset(0f, 0f), Offset(arm, 0f), thickness)
                    drawLine(bracket, Offset(0f, 0f), Offset(0f, arm), thickness)
                    drawLine(
                        bracket,
                        Offset(size.width, size.height),
                        Offset(size.width - arm, size.height),
                        thickness
                    )
                    drawLine(
                        bracket,
                        Offset(size.width, size.height),
                        Offset(size.width, size.height - arm),
                        thickness
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(134.dp)
                        .offset(y = drift.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(46.dp))
            LinearProgressIndicator(
                modifier = Modifier.width(180.dp).height(3.dp),
                color = AccentSecondary,
                trackColor = TrackIdle
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_status),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (index in 0 until 3) {
                    val phase = (pulse + index.toFloat()) % 3f
                    val glow = if (phase < 1f) 1f - phase else 0.25f
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .alpha(0.25f + 0.75f * glow)
                            .background(AccentSecondary, CircleShape)
                    )
                }
            }
        }
    }
}
