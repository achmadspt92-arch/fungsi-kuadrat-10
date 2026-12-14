package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.HotsCaseItem
import com.example.model.QuadraticCurriculumData
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.FormulaPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import kotlin.math.roundToInt

@Composable
fun HotsScreen(
    bestScore: Int,
    isCompleted: Boolean,
    onSaveScore: (Int) -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    val cases = QuadraticCurriculumData.hotsCases
    var selectedCaseIndex by remember { mutableIntStateOf(0) }
    val activeCase = cases[selectedCaseIndex]
    var showHint by remember { mutableStateOf(false) }

    // Map key: "${caseId}_$stepIdx" -> chosenOptionIdx
    val answeredMap = remember { mutableStateMapOf<String, Int>() }
    val accent = AppDestination.HOTS.accentColor

    val totalSteps = cases.sumOf { it.steps.size }
    val totalCorrect = cases.sumOf { c ->
        c.steps.indices.count { sIdx ->
            answeredMap["${c.id}_$sIdx"] == c.steps[sIdx].correctIndex
        }
    }
    val currentHotsScore = ((totalCorrect * 100f) / totalSteps).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.HOTS,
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
            // Case Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cases.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedCaseIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accent else accent.copy(alpha = 0.12f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedCaseIndex = idx
                                showHint = false
                            }
                            .testTag("hots_case_tab_$idx")
                    ) {
                        Text(
                            text = "Kasus ${idx + 1}",
                            color = if (isSelected) Color.White else accent,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Active HOTS Case Card
            HotsCaseDetailCard(
                caseItem = activeCase,
                accent = accent,
                showHint = showHint,
                onToggleHint = { showHint = !showHint },
                answeredMap = answeredMap,
                onAnswerStep = { stepIdx, optionIdx ->
                    answeredMap["${activeCase.id}_$stepIdx"] = optionIdx
                    val updatedCorrect = cases.sumOf { c ->
                        c.steps.indices.count { sIdx ->
                            answeredMap["${c.id}_$sIdx"] == c.steps[sIdx].correctIndex
                        }
                    }
                    val updatedScore = ((updatedCorrect * 100f) / totalSteps).roundToInt()
                    onSaveScore(updatedScore)
                }
            )

            // HOTS Live Score Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Progres Studi Kasus HOTS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$totalCorrect / $totalSteps pertanyaan terpecahkan • Skor terbaik: ${maxOf(bestScore, currentHotsScore)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = "Lanjut: Refleksi Belajar",
                onHome = onBackHome,
                onNext = onNextModule
            )
        }
    }
}

@Composable
private fun HotsCaseDetailCard(
    caseItem: HotsCaseItem,
    accent: Color,
    showHint: Boolean,
    onToggleHint: () -> Unit,
    answeredMap: Map<String, Int>,
    onAnswerStep: (Int, Int) -> Unit
) {
    val yRange = when (caseItem.id) {
        "hots_bola" -> -1f..9f
        "hots_bisnis" -> -200f..1000f
        else -> -1f..11f
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.14f)
            ) {
                Text(
                    text = caseItem.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(text = caseItem.title, style = MaterialTheme.typography.titleLarge)
            Text(text = caseItem.scenario, style = MaterialTheme.typography.bodyMedium)

            FormulaPill(formula = caseItem.formulaText, accentColor = accent)

            DynamicParabolaGraph(
                a = caseItem.a,
                b = caseItem.b,
                c = caseItem.c,
                height = 200.dp,
                xRange = caseItem.minX..caseItem.maxX,
                yRange = yRange,
                animateProjectile = caseItem.id == "hots_bola",
                curveColor = accent
            )

            OutlinedButton(
                onClick = onToggleHint,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SunnyAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showHint) "Tutup Petunjuk Analisis" else "Buka Petunjuk Analisis (Hint)")
            }

            AnimatedVisibility(visible = showHint) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SunnyAmber.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = caseItem.hint,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Multi-step HOTS questions
            caseItem.steps.forEachIndexed { stepIdx, stepQ ->
                val chosenIdx = answeredMap["${caseItem.id}_$stepIdx"]
                val isAnswered = chosenIdx != null

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stepQ.prompt,
                            style = MaterialTheme.typography.titleMedium
                        )

                        stepQ.options.forEachIndexed { optIdx, optText ->
                            val isChosen = chosenIdx == optIdx
                            val isRight = optIdx == stepQ.correctIndex
                            val bg = when {
                                isAnswered && isRight -> CorrectGreenBg
                                isAnswered && isChosen && !isRight -> WrongRedBg
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val border = when {
                                isAnswered && isRight -> CorrectGreen
                                isAnswered && isChosen && !isRight -> WrongRed
                                else -> MaterialTheme.colorScheme.outline
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.2.dp, border, RoundedCornerShape(12.dp))
                                    .clickable { onAnswerStep(stepIdx, optIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isAnswered && (isRight || isChosen)) Color(0xFF131936) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isAnswered && isRight) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Benar",
                                            tint = CorrectGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = isAnswered) {
                            val gotItRight = chosenIdx == stepQ.correctIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (gotItRight) CorrectGreen.copy(alpha = 0.14f) else WrongRed.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Pembahasan: ${stepQ.explanation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (gotItRight) CorrectGreen else WrongRed,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
