package com.example.sleeptight.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sleeptight.service.SleepDetectionService

/**
 * Restarts SleepDetectionService after device reboot so sleep tracking
 * continues without the user having to open the app.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val serviceIntent = Intent(context, SleepDetectionService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
