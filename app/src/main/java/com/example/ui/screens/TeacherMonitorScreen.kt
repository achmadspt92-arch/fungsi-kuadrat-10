package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.StudentSessionEntity
import com.example.model.AppDestination
import com.example.model.QuadraticMathUtils
import com.example.ui.ActiveLearnerState
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeacherMonitorScreen(
    sessions: List<StudentSessionEntity>,
    activeLearner: ActiveLearnerState,
    onStartFreshStudent: () -> Unit,
    onDeleteSession: (Int) -> Unit,
    onClearAllSessions: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }

    val accent = AppDestination.TEACHER_DATA.accentColor
    var searchQuery by remember { mutableStateOf("") }
    var selectedClassFilter by remember { mutableStateOf("Semua") }
    var showConfirmClear by remember { mutableStateOf(false) }

    val availableClasses = remember(sessions) {
        listOf("Semua") + sessions.map { it.studentClass.uppercase() }.distinct().sorted()
    }

    val filteredSessions = remember(sessions, searchQuery, selectedClassFilter) {
        sessions.filter { session ->
            val matchesClass = selectedClassFilter == "Semua" ||
                session.studentClass.equals(selectedClassFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                session.studentName.contains(searchQuery, ignoreCase = true) ||
                session.studentClass.contains(searchQuery, ignoreCase = true)
            matchesClass && matchesQuery
        }
    }

    val totalDurationSec = remember(sessions, activeLearner.durationSeconds) {
        sessions.sumOf {
            if (it.id == activeLearner.sessionId) maxOf(it.durationSeconds, activeLearner.durationSeconds)
            else it.durationSeconds
        }
    }
    val avgQuiz = remember(sessions) {
        if (sessions.isEmpty()) 0 else sessions.map { it.quizScore }.average().toInt()
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text("Hapus Semua Data Siswa?") },
            text = { Text("Seluruh catatan nama, kelas, durasi belajar, dan skor siswa pada perangkat ini akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllSessions()
                        showConfirmClear = false
                    }
                ) {
                    Text("Hapus Semua", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.TEACHER_DATA,
            isCompleted = false,
            onBack = onBackHome
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Teacher Control Header Summary
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(IndigoDeep, IndigoPrimary)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Panel Kontrol Guru • SMAN 1 BALAI RIAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = SunnyAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pantau Siapa Saja yang Belajar & Durasi Aktivitasnya",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TeacherKpiTile(
                                icon = Icons.Rounded.Group,
                                label = "Total Siswa",
                                value = "${sessions.size}",
                                modifier = Modifier.weight(1f)
                            )
                            TeacherKpiTile(
                                icon = Icons.Rounded.Timer,
                                label = "Total Durasi",
                                value = QuadraticMathUtils.formatDuration(totalDurationSec),
                                modifier = Modifier.weight(1f)
                            )
                            TeacherKpiTile(
                                icon = Icons.Rounded.TrendingUp,
                                label = "Rata Kuis",
                                value = "$avgQuiz",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Action Buttons: Start New Student Session / Clear Logs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartFreshStudent,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("teacher_new_student_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealSecondary)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Catat Siswa Baru", fontWeight = FontWeight.Bold)
                    }

                    if (sessions.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showConfirmClear = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("teacher_clear_all_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset Data", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Search & Class Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari nama siswa atau kelas...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teacher_search_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableClasses.forEach { cls ->
                            val selected = cls == selectedClassFilter
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent else accent.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedClassFilter = cls }
                            ) {
                                Text(
                                    text = cls,
                                    color = if (selected) Color.White else accent,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Empty State
            if (filteredSessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Belum Ada Data Siswa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Minta siswa mengisi Nama & Kelas di Halaman Sampul agar nama dan durasi belajarnya tercatat otomatis di sini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredSessions, key = { it.id }) { session ->
                    val isActive = session.id == activeLearner.sessionId
                    val displayedDuration = if (isActive) {
                        maxOf(session.durationSeconds, activeLearner.durationSeconds)
                    } else {
                        session.durationSeconds
                    }
                    StudentSessionCard(
                        session = session,
                        displayedDurationSec = displayedDuration,
                        isActive = isActive,
                        onDelete = { onDeleteSession(session.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherKpiTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = label, tint = SunnyAmber, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun StudentSessionCard(
    session: StudentSessionEntity,
    displayedDurationSec: Long,
    isActive: Boolean,
    onDelete: () -> Unit
) {
    val startStr = remember(session.startedAt) {
        SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(session.startedAt))
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) CorrectGreen else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isActive) CorrectGreenBg else IndigoPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session.studentName.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) CorrectGreen else IndigoPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = session.studentName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = IndigoPrimary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = session.studentClass,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndigoPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Mulai: $startStr" + if (isActive) " • Sedang Belajar" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus data siswa",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SessionMetricChip(
                    label = "Durasi",
                    value = QuadraticMathUtils.formatDuration(displayedDurationSec),
                    color = TealSecondary,
                    modifier = Modifier.weight(1.2f)
                )
                SessionMetricChip(
                    label = "Modul",
                    value = "${session.completedModules}/8",
                    color = IndigoPrimary,
                    modifier = Modifier.weight(0.9f)
                )
                SessionMetricChip(
                    label = "Kuis",
                    value = "${session.quizScore}",
                    color = Color(0xFFF43F5E),
                    modifier = Modifier.weight(0.8f)
                )
                SessionMetricChip(
                    label = "HOTS",
                    value = "${session.hotsScore}",
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

@Composable
private fun SessionMetricChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = color,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
