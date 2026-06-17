package com.example.sleeptight.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sleeptight.SleepTightApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ScreenStateReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val repository = (context.applicationContext as SleepTightApp).repository

        when (intent.action) {

            // Layar mati → mulai tracking tidur
            Intent.ACTION_SCREEN_OFF -> scope.launch {
                val alreadySleeping = repository.isSleeping.first()
                if (!alreadySleeping) {
                    repository.setCurrentSleepStartTime(System.currentTimeMillis())
                    repository.setIsSleeping(true)
                }
            }

            // Layar nyala → cek apakah cukup lama untuk dianggap tidur
            Intent.ACTION_SCREEN_ON -> scope.launch {
                val wasSleeping = repository.isSleeping.first()
                if (!wasSleeping) return@launch

                val sleepStart = repository.currentSleepStartTime.first() ?: run {
                    repository.setIsSleeping(false)
                    return@launch
                }

                val screenOnTime = System.currentTimeMillis()
                val durationMs = screenOnTime - sleepStart
                val minDurationMs = 60 * 60 * 1000L // minimum 1 jam

                if (durationMs < minDurationMs) {
                    // Layar nyala sebentar (notif, ngecek hp, dll) — anggap interupsi kecil.
                    // Jangan reset start time, biarkan tracking lanjut dari waktu tidur awal.
                    // isSleeping tetap true, nanti SCREEN_OFF berikutnya tidak akan override start time.
                    return@launch
                }

                // Durasi cukup → simpan wakeUpTime sementara, tampilkan bubble konfirmasi
                // Sesi belum disimpan ke DB sampai user konfirmasi "Sudah bangun"
                // currentSleepStartTime dibiarkan tetap ada — dipakai ViewModel saat konfirmasi
                repository.setIsSleeping(false)
                repository.setPendingWakeUpTime(screenOnTime)
                repository.setPendingWakeUpConfirmation(true)
            }
        }
    }
}
