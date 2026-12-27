package com.tidyhome.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

/**
 * Optional signature animation: the Croissant Rover patrolling the bottom of the screen,
 * amber eye sweeping side-to-side.
 *
 * Battery-friendly: off by default, and completely skips animation when [isActive] is false
 * (e.g., when another app is foregrounded or the screen is off).
 */
@Composable
fun CroissantRoverOverlay(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!isActive) return

    val transition = rememberInfiniteTransition(label = "croissantRover")
    val progress by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "roverX",
    )
    val eyeSweep by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "eyeSweep",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
    ) {
        val roverW = 42.dp.toPx()
        val roverH = 14.dp.toPx()
        val rx = (size.width - roverW) * progress
        val ry = size.height - roverH - 4.dp.toPx()

        // Ground track whisper
        drawLine(
            color = Color(0xFFF5A623).copy(alpha = 0.16f),
            start = Offset(12f, size.height - 2f),
            end = Offset(size.width - 12f, size.height - 2f),
            strokeWidth = 2f,
        )

        // Sweeping amber scanner beam
        val eyeCenter = Offset(rx + roverW * 0.5f + eyeSweep * 10f, ry + roverH * 0.42f)
        val beamPath = Path().apply {
            moveTo(eyeCenter.x, eyeCenter.y)
            lineTo(eyeCenter.x + eyeSweep * 34f - 10f, ry - 12f)
            lineTo(eyeCenter.x + eyeSweep * 34f + 10f, ry - 12f)
            close()
        }
        drawPath(path = beamPath, color = Color(0xFFF5A623).copy(alpha = 0.16f))

        // Rover wheels
        val wheelR = 4.dp.toPx()
        listOf(0.22f, 0.50f, 0.78f).forEach { frac ->
            drawCircle(
                color = Color(0xFF1C2450),
                radius = wheelR,
                center = Offset(rx + roverW * frac, ry + roverH + 1f),
            )
        }

        // Rover croissant-curved chassis
        drawRoundRect(
            color = Color(0xFF141B3D),
            topLeft = Offset(rx, ry),
            size = Size(roverW, roverH),
            cornerRadius = CornerRadius(12f, 12f),
        )
        // Golden amber rim highlight
        drawRoundRect(
            color = Color(0xFFF5A623).copy(alpha = 0.85f),
            topLeft = Offset(rx + 6f, ry + 3f),
            size = Size(roverW - 12f, 2.5f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        // Sweeping amber eye
        drawCircle(
            color = Color(0xFFFFC65C),
            radius = 3.2.dp.toPx(),
            center = eyeCenter,
        )
    }
}
