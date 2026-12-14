package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.QuadraticCurriculumData
import com.example.model.QuadraticMathUtils
import com.example.ui.ActiveLearnerState
import com.example.ui.DashboardSummary
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotMood
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBg
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBg

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    activeLearner: ActiveLearnerState,
    totalSessionsCount: Int,
    mascotTipIndex: Int,
    onTapMascot: () -> Unit,
    onSelectModule: (AppDestination) -> Unit,
    onOpenTeacherMonitor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressRatio by animateFloatAsState(
        targetValue = summary.completedCount.toFloat() / summary.totalModules.toFloat(),
        animationSpec = tween(600),
        label = "module_progress"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Mascot Hero Welcome Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(IndigoDeep, IndigoPrimary, Color(0xFF0096C7))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Functions,
                                        contentDescription = null,
                                        tint = SunnyAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "MATEMATIKA KELAS X SMA",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Halo, Sobat Kuadrat!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Jelajahi serunya kurva parabola f(x) = ax² + bx + c bersama Kubi!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        MascotCharacter(
                            size = 112.dp,
                            mood = MascotMood.HAPPY,
                            onTap = onTapMascot
                        )
                    }

                    // Interactive Mascot Speech Bubble
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onTapMascot)
                            .testTag("mascot_speech_bubble")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SunnyAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            AnimatedContent(
                                targetState = QuadraticCurriculumData.mascotTips[mascotTipIndex],
                                label = "mascot_tip",
                                modifier = Modifier.weight(1f)
                            ) { tip ->
                                Column {
                                    Text(
                                        text = tip,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Ketuk Kubi untuk tips berikutnya",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SunnyAmber
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Score & Progress Summary Strip
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScoreBadgeTile(
                            label = "Skor Kuis",
                            value = "${summary.quizBestScore}",
                            accent = Color(0xFFF43F5E),
                            icon = Icons.Rounded.Quiz
                        )
                        ScoreBadgeTile(
                            label = "Skor HOTS",
                            value = "${summary.hotsBestScore}",
                            accent = Color(0xFF10B981),
                            icon = Icons.Rounded.Psychology
                        )
                        ScoreBadgeTile(
                            label = "Total XP",
                            value = "${summary.totalXp}",
                            accent = SunnyAmber,
                            icon = Icons.Rounded.EmojiEvents
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Progres Petualangan Belajar",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${summary.completedCount}/${summary.totalModules} Modul",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = TealSecondary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = TealSecondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }

                    // Active Learner & Teacher Control Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (activeLearner.isRegistered) CorrectGreenBg else IndigoPrimary.copy(alpha = 0.09f),
                            modifier = Modifier
                                .weight(1.25f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectModule(AppDestination.COVER) }
                                .testTag("home_learner_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (activeLearner.isRegistered) Icons.Rounded.Timer else Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = if (activeLearner.isRegistered) CorrectGreen else IndigoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = if (activeLearner.isRegistered) {
                                            "${activeLearner.studentName} (${activeLearner.studentClass})"
                                        } else {
                                            "Belum Isi Nama & Kelas"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (activeLearner.isRegistered) CorrectGreen else IndigoPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (activeLearner.isRegistered) {
                                            "Durasi: ${QuadraticMathUtils.formatDuration(activeLearner.durationSeconds)}"
                                        } else {
                                            "Ketuk untuk isi di Sampul"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenTeacherMonitor,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_teacher_monitor_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupervisorAccount,
                                contentDescription = "Kontrol Guru",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Guru ($totalSessionsCount)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Mandatory Identity Lock Banner when student hasn't registered Name & Class
        if (!activeLearner.isRegistered) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = WrongRedBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, WrongRed.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Aplikasi Terkunci",
                                tint = WrongRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Isi Nama & Kelas Terlebih Dahulu",
                                style = MaterialTheme.typography.titleMedium,
                                color = WrongRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Menu pembelajaran terkunci sampai kamu memasukkan Nama Lengkap dan Kelas di Halaman Sampul agar guru dapat memantau aktivitas belajarmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF450A0A)
                        )
                        Button(
                            onClick = { onSelectModule(AppDestination.COVER) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("home_unlock_cover_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Halaman Sampul & Isi Identitas", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Menu Utama Pembelajaran",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (activeLearner.isRegistered) "8 Tahap Aktif" else "Terkunci",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (activeLearner.isRegistered) MaterialTheme.colorScheme.primary else WrongRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Colorful Responsive Grid of 8 Modules
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 600.dp) 4 else 2
                val modules = AppDestination.learningModules
                val rows = modules.chunked(columns)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { module ->
                                val progress = summary.progressMap[module.id]
                                val isLocked = !activeLearner.isRegistered && module != AppDestination.COVER
                                ColorfulModuleCard(
                                    module = module,
                                    isCompleted = progress?.completed == true,
                                    isLocked = isLocked,
                                    bestScore = progress?.bestScore ?: 0,
                                    onClick = { onSelectModule(module) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size < columns) {
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ScoreBadgeTile(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ColorfulModuleCard(
    module: AppDestination,
    isCompleted: Boolean,
    isLocked: Boolean,
    bestScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (module) {
        AppDestination.COVER -> Icons.Rounded.Book
        AppDestination.INTRO -> Icons.Rounded.Explore
        AppDestination.MATERIAL -> Icons.Rounded.MenuBook
        AppDestination.SIMULATION -> Icons.Rounded.ShowChart
        AppDestination.QUIZ -> Icons.Rounded.Quiz
        AppDestination.HOTS -> Icons.Rounded.Psychology
        AppDestination.REFLECTION -> Icons.Rounded.EditNote
        AppDestination.CLOSING -> Icons.Rounded.Info
        AppDestination.HOME -> Icons.Rounded.Book
        AppDestination.TEACHER_DATA -> Icons.Rounded.SupervisorAccount
    }

    val effectiveAccent = if (isLocked) Color(0xFF94A3B8) else module.accentColor

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("menu_card_${module.id}"),
        shape = RoundedCornerShape(22.dp),
        color = effectiveAccent.copy(alpha = 0.11f)
    ) {
        Column(
            modifier = Modifier
                .border(1.5.dp, effectiveAccent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(effectiveAccent, effectiveAccent.copy(alpha = 0.75f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = module.title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                when {
                    isLocked -> {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Terkunci",
                            tint = WrongRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Modul Selesai",
                            tint = CorrectGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(effectiveAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = module.numberLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = effectiveAccent,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if ((module == AppDestination.QUIZ || module == AppDestination.HOTS) && bestScore > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = module.accentColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "Skor Terbaik: $bestScore",
                        style = MaterialTheme.typography.labelSmall,
                        color = module.accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
