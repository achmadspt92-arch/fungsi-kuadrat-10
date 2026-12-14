package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LearningProgressEntity::class, ReflectionEntity::class, StudentSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KuadratDatabase : RoomDatabase() {
    abstract fun kuadratDao(): KuadratDao

    companion object {
        @Volatile
        private var INSTANCE: KuadratDatabase? = null

        fun getInstance(context: Context): KuadratDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KuadratDatabase::class.java,
                    "kuadratku_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
