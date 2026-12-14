package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.QuadraticMathUtils
import com.example.ui.SimulatorState
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.FormulaPill
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.VioletAccent
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulationScreen(
    state: SimulatorState,
    isCompleted: Boolean,
    onUpdateParams: (Float?, Float?, Float?) -> Unit,
    onToggleProjectile: () -> Unit,
    onApplyPreset: (Float, Float, Float) -> Unit,
    onMarkComplete: () -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    LaunchedEffect(Unit) {
        onMarkComplete()
    }

    val accent = AppDestination.SIMULATION.accentColor
    val d = QuadraticMathUtils.discriminant(state.a, state.b, state.c)
    val xp = QuadraticMathUtils.vertexX(state.a, state.b)
    val yp = QuadraticMathUtils.vertexY(state.a, state.b, state.c)
    val roots = QuadraticMathUtils.xIntercepts(state.a, state.b, state.c)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.SIMULATION,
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
            FormulaPill(
                formula = QuadraticMathUtils.formatEquation(state.a, state.b, state.c),
                accentColor = IndigoPrimary
            )

            // Live Dynamic Parabola Graph
            DynamicParabolaGraph(
                a = state.a,
                b = state.b,
                c = state.c,
                height = 250.dp,
                animateProjectile = state.animateProjectile
            )

            // Graph Legend + Projectile Animation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot("Puncak", Color(0xFFF43F5E))
                    LegendDot("Akar X", SunnyAmber)
                    LegendDot("Potong Y", TealSecondary)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onToggleProjectile,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.animateProjectile) CoralTertiary else TealSecondary
                        ),
                        modifier = Modifier.testTag("toggle_projectile_button")
                    ) {
                        Icon(
                            imageVector = if (state.animateProjectile) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (state.animateProjectile) "Stop Bola" else "Animasi")
                    }

                    OutlinedButton(
                        onClick = { onApplyPreset(1f, -2f, -3f) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("reset_graph_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Interactive Coefficient Sliders Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Atur Parameter Koefisien (a ≠ 0)", style = MaterialTheme.typography.titleMedium)

                    ParamSliderRow(
                        label = "Koefisien a (Kelengkungan)",
                        value = state.a,
                        range = -3f..3f,
                        step = 0.25f,
                        color = IndigoPrimary,
                        onValueChange = { onUpdateParams(it, null, null) }
                    )
                    ParamSliderRow(
                        label = "Koefisien b (Pergeseran)",
                        value = state.b,
                        range = -6f..6f,
                        step = 0.5f,
                        color = VioletAccent,
                        onValueChange = { onUpdateParams(null, it, null) }
                    )
                    ParamSliderRow(
                        label = "Konstanta c (Potong Sumbu-Y)",
                        value = state.c,
                        range = -6f..6f,
                        step = 0.5f,
                        color = TealSecondary,
                        onValueChange = { onUpdateParams(null, null, it) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Preset Kurva Cepat:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetChip("Senyum (a>0)", IndigoPrimary) { onApplyPreset(1f, 0f, -4f) }
                        PresetChip("Cemberut Puncak (0,4)", CoralTertiary) { onApplyPreset(-1f, 0f, 4f) }
                        PresetChip("Menyinggung D=0", SunnyAmber) { onApplyPreset(1f, -4f, 4f) }
                        PresetChip("Definit Positif", TealSecondary) { onApplyPreset(1f, 0f, 2f) }
                    }
                }
            }

            // Live Mathematical Analysis Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Analisis Grafik Real-Time", style = MaterialTheme.typography.titleLarge)

                    AnalysisRow(
                        label = "Arah Bukaan",
                        value = if (state.a > 0f) "Terbuka ke Atas (Nilai Minimum)" else "Terbuka ke Bawah (Nilai Maksimum)"
                    )
                    AnalysisRow(
                        label = "Diskriminan (D)",
                        value = "D = ${QuadraticMathUtils.formatNum(d)} (${
                            when {
                                d > 0.05f -> "2 Titik Potong Sumbu-X"
                                abs(d) <= 0.05f -> "Menyinggung Sumbu-X (1 Titik)"
                                else -> "Tidak Memotong Sumbu-X"
                            }
                        })"
                    )
                    AnalysisRow(
                        label = "Sumbu Simetri",
                        value = "x = ${QuadraticMathUtils.formatNum(xp)}"
                    )
                    AnalysisRow(
                        label = "Titik Puncak",
                        value = "(${QuadraticMathUtils.formatNum(xp)}, ${QuadraticMathUtils.formatNum(yp)})"
                    )
                    AnalysisRow(
                        label = "Potong Sumbu-Y",
                        value = "(0, ${QuadraticMathUtils.formatNum(state.c)})"
                    )
                    AnalysisRow(
                        label = "Akar / Potong X",
                        value = if (roots.isEmpty()) "Tidak ada akar real"
                        else roots.joinToString(" & ") { "(${QuadraticMathUtils.formatNum(it)}, 0)" }
                    )
                }
            }

            // Interactive Exploration Missions
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = accent.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Misi Eksplorasi Simulator (${state.completedMissions.size}/3)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    MissionItem(
                        done = 1 in state.completedMissions,
                        text = "Misi 1: Buat parabola terbuka ke bawah dengan titik puncak tepat di (0, 4)."
                    )
                    MissionItem(
                        done = 2 in state.completedMissions,
                        text = "Misi 2: Buat parabola terbuka ke atas yang menyinggung sumbu-X (D = 0)."
                    )
                    MissionItem(
                        done = 3 in state.completedMissions,
                        text = "Misi 3: Buat parabola terbuka ke atas dengan 2 titik potong sumbu-X simetris terhadap sumbu-Y."
                    )
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = "Lanjut: Latihan Soal",
                onHome = onBackHome,
                onNext = onNextModule
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ParamSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    color: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                text = QuadraticMathUtils.formatNum(value),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Slider(
            value = value,
            onValueChange = { raw ->
                val snapped = (raw / step).roundToInt() * step
                onValueChange(snapped)
            },
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
        )
    }
}

@Composable
private fun PresetChip(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun AnalysisRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.3f)
        )
    }
}

@Composable
private fun MissionItem(done: Boolean, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (done) CorrectGreen else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (done) FontWeight.Bold else FontWeight.Normal
        )
    }
}
