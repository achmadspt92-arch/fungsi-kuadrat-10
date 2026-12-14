package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppDestination
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotMood
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.launch

@Composable
fun IntroScreen(
    isCompleted: Boolean,
    onMarkComplete: () -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    LaunchedEffect(Unit) {
        onMarkComplete()
    }

    val accent = AppDestination.INTRO.accentColor
    val ballProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var showAnswer by remember { mutableStateOf(false) }

    val learningGoals = listOf(
        "Memahami bentuk umum fungsi kuadrat f(x) = ax² + bx + c dengan a ≠ 0 dan maknanya.",
        "Menganalisis pengaruh nilai koefisien a, b, c serta diskriminan D terhadap bentuk dan posisi grafik parabola.",
        "Menentukan titik potong sumbu, sumbu simetri, titik puncak, serta menggambar grafik fungsi kuadrat secara dinamis.",
        "Menyelesaikan masalah kontekstual dan soal HOTS yang berkaitan dengan nilai maksimum/minimum fungsi kuadrat."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.INTRO,
            isCompleted = isCompleted,
            onBack = onBackHome
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tujuan Pembelajaran Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = accent
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tujuan Pembelajaran",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    learningGoals.forEachIndexed { index, goal ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = goal,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Apersepsi Card with Artwork & Interactive Basketball Trajectory Animation!
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CoralTertiary.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralTertiary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = CoralTertiary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Apersepsi: Rahasia Lemparan Basket",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Mengapa bola melengkung seperti parabola?",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_apersepsi_basket),
                        contentDescription = "Ilustrasi siswa melempar bola basket membentuk kurva parabola",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Text(
                        text = "Ketika kamu menembak bola basket ke ring, bola tidak bergerak lurus, melainkan melengkung naik mencapai titik puncak lalu turun menuju ring. Lintasan ini dimodelkan oleh fungsi kuadrat:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "h(t) = -t² + 4t + 1  (meter, t dalam detik)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = TealSecondary,
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Interactive Animated Basketball Canvas
                    BasketballTrajectoryDemo(progress = ballProgress.value)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    ballProgress.snapTo(0f)
                                    ballProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(1800, easing = FastOutSlowInEasing)
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("shoot_basketball_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralTertiary)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsBasketball,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lempar Bola!", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showAnswer = !showAnswer },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("apersepsi_clue_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(if (showAnswer) "Tutup Jawaban" else "Cek Tinggi Puncak")
                        }
                    }

                    AnimatedVisibility(visible = showAnswer) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = TealSecondary.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MascotCharacter(size = 64.dp, mood = MascotMood.EXCITED)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Tepat di t = 2 detik, bola mencapai puncak tertingginya: h(2) = -(2)² + 4(2) + 1 = 5 meter! Itulah keajaiban titik puncak fungsi kuadrat.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = "Lanjut: Uraian Materi",
                onHome = onBackHome,
                onNext = onNextModule
            )
        }
    }
}

@Composable
private fun BasketballTrajectoryDemo(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0E1B42))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val groundY = h - 18f
            val startX = 28f
            val endX = w - 42f

            // Ground line
            drawLine(Color(0xFF334175), Offset(10f, groundY), Offset(w - 10f, groundY), strokeWidth = 3f)

            // Hoop on the right
            val hoopX = endX - 18f
            val hoopY = groundY - h * 0.45f
            drawLine(Color(0xFF94A3B8), Offset(endX, groundY), Offset(endX, hoopY - 26f), strokeWidth = 5f)
            drawLine(Color(0xFFFF6B4A), Offset(hoopX - 14f, hoopY), Offset(endX, hoopY), strokeWidth = 5f, cap = StrokeCap.Round)

            // Parabolic arc path from t = 0..4 (x mapped 0..1)
            val arcPath = Path()
            val steps = 60
            for (i in 0..steps) {
                val u = i.toFloat() / steps
                val t = u * 4.2f
                val heightVal = (-t * t + 4f * t + 1f).coerceAtLeast(0f)
                val px = startX + u * (hoopX - startX)
                val py = groundY - (heightVal / 5.5f) * (h - 36f)
                if (i == 0) arcPath.moveTo(px, py) else arcPath.lineTo(px, py)
            }
            drawPath(
                path = arcPath,
                color = SunnyAmber.copy(alpha = 0.55f),
                style = Stroke(
                    width = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            )

            // Animated basketball position
            val tCur = progress * 4.2f
            val hCur = (-tCur * tCur + 4f * tCur + 1f).coerceAtLeast(0f)
            val bx = startX + progress * (hoopX - startX)
            val by = groundY - (hCur / 5.5f) * (h - 36f)

            drawCircle(Color(0x44FFB302), 20f, Offset(bx, by))
            drawCircle(Color(0xFFFF6B4A), 12f, Offset(bx, by))
            drawCircle(Color(0xFFFFB302), 12f, Offset(bx, by), style = Stroke(width = 2.5f))
        }
    }
}
