package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

enum class MascotMood {
    HAPPY,
    EXCITED,
    THINKING,
    ENCOURAGING
}

@Composable
fun MascotCharacter(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    mood: MascotMood = MascotMood.HAPPY,
    onTap: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_motion")

    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    val tiltAngle by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    val jumpOffset = remember { Animatable(0f) }
    val eyeOpen = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            delay(2900)
            eyeOpen.animateTo(0.08f, tween(90))
            eyeOpen.animateTo(1f, tween(130))
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("mascot_character")
            .semantics { contentDescription = "Maskot animasi Kubi si Parabola" }
            .then(
                if (onTap != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        scope.launch {
                            jumpOffset.animateTo(-18f, spring(stiffness = Spring.StiffnessMedium))
                            jumpOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                        onTap()
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f + floatOffset + jumpOffset.value

        // Ground shadow shrinks when mascot floats higher
        val shadowScale = (1f - ((-floatOffset - jumpOffset.value) / 50f)).coerceIn(0.65f, 1.1f)
        drawOval(
            color = Color(0x2A17285C),
            topLeft = Offset(cx - w * 0.28f * shadowScale, h * 0.86f),
            size = Size(w * 0.56f * shadowScale, h * 0.08f * shadowScale)
        )

        // Orbiting glowing math sparkles
        val sparkle1 = Offset(
            cx + cos(orbitPhase) * w * 0.41f,
            cy + sin(orbitPhase) * h * 0.25f - h * 0.1f
        )
        val sparkle2 = Offset(
            cx + cos(orbitPhase + 3.14f) * w * 0.42f,
            cy + sin(orbitPhase + 3.14f) * h * 0.24f - h * 0.05f
        )
        drawCircle(color = Color(0xFFFFD166), radius = w * 0.038f * starPulse, center = sparkle1)
        drawCircle(color = Color(0xFF06D6A0), radius = w * 0.032f * starPulse, center = sparkle2)

        rotate(degrees = tiltAngle, pivot = Offset(cx, cy)) {
            // Soft outer badge glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFB302), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(cx, cy)
            )

            // Cute rounded parabola body (inverted U-cup character with friendly face!)
            val bodyW = w * 0.62f
            val bodyH = h * 0.56f
            val bodyTopLeft = Offset(cx - bodyW / 2f, cy - bodyH * 0.46f)

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = when (mood) {
                        MascotMood.EXCITED -> listOf(Color(0xFFFFB302), Color(0xFFFF6B4A))
                        MascotMood.THINKING -> listOf(Color(0xFF6366F1), Color(0xFF0284C7))
                        MascotMood.ENCOURAGING -> listOf(Color(0xFF00B894), Color(0xFF0284C7))
                        MascotMood.HAPPY -> listOf(Color(0xFF3B5BFF), Color(0xFF00B894))
                    },
                    start = bodyTopLeft,
                    end = Offset(bodyTopLeft.x + bodyW, bodyTopLeft.y + bodyH)
                ),
                topLeft = bodyTopLeft,
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )

            // Subtle white glossy highlight
            drawRoundRect(
                color = Color(0x33FFFFFF),
                topLeft = Offset(bodyTopLeft.x + bodyW * 0.1f, bodyTopLeft.y + bodyH * 0.08f),
                size = Size(bodyW * 0.8f, bodyH * 0.35f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
            )

            // Glowing Golden Parabola Smile Emblem on forehead/crown
            val crownPath = Path().apply {
                val leftX = cx - bodyW * 0.26f
                val rightX = cx + bodyW * 0.26f
                val topY = bodyTopLeft.y - h * 0.06f
                val baseY = bodyTopLeft.y + bodyH * 0.14f
                moveTo(leftX, topY)
                quadraticTo(cx, baseY, rightX, topY)
            }
            drawPath(
                path = crownPath,
                color = Color(0xFFFFD166),
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Glowing vertex star dot on crown
            drawCircle(
                color = Color(0xFF06D6A0),
                radius = w * 0.052f * starPulse,
                center = Offset(cx, bodyTopLeft.y + bodyH * 0.045f)
            )

            // Cute little waving arms
            val armY = cy + bodyH * 0.04f
            drawLine(
                color = Color(0xFFFFD166),
                start = Offset(bodyTopLeft.x + 2f, armY),
                end = Offset(bodyTopLeft.x - w * 0.11f, armY - h * 0.08f + floatOffset * 0.5f),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFD166),
                start = Offset(bodyTopLeft.x + bodyW - 2f, armY),
                end = Offset(bodyTopLeft.x + bodyW + w * 0.11f, armY - h * 0.1f - floatOffset * 0.5f),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )

            // Eyes
            val eyeY = cy - bodyH * 0.02f
            val eyeOffsetX = bodyW * 0.2f
            val eyeRadiusW = w * 0.065f
            val eyeRadiusH = w * 0.075f * eyeOpen.value

            // Left & Right eye whites
            drawOval(
                color = Color.White,
                topLeft = Offset(cx - eyeOffsetX - eyeRadiusW, eyeY - eyeRadiusH),
                size = Size(eyeRadiusW * 2f, eyeRadiusH * 2f)
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(cx + eyeOffsetX - eyeRadiusW, eyeY - eyeRadiusH),
                size = Size(eyeRadiusW * 2f, eyeRadiusH * 2f)
            )

            if (eyeOpen.value > 0.3f) {
                val pupilR = w * 0.034f
                drawCircle(Color(0xFF131936), pupilR, Offset(cx - eyeOffsetX + 2f, eyeY))
                drawCircle(Color(0xFF131936), pupilR, Offset(cx + eyeOffsetX + 2f, eyeY))
                drawCircle(Color.White, pupilR * 0.38f, Offset(cx - eyeOffsetX + 4f, eyeY - 2f))
                drawCircle(Color.White, pupilR * 0.38f, Offset(cx + eyeOffsetX + 4f, eyeY - 2f))
            }

            // Rosy cheeks
            drawCircle(
                color = Color(0x66FF758F),
                radius = w * 0.048f,
                center = Offset(cx - bodyW * 0.3f, eyeY + h * 0.075f)
            )
            drawCircle(
                color = Color(0x66FF758F),
                radius = w * 0.048f,
                center = Offset(cx + bodyW * 0.3f, eyeY + h * 0.075f)
            )

            // Expressive parabola mouth!
            val mouthPath = Path().apply {
                val mouthY = cy + bodyH * 0.14f
                when (mood) {
                    MascotMood.THINKING -> {
                        moveTo(cx - bodyW * 0.11f, mouthY + 4f)
                        quadraticTo(cx, mouthY - 4f, cx + bodyW * 0.11f, mouthY + 4f)
                    }
                    MascotMood.EXCITED -> {
                        moveTo(cx - bodyW * 0.16f, mouthY - 2f)
                        quadraticTo(cx, mouthY + h * 0.12f, cx + bodyW * 0.16f, mouthY - 2f)
                        close()
                    }
                    else -> {
                        moveTo(cx - bodyW * 0.14f, mouthY)
                        quadraticTo(cx, mouthY + h * 0.08f, cx + bodyW * 0.14f, mouthY)
                    }
                }
            }
            if (mood == MascotMood.EXCITED) {
                drawPath(path = mouthPath, color = Color.White)
            } else {
                drawPath(
                    path = mouthPath,
                    color = Color.White,
                    style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
