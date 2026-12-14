package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LearningProgressEntity
import com.example.data.LearningRepository
import com.example.data.ReflectionEntity
import com.example.data.StudentSessionEntity
import com.example.model.AppDestination
import com.example.model.QuadraticCurriculumData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

data class SimulatorState(
    val a: Float = 1f,
    val b: Float = -2f,
    val c: Float = -3f,
    val animateProjectile: Boolean = false,
    val completedMissions: Set<Int> = emptySet()
)

data class DashboardSummary(
    val progressMap: Map<String, LearningProgressEntity> = emptyMap(),
    val completedCount: Int = 0,
    val totalModules: Int = AppDestination.learningModules.size,
    val quizBestScore: Int = 0,
    val hotsBestScore: Int = 0,
    val totalXp: Int = 0
)

data class ActiveLearnerState(
    val sessionId: Int? = null,
    val studentName: String = "",
    val studentClass: String = "",
    val durationSeconds: Long = 0L
) {
    val isRegistered: Boolean get() = sessionId != null && studentName.isNotBlank()
}

class KuadratViewModel(
    private val repository: LearningRepository
) : ViewModel() {

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _mascotTipIndex = MutableStateFlow(0)
    val mascotTipIndex: StateFlow<Int> = _mascotTipIndex.asStateFlow()

    private val _simulatorState = MutableStateFlow(SimulatorState())
    val simulatorState: StateFlow<SimulatorState> = _simulatorState.asStateFlow()

    private val _activeLearner = MutableStateFlow(ActiveLearnerState())
    val activeLearner: StateFlow<ActiveLearnerState> = _activeLearner.asStateFlow()

    private val _gateWarningMessage = MutableStateFlow<String?>(null)
    val gateWarningMessage: StateFlow<String?> = _gateWarningMessage.asStateFlow()

    val dashboardSummary: StateFlow<DashboardSummary> = repository.allProgress
        .combine(MutableStateFlow(Unit)) { list, _ ->
            val map = list.associateBy { it.sectionId }
            val completed = AppDestination.learningModules.count { map[it.id]?.completed == true }
            val quizScore = map[AppDestination.QUIZ.id]?.bestScore ?: 0
            val hotsScore = map[AppDestination.HOTS.id]?.bestScore ?: 0
            val xp = list.sumOf { if (it.completed) 50 + it.bestScore else 0 }
            DashboardSummary(
                progressMap = map,
                completedCount = completed,
                quizBestScore = quizScore,
                hotsBestScore = hotsScore,
                totalXp = xp
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DashboardSummary()
        )

    val reflections: StateFlow<List<ReflectionEntity>> = repository.reflections
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val studentSessions: StateFlow<List<StudentSessionEntity>> = repository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeLearner.value
                if (current.sessionId != null) {
                    val nextDuration = current.durationSeconds + 1L
                    _activeLearner.value = current.copy(durationSeconds = nextDuration)
                    if (nextDuration % 5L == 0L) {
                        syncSessionToDatabase(nextDuration)
                    }
                }
            }
        }
    }

    private suspend fun syncSessionToDatabase(durationSeconds: Long = _activeLearner.value.durationSeconds) {
        val sid = _activeLearner.value.sessionId ?: return
        val summary = dashboardSummary.value
        repository.syncSessionMetrics(
            sessionId = sid,
            durationSeconds = durationSeconds,
            completedModules = summary.completedCount,
            quizScore = summary.quizBestScore,
            hotsScore = summary.hotsBestScore
        )
    }

    fun registerOrUpdateLearner(name: String, studentClass: String, startNewSession: Boolean = false) {
        val cleanName = name.trim()
        val cleanClass = studentClass.trim()
        if (cleanName.isBlank() || cleanClass.isBlank()) return

        _gateWarningMessage.value = null
        viewModelScope.launch {
            val current = _activeLearner.value
            if (current.sessionId == null || startNewSession) {
                if (startNewSession) {
                    repository.resetAllProgress()
                }
                val summary = if (startNewSession) DashboardSummary() else dashboardSummary.value
                val newId = repository.createStudentSession(
                    studentName = cleanName,
                    studentClass = cleanClass,
                    completedModules = summary.completedCount,
                    quizScore = summary.quizBestScore,
                    hotsScore = summary.hotsBestScore
                )
                _activeLearner.value = ActiveLearnerState(
                    sessionId = newId,
                    studentName = cleanName,
                    studentClass = cleanClass,
                    durationSeconds = 0L
                )
            } else {
                repository.updateSessionDetails(current.sessionId, cleanName, cleanClass)
                _activeLearner.value = current.copy(
                    studentName = cleanName,
                    studentClass = cleanClass
                )
            }
        }
    }

    fun startFreshStudentMode() {
        viewModelScope.launch {
            syncSessionToDatabase()
            repository.resetAllProgress()
            _activeLearner.value = ActiveLearnerState()
            _gateWarningMessage.value = "Silakan isi Nama dan Kelas siswa baru untuk memulai pembelajaran."
            _currentDestination.value = AppDestination.COVER
        }
    }

    fun navigateTo(destination: AppDestination) {
        val allowedWithoutProfile = setOf(
            AppDestination.HOME,
            AppDestination.COVER,
            AppDestination.TEACHER_DATA
        )
        if (!_activeLearner.value.isRegistered && destination !in allowedWithoutProfile) {
            _gateWarningMessage.value = "Akses terkunci! Masukkan Nama Lengkap dan Kelas terlebih dahulu di Halaman Sampul agar aplikasi dapat berjalan."
            _currentDestination.value = AppDestination.COVER
            return
        }
        _gateWarningMessage.value = null
        _currentDestination.value = destination
    }

    fun clearGateWarning() {
        _gateWarningMessage.value = null
    }

    fun navigateBackHome() {
        _currentDestination.value = AppDestination.HOME
    }

    fun cycleMascotTip() {
        val size = QuadraticCurriculumData.mascotTips.size
        _mascotTipIndex.value = (_mascotTipIndex.value + 1) % size
    }

    fun markSectionCompleted(sectionId: String, score: Int = 100) {
        if (!_activeLearner.value.isRegistered) return
        viewModelScope.launch {
            repository.markSectionCompleted(sectionId, score)
            syncSessionToDatabase()
        }
    }

    fun updateSimulatorParams(a: Float? = null, b: Float? = null, c: Float? = null) {
        val current = _simulatorState.value
        var nextA = a ?: current.a
        if (abs(nextA) < 0.2f) {
            nextA = if (nextA >= 0f) 0.25f else -0.25f
        }
        val nextB = b ?: current.b
        val nextC = c ?: current.c

        val newMissions = current.completedMissions.toMutableSet()
        if (nextA < 0f && abs(nextB) < 0.1f && abs(nextC - 4f) < 0.1f) {
            newMissions.add(1)
        }
        val disc = nextB * nextB - 4f * nextA * nextC
        if (nextA > 0f && abs(disc) < 0.15f) {
            newMissions.add(2)
        }
        if (nextA > 0f && abs(nextB) < 0.1f && nextC < 0f) {
            newMissions.add(3)
        }

        _simulatorState.value = current.copy(
            a = nextA,
            b = nextB,
            c = nextC,
            completedMissions = newMissions
        )
        if (newMissions.size == 3) {
            markSectionCompleted(AppDestination.SIMULATION.id, 100)
        }
    }

    fun toggleProjectileAnimation() {
        _simulatorState.value = _simulatorState.value.copy(
            animateProjectile = !_simulatorState.value.animateProjectile
        )
    }

    fun applySimulatorPreset(a: Float, b: Float, c: Float) {
        updateSimulatorParams(a = a, b = b, c = c)
    }

    fun saveReflection(
        studentName: String,
        moodRating: Int,
        understoodConcepts: List<String>,
        reflectionNote: String,
        nextTarget: String
    ) {
        viewModelScope.launch {
            val effectiveName = studentName.ifBlank { _activeLearner.value.studentName }
            repository.saveReflection(
                studentName = effectiveName,
                moodRating = moodRating,
                understoodConcepts = understoodConcepts,
                reflectionNote = reflectionNote,
                nextTarget = nextTarget
            )
            syncSessionToDatabase()
        }
    }

    fun deleteReflection(id: Int) {
        viewModelScope.launch {
            repository.deleteReflection(id)
        }
    }

    fun deleteStudentSession(id: Int) {
        viewModelScope.launch {
            repository.deleteSession(id)
            if (_activeLearner.value.sessionId == id) {
                _activeLearner.value = ActiveLearnerState()
            }
        }
    }

    fun clearAllStudentSessions() {
        viewModelScope.launch {
            repository.clearAllSessions()
            _activeLearner.value = ActiveLearnerState()
        }
    }

    class Factory(private val repository: LearningRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KuadratViewModel(repository) as T
        }
    }
}
