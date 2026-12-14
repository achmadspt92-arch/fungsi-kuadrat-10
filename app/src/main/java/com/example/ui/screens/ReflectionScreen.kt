package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ReflectionEntity
import com.example.model.AppDestination
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotMood
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReflectionScreen(
    defaultStudentName: String = "",
    reflections: List<ReflectionEntity>,
    isCompleted: Boolean,
    onSaveReflection: (String, Int, List<String>, String, String) -> Unit,
    onDeleteReflection: (Int) -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    val accent = AppDestination.REFLECTION.accentColor
    var studentName by remember(defaultStudentName) { mutableStateOf(defaultStudentName) }
    var moodRating by remember { mutableIntStateOf(4) }
    val selectedConcepts = remember { mutableStateListOf("Bentuk Umum", "Titik Puncak") }
    var reflectionNote by remember { mutableStateOf("") }
    var nextTarget by remember { mutableStateOf("") }
    var showSavedBanner by remember { mutableStateOf(false) }

    val moodLabels = listOf(
        1 to "Masih Bingung",
        2 to "Mulai Mengerti",
        3 to "Cukup Paham",
        4 to "Paham Baik",
        5 to "Sangat Paham!"
    )
    val moodEmojis = listOf("1", "2", "3", "4", "5")
    val conceptsList = listOf(
        "Bentuk Umum",
        "Peran a, b, c",
        "Diskriminan D",
        "Sumbu Simetri",
        "Titik Puncak",
        "Grafik Parabola",
        "Soal HOTS"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.REFLECTION,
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
            // Mascot Check-in Banner
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MascotCharacter(size = 76.dp, mood = MascotMood.THINKING)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bagaimana Perasaanmu Belajar Hari Ini?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tulis refleksi jujur tentang pemahamanmu, bagian yang paling seru, serta target belajarmu selanjutnya!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Reflection Input Form
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Nama Siswa (Opsional)") },
                        placeholder = { Text("Misal: Rina Kelas X-2") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reflection_name_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text("Tingkat Pemahaman Materi (Skala 1–5):", style = MaterialTheme.typography.titleMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        moodLabels.forEachIndexed { idx, (level, _) ->
                            val isSelected = moodRating == level
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { moodRating = level }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = moodEmojis[idx],
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Status: ${moodLabels.first { it.first == moodRating }.second}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Konsep yang Sudah Kamu Kuasai:", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        conceptsList.forEach { concept ->
                            val checked = concept in selectedConcepts
                            FilterChip(
                                selected = checked,
                                onClick = {
                                    if (checked) selectedConcepts.remove(concept)
                                    else selectedConcepts.add(concept)
                                },
                                label = { Text(concept) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.18f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reflectionNote,
                        onValueChange = { reflectionNote = it },
                        label = { Text("Pengalaman & Hal yang Masih Perlu Dilatih") },
                        placeholder = { Text("Contoh: Saya paling suka simulasi grafik karena langsung terlihat pergeseran puncaknya...") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reflection_note_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = nextTarget,
                        onValueChange = { nextTarget = it },
                        label = { Text("Target Belajar Berikutnya") },
                        placeholder = { Text("Contoh: Menguasai penyusunan persamaan fungsi kuadrat dari 3 titik") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = {
                            onSaveReflection(
                                studentName,
                                moodRating,
                                selectedConcepts.toList(),
                                reflectionNote.ifBlank { "Saya telah mempelajari konsep fungsi kuadrat dan mencoba simulasi grafik dinamis." },
                                nextTarget.ifBlank { "Berlatih lebih banyak soal HOTS." }
                            )
                            reflectionNote = ""
                            nextTarget = ""
                            showSavedBanner = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_reflection_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Refleksi Pembelajaran", fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = showSavedBanner) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CorrectGreenBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CorrectGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Refleksi berhasil disimpan ke jurnal belajarmu!",
                                    color = CorrectGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Saved Reflections Journal
            if (reflections.isNotEmpty()) {
                Text(
                    text = "Jurnal Refleksi Tersimpan (${reflections.size})",
                    style = MaterialTheme.typography.titleLarge
                )

                reflections.forEach { item ->
                    val dateStr = remember(item.createdAt) {
                        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(item.createdAt))
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = item.studentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                    Text(
                                        text = "$dateStr • Pemahaman: ${item.moodRating}/5",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteReflection(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus refleksi",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (item.understoodConcepts.isNotBlank()) {
                                Text(
                                    text = "Dikuasai: ${item.understoodConcepts}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(text = item.reflectionNote, style = MaterialTheme.typography.bodyMedium)
                            if (item.nextTarget.isNotBlank()) {
                                Text(
                                    text = "Target: ${item.nextTarget}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CorrectGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = "Lanjut: Penutup",
                onHome = onBackHome,
                onNext = onNextModule
            )
        }
    }
}
