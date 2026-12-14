package com.example.data

import kotlinx.coroutines.flow.Flow

class LearningRepository(private val dao: KuadratDao) {
    val allProgress: Flow<List<LearningProgressEntity>> = dao.observeAllProgress()
    val reflections: Flow<List<ReflectionEntity>> = dao.observeReflections()
    val sessions: Flow<List<StudentSessionEntity>> = dao.observeSessions()

    suspend fun markSectionCompleted(sectionId: String, score: Int = 100) {
        val existing = dao.getProgress(sectionId)
        val best = maxOf(existing?.bestScore ?: 0, score.coerceIn(0, 100))
        val attempts = (existing?.attempts ?: 0) + 1
        dao.upsertProgress(
            LearningProgressEntity(
                sectionId = sectionId,
                completed = true,
                bestScore = best,
                attempts = attempts,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveReflection(
        studentName: String,
        moodRating: Int,
        understoodConcepts: List<String>,
        reflectionNote: String,
        nextTarget: String
    ) {
        dao.insertReflection(
            ReflectionEntity(
                studentName = studentName.trim().ifBlank { "Siswa Hebat" },
                moodRating = moodRating.coerceIn(1, 5),
                understoodConcepts = understoodConcepts.joinToString(", "),
                reflectionNote = reflectionNote.trim(),
                nextTarget = nextTarget.trim()
            )
        )
        markSectionCompleted("refleksi", 100)
    }

    suspend fun deleteReflection(id: Int) {
        dao.deleteReflectionById(id)
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
    }

    suspend fun createStudentSession(
        studentName: String,
        studentClass: String,
        completedModules: Int,
        quizScore: Int,
        hotsScore: Int
    ): Int {
        val now = System.currentTimeMillis()
        val insertedId = dao.insertSession(
            StudentSessionEntity(
                studentName = studentName.trim(),
                studentClass = studentClass.trim(),
                startedAt = now,
                lastActiveAt = now,
                durationSeconds = 0L,
                completedModules = completedModules,
                quizScore = quizScore,
                hotsScore = hotsScore
            )
        )
        return insertedId.toInt()
    }

    suspend fun updateSessionDetails(
        sessionId: Int,
        studentName: String,
        studentClass: String
    ) {
        val existing = dao.getSessionById(sessionId) ?: return
        dao.updateSession(
            existing.copy(
                studentName = studentName.trim(),
                studentClass = studentClass.trim(),
                lastActiveAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun syncSessionMetrics(
        sessionId: Int,
        durationSeconds: Long,
        completedModules: Int,
        quizScore: Int,
        hotsScore: Int
    ) {
        val existing = dao.getSessionById(sessionId) ?: return
        dao.updateSession(
            existing.copy(
                lastActiveAt = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                completedModules = completedModules,
                quizScore = quizScore,
                hotsScore = hotsScore
            )
        )
    }

    suspend fun deleteSession(id: Int) {
        dao.deleteSessionById(id)
    }

    suspend fun clearAllSessions() {
        dao.clearAllSessions()
    }
}
