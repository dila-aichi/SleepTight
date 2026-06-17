package com.example.sleeptight.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferences(private val context: Context) {

    private val IS_LOGGED_IN                = booleanPreferencesKey("is_logged_in")
    private val USER_EMAIL                  = stringPreferencesKey("user_email")
    private val IS_SLEEPING                 = booleanPreferencesKey("is_sleeping")
    private val CURRENT_SLEEP_START_TIME    = longPreferencesKey("current_sleep_start_time")
    private val PENDING_WAKEUP_CONFIRMATION = booleanPreferencesKey("pending_wakeup_confirmation")
    private val PENDING_WAKEUP_TIME         = longPreferencesKey("pending_wakeup_time")

    val isLoggedIn: Flow<Boolean>  = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val userEmail: Flow<String?>   = context.dataStore.data.map { it[USER_EMAIL] }
    val isSleeping: Flow<Boolean>  = context.dataStore.data.map { it[IS_SLEEPING] ?: false }
    val currentSleepStartTime: Flow<Long?> = context.dataStore.data.map { it[CURRENT_SLEEP_START_TIME] }
    val pendingWakeUpConfirmation: Flow<Boolean> = context.dataStore.data.map { it[PENDING_WAKEUP_CONFIRMATION] ?: false }
    val pendingWakeUpTime: Flow<Long?> = context.dataStore.data.map { it[PENDING_WAKEUP_TIME] }

    suspend fun setLoggedIn(isLoggedIn: Boolean, email: String? = null) {
        context.dataStore.edit {
            it[IS_LOGGED_IN] = isLoggedIn
            if (email != null) it[USER_EMAIL] = email
        }
    }

    suspend fun setIsSleeping(isSleeping: Boolean) {
        context.dataStore.edit { it[IS_SLEEPING] = isSleeping }
    }

    suspend fun setCurrentSleepStartTime(time: Long?) {
        context.dataStore.edit {
            if (time != null) it[CURRENT_SLEEP_START_TIME] = time
            else it.remove(CURRENT_SLEEP_START_TIME)
        }
    }

    suspend fun setPendingWakeUpConfirmation(pending: Boolean) {
        context.dataStore.edit { it[PENDING_WAKEUP_CONFIRMATION] = pending }
    }

    suspend fun setPendingWakeUpTime(time: Long?) {
        context.dataStore.edit {
            if (time != null) it[PENDING_WAKEUP_TIME] = time
            else it.remove(PENDING_WAKEUP_TIME)
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(IS_LOGGED_IN)
            it.remove(USER_EMAIL)
            it.remove(IS_SLEEPING)
            it.remove(CURRENT_SLEEP_START_TIME)
            it.remove(PENDING_WAKEUP_CONFIRMATION)
            it.remove(PENDING_WAKEUP_TIME)
        }
    }
}
