package com.example.sleeptight.data.local

import android.content.Context
import androidx.room.*

@Database(entities = [SleepSession::class, User::class], version = 4, exportSchema = false)
abstract class SleepDatabase : RoomDatabase() {
    abstract val dao: SleepDao
    abstract val userDao: UserDao

    companion object {
        @Volatile
        private var INSTANCE: SleepDatabase? = null

        fun getDatabase(context: Context): SleepDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SleepDatabase::class.java,
                    "sleep_tight_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
