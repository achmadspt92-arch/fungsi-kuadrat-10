package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.QuadraticCurriculumData
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotMood
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    bestScore: Int,
    isCompleted: Boolean,
    onSaveScore: (Int) -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    val questions = QuadraticCurriculumData.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isConfirmed by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var maxStreak by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val accent = AppDestination.QUIZ.accentColor
    val currentQuestion = questions[currentIndex]
    val progressAnim by animateFloatAsState(
        targetValue = (currentIndex + if (isConfirmed) 1 else 0).toFloat() / questions.size.toFloat(),
        animationSpec = tween(400),
        label = "quiz_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.QUIZ,
            isCompleted = isCompleted,
            onBack = onBackHome
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!finished) {
                // Quiz Header Status Strip
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Soal ${currentIndex + 1} / ${questions.size}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (streak > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SunnyAmber.copy(alpha = 0.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = "Streak",
                                                tint = Color(0xFFEA580C),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${streak}x",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFEA580C),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CorrectGreen.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Skor: ${((correctCount * 100f) / questions.size).roundToInt()}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = CorrectGreen,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressAnim },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = accent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // Question Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = currentQuestion.topic,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (currentQuestion.graphA != null && currentQuestion.graphB != null && currentQuestion.graphC != null) {
                            DynamicParabolaGraph(
                                a = currentQuestion.graphA,
                                b = currentQuestion.graphB,
                                c = currentQuestion.graphC,
                                height = 185.dp
                            )
                        }

                        // Answer Options
                        val optionLetters = listOf("A", "B", "C", "D")
                        currentQuestion.options.forEachIndexed { idx, optionText ->
                            val isSelected = selectedOption == idx
                            val isCorrectOption = idx == currentQuestion.correctIndex

                            val bgColor = when {
                                !isConfirmed && isSelected -> accent.copy(alpha = 0.14f)
                                isConfirmed && isCorrectOption -> CorrectGreenBg
                                isConfirmed && isSelected && !isCorrectOption -> WrongRedBg
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            }
                            val borderColor = when {
                                !isConfirmed && isSelected -> accent
                                isConfirmed && isCorrectOption -> CorrectGreen
                                isConfirmed && isSelected && !isCorrectOption -> WrongRed
                                else -> Color.Transparent
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isConfirmed) { selectedOption = idx }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isConfirmed && isCorrectOption -> CorrectGreen
                                                    isConfirmed && isSelected && !isCorrectOption -> WrongRed
                                                    isSelected -> accent
                                                    else -> MaterialTheme.colorScheme.surface
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optionLetters[idx],
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected || (isConfirmed && isCorrectOption)) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF131936),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Instant Mascot Explanation Banner after checking
                AnimatedVisibility(visible = isConfirmed) {
                    val isRight = selectedOption == currentQuestion.correctIndex
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isRight) CorrectGreenBg else WrongRedBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, if (isRight) CorrectGreen else WrongRed, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MascotCharacter(
                                size = 72.dp,
                                mood = if (isRight) MascotMood.EXCITED else MascotMood.ENCOURAGING
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = if (isRight) CorrectGreen else WrongRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRight) "Mantap! Jawaban Benar!" else "Hampir tepat! Yuk cek pembahasannya:",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isRight) CorrectGreen else WrongRed
                                    )
                                }
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF131936)
                                )
                            }
                        }
                    }
                }

                // Primary Action Button
                Button(
                    onClick = {
                        if (!isConfirmed) {
                            val chosen = selectedOption ?: return@Button
                            isConfirmed = true
                            if (chosen == currentQuestion.correctIndex) {
                                correctCount++
                                streak++
                                if (streak > maxStreak) maxStreak = streak
                            } else {
                                streak = 0
                            }
                        } else {
                            if (currentIndex < questions.lastIndex) {
                                currentIndex++
                                selectedOption = null
                                isConfirmed = false
                            } else {
                                val finalScore = ((correctCount * 100f) / questions.size).roundToInt()
                                onSaveScore(finalScore)
                                finished = true
                            }
                        }
                    },
                    enabled = selectedOption != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_action_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text(
                        text = when {
                            !isConfirmed -> "Periksa Jawaban"
                            currentIndex < questions.lastIndex -> "Soal Berikutnya"
                            else -> "Lihat Skor Akhir"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Result Summary Card
                val finalScore = ((correctCount * 100f) / questions.size).roundToInt()
                val titleRank = when {
                    finalScore >= 85 -> "Master Parabola!"
                    finalScore >= 70 -> "Keren & Hebat!"
                    else -> "Terus Berlatih!"
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MascotCharacter(
                            size = 118.dp,
                            mood = if (finalScore >= 70) MascotMood.EXCITED else MascotMood.ENCOURAGING
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SunnyAmber.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFB45309))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = titleRank,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }

                        Text(
                            text = "$finalScore",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.displayLarge,
                            color = accent
                        )
                        Text(
                            text = "Kamu menjawab benar $correctCount dari ${questions.size} soal • Rekor beruntun: ${maxStreak}x\nSkor terbaik tersimpan: ${maxOf(bestScore, finalScore)}",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = null
                                isConfirmed = false
                                correctCount = 0
                                streak = 0
                                maxStreak = 0
                                finished = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_retry_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ulangi Latihan Soal", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                SectionFooterBar(
                    accentColor = accent,
                    nextLabel = "Lanjut: Studi Kasus HOTS",
                    onHome = onBackHome,
                    onNext = onNextModule
                )
            }
        }
    }
}
