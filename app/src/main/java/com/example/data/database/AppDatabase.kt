package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.HistoryEntry
import com.example.data.model.PlannerEvent
import com.example.data.model.UserProfile
import com.example.data.model.Workspace
import com.example.data.model.WorkspaceDocument

@Database(
    entities = [
        HistoryEntry::class,
        PlannerEvent::class,
        UserProfile::class,
        Workspace::class,
        WorkspaceDocument::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun plannerDao(): PlannerDao
    abstract fun userDao(): UserDao
    abstract fun workspaceDao(): WorkspaceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "relasc_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
