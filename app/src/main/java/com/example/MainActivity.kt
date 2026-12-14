package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.KuadratDatabase
import com.example.data.LearningRepository
import com.example.model.AppDestination
import com.example.ui.KuadratViewModel
import com.example.ui.screens.ClosingScreen
import com.example.ui.screens.CoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotsScreen
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.MaterialScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReflectionScreen
import com.example.ui.screens.SimulationScreen
import com.example.ui.screens.TeacherMonitorScreen
import com.example.ui.theme.KuadratKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KuadratKuTheme {
                KuadratKuApp()
            }
        }
    }
}

@Composable
fun KuadratKuApp() {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        val db = KuadratDatabase.getInstance(context)
        LearningRepository(db.kuadratDao())
    }
    val viewModel: KuadratViewModel = viewModel(
        factory = KuadratViewModel.Factory(repository)
    )

    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val reflections by viewModel.reflections.collectAsStateWithLifecycle()
    val mascotTipIndex by viewModel.mascotTipIndex.collectAsStateWithLifecycle()
    val simulatorState by viewModel.simulatorState.collectAsStateWithLifecycle()
    val activeLearner by viewModel.activeLearner.collectAsStateWithLifecycle()
    val gateWarningMessage by viewModel.gateWarningMessage.collectAsStateWithLifecycle()
    val studentSessions by viewModel.studentSessions.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                label = "main_navigation"
            ) { screen ->
                when (screen) {
                    AppDestination.HOME -> HomeScreen(
                        summary = summary,
                        activeLearner = activeLearner,
                        totalSessionsCount = studentSessions.size,
                        mascotTipIndex = mascotTipIndex,
                        onTapMascot = viewModel::cycleMascotTip,
                        onSelectModule = viewModel::navigateTo,
                        onOpenTeacherMonitor = { viewModel.navigateTo(AppDestination.TEACHER_DATA) }
                    )

                    AppDestination.COVER -> CoverScreen(
                        activeLearner = activeLearner,
                        gateWarningMessage = gateWarningMessage,
                        isCompleted = summary.progressMap[AppDestination.COVER.id]?.completed == true,
                        onRegisterLearner = viewModel::registerOrUpdateLearner,
                        onOpenTeacherMonitor = { viewModel.navigateTo(AppDestination.TEACHER_DATA) },
                        onMarkComplete = { viewModel.markSectionCompleted(AppDestination.COVER.id) },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.INTRO) }
                    )

                    AppDestination.INTRO -> IntroScreen(
                        isCompleted = summary.progressMap[AppDestination.INTRO.id]?.completed == true,
                        onMarkComplete = { viewModel.markSectionCompleted(AppDestination.INTRO.id) },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.MATERIAL) }
                    )

                    AppDestination.MATERIAL -> MaterialScreen(
                        isCompleted = summary.progressMap[AppDestination.MATERIAL.id]?.completed == true,
                        onMarkComplete = { viewModel.markSectionCompleted(AppDestination.MATERIAL.id) },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.SIMULATION) }
                    )

                    AppDestination.SIMULATION -> SimulationScreen(
                        state = simulatorState,
                        isCompleted = summary.progressMap[AppDestination.SIMULATION.id]?.completed == true,
                        onUpdateParams = viewModel::updateSimulatorParams,
                        onToggleProjectile = viewModel::toggleProjectileAnimation,
                        onApplyPreset = viewModel::applySimulatorPreset,
                        onMarkComplete = { viewModel.markSectionCompleted(AppDestination.SIMULATION.id) },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.QUIZ) }
                    )

                    AppDestination.QUIZ -> QuizScreen(
                        bestScore = summary.quizBestScore,
                        isCompleted = summary.progressMap[AppDestination.QUIZ.id]?.completed == true,
                        onSaveScore = { score ->
                            viewModel.markSectionCompleted(AppDestination.QUIZ.id, score)
                        },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.HOTS) }
                    )

                    AppDestination.HOTS -> HotsScreen(
                        bestScore = summary.hotsBestScore,
                        isCompleted = summary.progressMap[AppDestination.HOTS.id]?.completed == true,
                        onSaveScore = { score ->
                            viewModel.markSectionCompleted(AppDestination.HOTS.id, score)
                        },
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.REFLECTION) }
                    )

                    AppDestination.REFLECTION -> ReflectionScreen(
                        defaultStudentName = activeLearner.studentName,
                        reflections = reflections,
                        isCompleted = summary.progressMap[AppDestination.REFLECTION.id]?.completed == true,
                        onSaveReflection = viewModel::saveReflection,
                        onDeleteReflection = viewModel::deleteReflection,
                        onBackHome = viewModel::navigateBackHome,
                        onNextModule = { viewModel.navigateTo(AppDestination.CLOSING) }
                    )

                    AppDestination.CLOSING -> ClosingScreen(
                        summary = summary,
                        isCompleted = summary.progressMap[AppDestination.CLOSING.id]?.completed == true,
                        onMarkComplete = { viewModel.markSectionCompleted(AppDestination.CLOSING.id) },
                        onBackHome = viewModel::navigateBackHome
                    )

                    AppDestination.TEACHER_DATA -> TeacherMonitorScreen(
                        sessions = studentSessions,
                        activeLearner = activeLearner,
                        onStartFreshStudent = viewModel::startFreshStudentMode,
                        onDeleteSession = viewModel::deleteStudentSession,
                        onClearAllSessions = viewModel::clearAllStudentSessions,
                        onBackHome = viewModel::navigateBackHome
                    )
                }
            }
        }
    }
}
