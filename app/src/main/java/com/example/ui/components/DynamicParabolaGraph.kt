package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.QuadraticMathUtils
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun DynamicParabolaGraph(
    a: Float,
    b: Float,
    c: Float,
    modifier: Modifier = Modifier,
    height: Dp = 260.dp,
    xRange: ClosedFloatingPointRange<Float> = -8f..8f,
    yRange: ClosedFloatingPointRange<Float> = -8f..8f,
    showKeyPoints: Boolean = true,
    animateProjectile: Boolean = false,
    curveColor: Color = Color(0xFF2B44FF),
    secondaryCurveColor: Color = Color(0xFFFF6B4A)
) {
    val animA by animateFloatAsState(targetValue = a, animationSpec = spring(), label = "anim_a")
    val animB by animateFloatAsState(targetValue = b, animationSpec = spring(), label = "anim_b")
    val animC by animateFloatAsState(targetValue = c, animationSpec = spring(), label = "anim_c")

    val infiniteTransition = rememberInfiniteTransition(label = "projectile_anim")
    val projectileProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "projectile_t"
    )

    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val bgTop = MaterialTheme.colorScheme.surface
    val bgBottom = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .testTag("dynamic_parabola_graph")
            .semantics {
                contentDescription = "Grafik fungsi kuadrat dinamis ${QuadraticMathUtils.formatEquation(a, b, c)}"
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 28f
            val plotW = w - pad * 2f
            val plotH = h - pad * 2f

            val xMin = xRange.start
            val xMax = xRange.endInclusive
            val yMin = yRange.start
            val yMax = yRange.endInclusive

            fun toPxX(x: Float): Float = pad + ((x - xMin) / (xMax - xMin)) * plotW
            fun toPxY(y: Float): Float = pad + ((yMax - y) / (yMax - yMin)) * plotH

            // Grid step calculation
            val xSpan = xMax - xMin
            val ySpan = yMax - yMin
            val xStep = when {
                xSpan <= 18f -> 1f
                xSpan <= 40f -> 5f
                else -> 10f
            }
            val yStep = when {
                ySpan <= 18f -> 1f
                ySpan <= 40f -> 5f
                ySpan <= 200f -> 20f
                else -> 200f
            }

            // Draw vertical grid lines
            val startGX = ceil((xMin / xStep).toDouble()).toInt() * xStep
            var gx = startGX
            while (gx <= xMax + 0.001f) {
                val px = toPxX(gx)
                drawLine(
                    color = gridColor,
                    start = Offset(px, pad),
                    end = Offset(px, h - pad),
                    strokeWidth = 1.2f
                )
                gx += xStep
            }

            // Draw horizontal grid lines
            val startGY = ceil((yMin / yStep).toDouble()).toInt() * yStep
            var gy = startGY
            while (gy <= yMax + 0.001f) {
                val py = toPxY(gy)
                drawLine(
                    color = gridColor,
                    start = Offset(pad, py),
                    end = Offset(w - pad, py),
                    strokeWidth = 1.2f
                )
                gy += yStep
            }

            // Draw X and Y axes if inside range
            if (0f in yMin..yMax) {
                val y0 = toPxY(0f)
                drawLine(axisColor, Offset(pad, y0), Offset(w - pad, y0), strokeWidth = 3f)
            }
            if (0f in xMin..xMax) {
                val x0 = toPxX(0f)
                drawLine(axisColor, Offset(x0, pad), Offset(x0, h - pad), strokeWidth = 3f)
            }

            // Draw axis labels via nativeCanvas
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(
                    (labelTextColor.alpha * 255).toInt(),
                    (labelTextColor.red * 255).toInt(),
                    (labelTextColor.green * 255).toInt(),
                    (labelTextColor.blue * 255).toInt()
                )
                textSize = 24f
                isAntiAlias = true
            }
            if (0f in yMin..yMax) {
                val y0 = toPxY(0f)
                drawContext.canvas.nativeCanvas.drawText("X", w - pad - 14f, y0 - 10f, textPaint)
                var lx = startGX
                val labelSkip = if (xStep == 1f) 2f else xStep
                while (lx <= xMax + 0.001f) {
                    if (kotlin.math.abs(lx) > 0.01f && kotlin.math.abs(lx % labelSkip) < 0.01f) {
                        drawContext.canvas.nativeCanvas.drawText(
                            QuadraticMathUtils.formatNum(lx),
                            toPxX(lx) - 8f,
                            (y0 + 24f).coerceAtMost(h - 6f),
                            textPaint
                        )
                    }
                    lx += xStep
                }
            }
            if (0f in xMin..xMax) {
                val x0 = toPxX(0f)
                drawContext.canvas.nativeCanvas.drawText("Y", x0 + 10f, pad + 20f, textPaint)
            }

            // Axis of symmetry (dashed)
            val xp = QuadraticMathUtils.vertexX(animA, animB)
            val yp = QuadraticMathUtils.vertexY(animA, animB, animC)
            if (showKeyPoints && xp in xMin..xMax) {
                val symX = toPxX(xp)
                drawLine(
                    color = Color(0xFF7C3AED).copy(alpha = 0.6f),
                    start = Offset(symX, pad),
                    end = Offset(symX, h - pad),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }

            // Plot smooth parabola curve clipped within plot area
            val path = Path()
            val samples = 140
            var started = false
            for (i in 0..samples) {
                val t = i.toFloat() / samples
                val x = xMin + t * (xMax - xMin)
                val y = animA * x * x + animB * x + animC
                val px = toPxX(x)
                val py = toPxY(y)
                if (y in (yMin - ySpan * 0.4f)..(yMax + ySpan * 0.4f)) {
                    val clampedPy = py.coerceIn(pad - 12f, h - pad + 12f)
                    if (!started) {
                        path.moveTo(px, clampedPy)
                        started = true
                    } else {
                        path.lineTo(px, clampedPy)
                    }
                } else {
                    started = false
                }
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(curveColor, secondaryCurveColor)),
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Key points: Y-intercept, X-intercepts, and Vertex
            if (showKeyPoints) {
                // Y-intercept (0, c)
                if (0f in xMin..xMax && animC in yMin..yMax) {
                    val cyPt = Offset(toPxX(0f), toPxY(animC))
                    drawCircle(Color.White, 10f, cyPt)
                    drawCircle(Color(0xFF00A884), 7f, cyPt)
                }

                // X-intercepts
                QuadraticMathUtils.xIntercepts(a, b, c).forEach { rx ->
                    if (rx in xMin..xMax && 0f in yMin..yMax) {
                        val rxPt = Offset(toPxX(rx), toPxY(0f))
                        drawCircle(Color.White, 10f, rxPt)
                        drawCircle(Color(0xFFFFB302), 7f, rxPt)
                    }
                }

                // Vertex (xp, yp)
                if (xp in xMin..xMax && yp in yMin..yMax) {
                    val vPt = Offset(toPxX(xp), toPxY(yp))
                    drawCircle(Color(0x44F43F5E), 20f, vPt)
                    drawCircle(Color.White, 11f, vPt)
                    drawCircle(Color(0xFFF43F5E), 8f, vPt)
                }
            }

            // Animated moving projectile along the parabola!
            if (animateProjectile) {
                val pxVal = xMin + projectileProgress * (xMax - xMin)
                val pyVal = animA * pxVal * pxVal + animB * pxVal + animC
                if (pyVal in yMin..yMax) {
                    val ballCenter = Offset(toPxX(pxVal), toPxY(pyVal))
                    drawCircle(Color(0x55FFB302), 26f, ballCenter)
                    drawCircle(Color(0xFFFF6B4A), 13f, ballCenter)
                    drawCircle(Color(0xFFFFD166), 6f, Offset(ballCenter.x - 3f, ballCenter.y - 3f))
                }
            }
        }
    }
}
