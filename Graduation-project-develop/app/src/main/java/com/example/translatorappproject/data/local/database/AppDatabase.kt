package com.example.translatorappproject.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.translatorappproject.data.local.database.dao.ChecklistDao
import com.example.translatorappproject.data.local.database.dao.HistoryDao
import com.example.translatorappproject.data.local.database.entity.ChecklistCategoryEntity
import com.example.translatorappproject.data.local.database.entity.ChecklistTaskEntity
import com.example.translatorappproject.data.local.database.entity.HistoryEntity

@Database(
    entities = [
        HistoryEntity::class,
        ChecklistTaskEntity::class,
        ChecklistCategoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun checklistDao(): ChecklistDao

    companion object {
        const val DB_NAME = "translator.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
