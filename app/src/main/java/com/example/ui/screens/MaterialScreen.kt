package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.ConceptNodeItem
import com.example.model.QuadraticCurriculumData
import com.example.model.WorkedExampleItem
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.FormulaPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun MaterialScreen(
    isCompleted: Boolean,
    onMarkComplete: () -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    LaunchedEffect(Unit) {
        onMarkComplete()
    }

    val accent = AppDestination.MATERIAL.accentColor
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Peta Konsep", "Ringkasan", "Contoh Soal")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.MATERIAL,
            isCompleted = isCompleted,
            onBack = onBackHome
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = accent
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("materi_tab_$index"),
                    text = {
                        Text(
                            text = label,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = when (index) {
                                0 -> Icons.Rounded.AccountTree
                                1 -> Icons.Rounded.Summarize
                                else -> Icons.Rounded.Assignment
                            },
                            contentDescription = label
                        )
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedContent(targetState = selectedTab, label = "materi_tab_content") { tab ->
                when (tab) {
                    0 -> ConceptMapTab(accent = accent)
                    1 -> SummaryTab()
                    else -> WorkedExamplesTab()
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = "Lanjut: Simulasi Grafik",
                onHome = onBackHome,
                onNext = onNextModule
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConceptMapTab(accent: Color) {
    val nodes = QuadraticCurriculumData.conceptNodes
    var selectedNodeIndex by remember { mutableIntStateOf(0) }
    val activeNode = nodes[selectedNodeIndex]

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Visual Concept Map Tree Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Peta Konsep Interaktif",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Ketuk setiap simpul konsep di bawah untuk melihat rumus & grafik pratinjau!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Root Node
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(accent)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "FUNGSI KUADRAT  f(x) = ax² + bx + c",
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Connector Canvas Branches
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                ) {
                    val midX = size.width / 2f
                    drawLine(accent.copy(alpha = 0.5f), Offset(midX, 0f), Offset(midX, size.height * 0.5f), 4f)
                    drawLine(
                        accent.copy(alpha = 0.5f),
                        Offset(size.width * 0.14f, size.height * 0.5f),
                        Offset(size.width * 0.86f, size.height * 0.5f),
                        4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                    listOf(0.14f, 0.5f, 0.86f).forEach { frac ->
                        drawLine(
                            accent.copy(alpha = 0.5f),
                            Offset(size.width * frac, size.height * 0.5f),
                            Offset(size.width * frac, size.height),
                            4f
                        )
                    }
                }

                // Tappable Concept Nodes
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nodes.forEachIndexed { idx, node ->
                        val isSelected = idx == selectedNodeIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) node.accent else node.accent.copy(alpha = 0.12f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedNodeIndex = idx }
                                .testTag("concept_node_${node.id}")
                        ) {
                            Text(
                                text = "${idx + 1}. ${node.title}",
                                color = if (isSelected) Color.White else node.accent,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selected Concept Detail + Live Mini Parabola Graph
        ConceptDetailCard(node = activeNode)
    }
}

@Composable
private fun ConceptDetailCard(node: ConceptNodeItem) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, node.accent.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = node.title,
                style = MaterialTheme.typography.headlineMedium,
                color = node.accent
            )
            FormulaPill(formula = node.formula, accentColor = node.accent)
            Text(
                text = node.shortSummary,
                style = MaterialTheme.typography.titleMedium
            )

            node.detailedPoints.forEach { pt ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = node.accent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = pt, style = MaterialTheme.typography.bodyMedium)
                }
            }

            DynamicParabolaGraph(
                a = node.previewA,
                b = node.previewB,
                c = node.previewC,
                height = 195.dp,
                curveColor = node.accent
            )
        }
    }
}

@Composable
private fun SummaryTab() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuadraticCurriculumData.conceptNodes.forEach { node ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, node.accent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = node.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = node.accent
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = node.accent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = node.formula,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = node.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(text = node.shortSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    node.detailedPoints.forEach { point ->
                        Text(
                            text = "• $point",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkedExamplesTab() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        QuadraticCurriculumData.workedExamples.forEach { example ->
            WorkedExampleCard(example = example)
        }
    }
}

@Composable
private fun WorkedExampleCard(example: WorkedExampleItem) {
    var revealedSteps by remember { mutableIntStateOf(1) }
    var showGraph by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = example.title,
                style = MaterialTheme.typography.titleLarge,
                color = AppDestination.MATERIAL.accentColor
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = example.problem,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }

            example.steps.take(revealedSteps).forEachIndexed { idx, step ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(AppDestination.MATERIAL.accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = step, style = MaterialTheme.typography.bodyMedium)
                }
            }

            AnimatedVisibility(visible = revealedSteps >= example.steps.size) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CorrectGreen.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Kesimpulan: ${example.finalAnswer}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = CorrectGreen,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (revealedSteps < example.steps.size) {
                    Button(
                        onClick = { revealedSteps++ },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppDestination.MATERIAL.accentColor)
                    ) {
                        Text("Langkah Berikutnya (${revealedSteps}/${example.steps.size})")
                    }
                }
                OutlinedButton(
                    onClick = { showGraph = !showGraph },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showGraph) "Sembunyikan Grafik" else "Lihat Grafik")
                }
            }

            AnimatedVisibility(visible = showGraph) {
                DynamicParabolaGraph(
                    a = example.a,
                    b = example.b,
                    c = example.c,
                    height = 200.dp
                )
            }
        }
    }
}
