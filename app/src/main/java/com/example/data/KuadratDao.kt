package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KuadratDao {
    @Query("SELECT * FROM learning_progress")
    fun observeAllProgress(): Flow<List<LearningProgressEntity>>

    @Query("SELECT * FROM learning_progress WHERE sectionId = :sectionId LIMIT 1")
    suspend fun getProgress(sectionId: String): LearningProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LearningProgressEntity)

    @Query("DELETE FROM learning_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM learning_reflections ORDER BY createdAt DESC")
    fun observeReflections(): Flow<List<ReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: ReflectionEntity)

    @Query("DELETE FROM learning_reflections WHERE id = :id")
    suspend fun deleteReflectionById(id: Int)

    @Query("SELECT * FROM student_sessions ORDER BY lastActiveAt DESC")
    fun observeSessions(): Flow<List<StudentSessionEntity>>

    @Query("SELECT * FROM student_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Int): StudentSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudentSessionEntity): Long

    @Update
    suspend fun updateSession(session: StudentSessionEntity)

    @Query("DELETE FROM student_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Int)

    @Query("DELETE FROM student_sessions")
    suspend fun clearAllSessions()
}
