package com.example.sleeptight

import android.app.Application
import com.example.sleeptight.data.local.SleepDatabase
import com.example.sleeptight.data.local.UserPreferences
import com.example.sleeptight.data.repository.SleepRepository

class SleepTightApp : Application() {

    lateinit var repository: SleepRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = SleepDatabase.getDatabase(this)
        val userPrefs = UserPreferences(this)
        repository = SleepRepository(database.dao, database.userDao, userPrefs)
    }
}
