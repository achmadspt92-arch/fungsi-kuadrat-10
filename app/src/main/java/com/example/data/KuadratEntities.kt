package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_progress")
data class LearningProgressEntity(
    @PrimaryKey val sectionId: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val moodRating: Int,
    val understoodConcepts: String,
    val reflectionNote: String,
    val nextTarget: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_sessions")
data class StudentSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val studentClass: String,
    val startedAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val completedModules: Int = 0,
    val quizScore: Int = 0,
    val hotsScore: Int = 0
)
