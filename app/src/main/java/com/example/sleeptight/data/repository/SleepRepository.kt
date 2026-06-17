package com.example.sleeptight.data.repository

import com.example.sleeptight.data.local.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class SleepRepository(
    private val dao: SleepDao,
    private val userDao: UserDao,
    private val userPrefs: UserPreferences
) {
    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseDatabase.getInstance()

    private fun sessionsRef(uid: String)    = db.getReference("users/$uid/sleep_sessions")
    private fun userProfileRef(uid: String) = db.getReference("users/$uid/profile")

    // ── Sleep Sessions ────────────────────────────────────────────────────────

    val allSessions: Flow<List<SleepSession>> = dao.getAllSessions()

    suspend fun insertSession(session: SleepSession) {
        dao.insertSession(session)
        val uid = auth.currentUser?.uid ?: return
        val key = sessionsRef(uid).push().key ?: return
        sessionsRef(uid).child(key).setValue(session.toFirebaseMap()).await()
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    suspend fun registerUser(user: User) {
        val result = auth.createUserWithEmailAndPassword(user.email, user.password).await()
        val uid = result.user?.uid ?: return
        userProfileRef(uid).setValue(mapOf("email" to user.email)).await()
        userDao.insertUser(user)
    }

    suspend fun loginWithFirebase(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)

    suspend fun setLoggedIn(isLoggedIn: Boolean, email: String? = null) {
        userPrefs.setLoggedIn(isLoggedIn, email)
    }

    fun signOut() { auth.signOut() }

    // ── Sleep state (DataStore) ───────────────────────────────────────────────

    val isLoggedIn: Flow<Boolean>  = userPrefs.isLoggedIn
    val userEmail: Flow<String?>   = userPrefs.userEmail
    val isSleeping: Flow<Boolean>  = userPrefs.isSleeping
    val currentSleepStartTime: Flow<Long?> = userPrefs.currentSleepStartTime
    val pendingWakeUpConfirmation: Flow<Boolean> = userPrefs.pendingWakeUpConfirmation
    val pendingWakeUpTime: Flow<Long?> = userPrefs.pendingWakeUpTime

    suspend fun setIsSleeping(value: Boolean)            = userPrefs.setIsSleeping(value)
    suspend fun setCurrentSleepStartTime(time: Long?)    = userPrefs.setCurrentSleepStartTime(time)
    suspend fun setPendingWakeUpConfirmation(v: Boolean)  = userPrefs.setPendingWakeUpConfirmation(v)
    suspend fun setPendingWakeUpTime(time: Long?)         = userPrefs.setPendingWakeUpTime(time)
    suspend fun clearSession()                           = userPrefs.clearSession()

    // ── Quality helper ────────────────────────────────────────────────────────

    fun calculateQuality(durationMinutes: Long): String = when {
        durationMinutes < 360  -> "Poor"      // < 6 jam
        durationMinutes <= 480 -> "Good"      // 6–8 jam
        else                   -> "Excellent" // > 8 jam
    }

    // ── Firebase map helper ───────────────────────────────────────────────────

    private fun SleepSession.toFirebaseMap(): Map<String, Any> = mapOf(
        "date"            to date,
        "bedtime"         to bedtime,
        "wakeUpTime"      to wakeUpTime,
        "durationMinutes" to durationMinutes,
        "quality"         to quality
    )
}
