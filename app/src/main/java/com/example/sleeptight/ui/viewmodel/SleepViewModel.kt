package com.example.sleeptight.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptight.data.local.SleepSession
import com.example.sleeptight.data.repository.SleepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class SleepDashboardState(
    val userName: String = "User",
    val latestBedtime: String = "--:--",
    val latestWakeup: String = "--:--",
    val latestDuration: String = "0h 00m",
    val latestQuality: String = "No Data",
    val recentSessions: List<SleepSessionState> = emptyList()
)

data class SleepSessionState(
    val id: Long,
    val date: String,
    val bedtime: String,
    val wakeUpTime: String,
    val timeRange: String,
    val duration: String,
    val quality: String
)

class SleepViewModel(private val repository: SleepRepository) : ViewModel() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("d MMMM", Locale.getDefault())

    // ── Wake-up bubble state ──────────────────────────────────────────────────
    private val _showWakeUpBubble = MutableStateFlow(false)
    val showWakeUpBubble: StateFlow<Boolean> = _showWakeUpBubble.asStateFlow()

    init {
        observeSleepTransition()
    }

    /**
     * Watches pendingWakeUpConfirmation in DataStore.
     * Set to true by the service when a session is finalized — survives app restarts.
     */
    private fun observeSleepTransition() {
        viewModelScope.launch {
            repository.pendingWakeUpConfirmation.collect { pending ->
                _showWakeUpBubble.value = pending
            }
        }
    }

    /** User confirmed they are awake — save the session and dismiss bubble. */
    fun confirmWakeUp() {
        viewModelScope.launch {
            val sleepStart  = repository.currentSleepStartTime.first()
            val wakeUpTime  = repository.pendingWakeUpTime.first()

            if (sleepStart != null && wakeUpTime != null) {
                val durationMinutes = (wakeUpTime - sleepStart) / (1000L * 60)
                val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(java.util.Date(sleepStart))

                val session = com.example.sleeptight.data.local.SleepSession(
                    date = date,
                    bedtime = sleepStart,
                    wakeUpTime = wakeUpTime,
                    durationMinutes = durationMinutes,
                    quality = repository.calculateQuality(durationMinutes)
                )
                repository.insertSession(session)
            }

            // Bersihkan semua state tidur
            repository.setCurrentSleepStartTime(null)
            repository.setPendingWakeUpTime(null)
            repository.setPendingWakeUpConfirmation(false)
        }
    }

    /** User said they are NOT awake yet — resume sleep tracking. */
    fun dismissWakeUp() {
        viewModelScope.launch {
            // Lanjut tidur: kembalikan isSleeping = true, buang wakeUpTime sementara
            repository.setIsSleeping(true)
            repository.setPendingWakeUpTime(null)
            repository.setPendingWakeUpConfirmation(false)
        }
    }

    val dashboardState: StateFlow<SleepDashboardState> = kotlinx.coroutines.flow.combine(
        repository.allSessions,
        repository.userEmail
    ) { sessions, email ->
        val name = email?.substringBefore("@") ?: "User"

        if (sessions.isEmpty()) {
            SleepDashboardState(
                userName = name,
                latestBedtime = "--:--",
                latestWakeup = "--:--",
                latestDuration = "0h 00m",
                latestQuality = "No Data",
                recentSessions = emptyList()
            )
        } else {
            val latest = sessions.first()
            SleepDashboardState(
                userName = name,
                latestBedtime = timeFormat.format(Date(latest.bedtime)),
                latestWakeup = timeFormat.format(Date(latest.wakeUpTime)),
                latestDuration = formatDuration(latest.durationMinutes),
                latestQuality = latest.quality,
                recentSessions = sessions.map { it.toState() }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SleepDashboardState()
    )

    private fun SleepSession.toState() = SleepSessionState(
        id = id,
        date = dateFormat.format(Date(bedtime)),
        bedtime = timeFormat.format(Date(bedtime)),
        wakeUpTime = timeFormat.format(Date(wakeUpTime)),
        timeRange = "${timeFormat.format(Date(bedtime))} - ${timeFormat.format(Date(wakeUpTime))}",
        duration = formatDuration(durationMinutes),
        quality = quality
    )

    private fun formatDuration(minutes: Long): String {
        val h = minutes / 60
        val m = minutes % 60
        return "${h}h ${m.toString().padStart(2, '0')}m"
    }
}
