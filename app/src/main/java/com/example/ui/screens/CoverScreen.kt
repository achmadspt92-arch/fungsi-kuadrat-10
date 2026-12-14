package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppDestination
import com.example.model.QuadraticMathUtils
import com.example.ui.ActiveLearnerState
import com.example.ui.components.FormulaPill
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotMood
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionFooterBar
import androidx.compose.material.icons.rounded.Lock
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoverScreen(
    activeLearner: ActiveLearnerState,
    gateWarningMessage: String?,
    isCompleted: Boolean,
    onRegisterLearner: (name: String, studentClass: String, startNew: Boolean) -> Unit,
    onOpenTeacherMonitor: () -> Unit,
    onMarkComplete: () -> Unit,
    onBackHome: () -> Unit,
    onNextModule: () -> Unit
) {
    BackHandler { onBackHome() }

    LaunchedEffect(activeLearner.isRegistered) {
        if (activeLearner.isRegistered) {
            onMarkComplete()
        }
    }

    val accent = AppDestination.COVER.accentColor
    var nameInput by remember(activeLearner.sessionId) { mutableStateOf(activeLearner.studentName) }
    var classInput by remember(activeLearner.sessionId) { mutableStateOf(activeLearner.studentClass) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var savedFeedback by remember { mutableStateOf(false) }

    val quickClasses = listOf("X-1", "X-2", "X-3", "X-4", "X-5", "X-6")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ModuleTopBar(
            destination = AppDestination.COVER,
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
            // Hero Cover Artwork Card with SMAN 1 BALAI RIAM Logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(IndigoDeep, IndigoPrimary)))
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cover_hero),
                            contentDescription = "Ilustrasi aplikasi Fungsi Kuadrat di dunia nyata",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp),
                            contentScale = ContentScale.Crop
                        )
                        // School Crest & Name Overlay Badge
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.95f),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_sman1_balai_riam),
                                    contentDescription = "Logo SMAN 1 Balai Riam",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "SMAN 1 BALAI RIAM",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IndigoDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Media Pembelajaran Digital",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IndigoPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SunnyAmber
                        ) {
                            Text(
                                text = "MODUL PEMBELAJARAN INTERAKTIF",
                                style = MaterialTheme.typography.labelMedium,
                                color = IndigoDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = "FUNGSI KUADRAT",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Menjelajahi Keindahan Kurva Parabola, Grafik Dinamis, dan Penerapannya dalam Kehidupan Sehari-hari.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Student Identity Input Card (Nama Pengguna & Kelas)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Badge, contentDescription = null, tint = accent)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Identitas Pengguna (Siswa)",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Diperlukan untuk pencatatan durasi & kontrol guru",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = !activeLearner.isRegistered || gateWarningMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WrongRedBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, WrongRed.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Terkunci",
                                    tint = WrongRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = gateWarningMessage ?: "Wajib mengisi Nama Lengkap dan Kelas terlebih dahulu agar aplikasi pembelajaran dapat dijalankan!",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WrongRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (activeLearner.isRegistered) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CorrectGreenBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "${activeLearner.studentName} • ${activeLearner.studentClass}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = CorrectGreen
                                        )
                                        Text(
                                            text = "Sesi aktif berjalan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                }
                                Text(
                                    text = QuadraticMathUtils.formatDuration(activeLearner.durationSeconds),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = CorrectGreen,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            validationError = null
                            savedFeedback = false
                        },
                        label = { Text("Nama Lengkap Siswa") },
                        placeholder = { Text("Contoh: Ahmad Fauzan") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cover_student_name_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = classInput,
                        onValueChange = {
                            classInput = it
                            validationError = null
                            savedFeedback = false
                        },
                        label = { Text("Kelas") },
                        placeholder = { Text("Contoh: X-1 atau X-IPA-2") },
                        leadingIcon = { Icon(Icons.Rounded.Class, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cover_student_class_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickClasses.forEach { cls ->
                            val selected = classInput.equals(cls, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent else accent.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        classInput = cls
                                        validationError = null
                                        savedFeedback = false
                                    }
                            ) {
                                Text(
                                    text = cls,
                                    color = if (selected) Color.White else accent,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    AnimatedVisibility(visible = savedFeedback) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CorrectGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Identitas tersimpan & pencatatan durasi belajar aktif!",
                                color = CorrectGreen,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                when {
                                    nameInput.isBlank() -> validationError = "Nama pengguna wajib diisi terlebih dahulu."
                                    classInput.isBlank() -> validationError = "Kelas wajib diisi (misal: X-1)."
                                    else -> {
                                        onRegisterLearner(nameInput, classInput, false)
                                        savedFeedback = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("cover_save_learner_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text(
                                text = if (activeLearner.isRegistered) "Perbarui Data" else "Mulai Belajar",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (activeLearner.isRegistered) {
                            OutlinedButton(
                                onClick = {
                                    when {
                                        nameInput.isBlank() -> validationError = "Isi nama siswa baru."
                                        classInput.isBlank() -> validationError = "Isi kelas siswa baru."
                                        else -> {
                                            onRegisterLearner(nameInput, classInput, true)
                                            savedFeedback = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cover_new_student_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Siswa Baru", maxLines = 1)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenTeacherMonitor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("cover_teacher_monitor_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.SupervisorAccount, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kontrol Guru: Lihat Data Pengguna & Durasi")
                    }
                }
            }

            FormulaPill(
                formula = "f(x) = ax² + bx + c ,  a ≠ 0",
                accentColor = accent
            )

            // Mandatory Identity Cards: Mata Pelajaran, Materi, Kelas, Jenjang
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
                    Text(
                        text = "Identitas Modul Pembelajaran",
                        style = MaterialTheme.typography.titleLarge
                    )
                    CoverInfoRow(
                        icon = Icons.Rounded.AutoStories,
                        label = "Mata Pelajaran",
                        value = "Matematika (Kurikulum Merdeka)",
                        accent = IndigoPrimary
                    )
                    CoverInfoRow(
                        icon = Icons.Rounded.Functions,
                        label = "Materi Pokok",
                        value = "Fungsi Kuadrat & Grafik Parabola",
                        accent = TealSecondary
                    )
                    CoverInfoRow(
                        icon = Icons.Rounded.Class,
                        label = "Kelas / Fase",
                        value = if (activeLearner.studentClass.isNotBlank()) {
                            "${activeLearner.studentClass} (Kelas X / Fase E)"
                        } else {
                            "Kelas X (Sepuluh) / Fase E"
                        },
                        accent = Color(0xFFF43F5E)
                    )
                    CoverInfoRow(
                        icon = Icons.Rounded.School,
                        label = "Jenjang / Satuan Pendidikan",
                        value = "SMA — SMAN 1 BALAI RIAM",
                        accent = SunnyAmber
                    )
                }
            }

            // Friendly welcome card with Mascot
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = accent.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MascotCharacter(size = 76.dp, mood = MascotMood.EXCITED)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Siap berpetualang? Isi nama dan kelasmu di atas agar guru dapat memantau progres belajarmu, lalu geser grafik parabola dan raih skor tertinggi!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            SectionFooterBar(
                accentColor = accent,
                nextLabel = if (activeLearner.isRegistered) "Lanjut: Pendahuluan" else "Isi Nama & Kelas Dulu",
                onHome = onBackHome,
                onNext = {
                    if (!activeLearner.isRegistered) {
                        validationError = "Aplikasi tidak dapat lanjut sebelum Nama Lengkap dan Kelas diisi dan disimpan!"
                    } else {
                        onNextModule()
                    }
                }
            )
        }
    }
}

@Composable
private fun CoverInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
