package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RoutineTaskEntity::class,
        TaskCompletionEntity::class,
        DaySnapshotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RuntunDatabase : RoomDatabase() {
    abstract fun runtunDao(): RuntunDao

    companion object {
        @Volatile
        private var INSTANCE: RuntunDatabase? = null

        fun getInstance(context: Context): RuntunDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RuntunDatabase::class.java,
                    "runtun_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
