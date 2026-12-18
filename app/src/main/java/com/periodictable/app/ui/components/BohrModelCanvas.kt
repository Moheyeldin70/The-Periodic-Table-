package com.periodictable.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BohrModelCanvas(
    symbol: String,
    shells: List<Int>,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    orbitColor: Color = MaterialTheme.colorScheme.outlineVariant,
    nucleusColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onNucleusColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    highlightedShellIndex: Int? = null,
    animateOrbits: Boolean = false,
) {
    val phaseRad = if (animateOrbits) {
        val transition = rememberInfiniteTransition(label = "bohrOrbitTransition")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "bohrPhase",
        )
        angle.toDouble()
    } else {
        0.0
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxRadius = (this.size.minDimension / 2f) - 8.dp.toPx()
            val minRadius = this.size.minDimension * 0.16f
            val shellCount = shells.size.coerceAtLeast(1)
            val step = if (shellCount == 1) 0f else (maxRadius - minRadius) / (shellCount - 1)

            // Nucleus
            drawCircle(
                color = nucleusColor,
                radius = minRadius * 0.72f,
                center = center,
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.55f),
                radius = minRadius * 0.72f,
                center = center,
                style = Stroke(width = 1.4.dp.toPx()),
            )

            // Shells & Electrons
            shells.forEachIndexed { idx, electronCount ->
                val r = if (shellCount == 1) (minRadius + maxRadius) * 0.55f else minRadius + step * idx
                val isShellSelected = highlightedShellIndex == null || highlightedShellIndex == idx
                val ringAlpha = if (highlightedShellIndex == null) 1f else if (isShellSelected) 1f else 0.25f

                drawCircle(
                    color = if (highlightedShellIndex == idx) {
                        accentColor.copy(alpha = 0.78f)
                    } else {
                        orbitColor.copy(alpha = ringAlpha)
                    },
                    radius = r,
                    center = center,
                    style = Stroke(
                        width = if (highlightedShellIndex == idx) 2.dp.toPx() else 1.dp.toPx()
                    ),
                )

                val angleStep = (2.0 * PI) / electronCount.coerceAtLeast(1)
                val direction = if (idx % 2 == 0) 1.0 else -0.75
                val angleOffset = idx * 0.45 + phaseRad * direction
                for (e in 0 until electronCount) {
                    val theta = angleOffset + e * angleStep - (PI / 2.0)
                    val ex = center.x + (r * cos(theta)).toFloat()
                    val ey = center.y + (r * sin(theta)).toFloat()
                    drawCircle(
                        color = accentColor.copy(alpha = ringAlpha),
                        radius = if (highlightedShellIndex == idx) 3.3.dp.toPx() else 2.6.dp.toPx(),
                        center = Offset(ex, ey),
                    )
                }
            }
        }

        Text(
            text = symbol,
            fontSize = if (size >= 130.dp) 15.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            color = onNucleusColor,
        )
    }
}
