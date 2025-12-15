package com.autocall.answer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.autocall.answer.service.CallAnswerService
import com.autocall.answer.util.PreferenceManager

class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        Log.d(TAG, "Boot completed, checking if auto-answer service should start")

        val preferenceManager = PreferenceManager(context)
        
        if (preferenceManager.isAutoAnswerEnabled()) {
            Log.d(TAG, "Auto-answer was enabled, starting service")
            startCallAnswerService(context)
        } else {
            Log.d(TAG, "Auto-answer was disabled, not starting service")
        }
    }

    private fun startCallAnswerService(context: Context) {
        val serviceIntent = Intent(context, CallAnswerService::class.java)
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            Log.d(TAG, "Service started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start service", e)
        }
    }
}

