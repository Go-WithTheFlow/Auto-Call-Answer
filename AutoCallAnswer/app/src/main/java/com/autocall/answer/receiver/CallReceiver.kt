package com.autocall.answer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.Log
import com.autocall.answer.util.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CallReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "CallReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            return
        }

        val preferenceManager = PreferenceManager(context)
        
        // Check if auto-answer is enabled
        if (!preferenceManager.isAutoAnswerEnabled()) {
            Log.d(TAG, "Auto-answer is disabled, ignoring call")
            return
        }

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        Log.d(TAG, "Phone state changed: $state")

        when (state) {
            TelephonyManager.EXTRA_STATE_RINGING -> {
                Log.d(TAG, "Incoming call detected, attempting to answer")
                
                // Add a small delay before answering
                val answerDelay = preferenceManager.getAnswerDelay().toLong()
                
                CoroutineScope(Dispatchers.Main).launch {
                    delay(answerDelay)
                    answerCall(context)
                }
            }
            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                Log.d(TAG, "Call answered/active")
            }
            TelephonyManager.EXTRA_STATE_IDLE -> {
                Log.d(TAG, "Call ended/idle")
            }
        }
    }

    private fun answerCall(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8.0+ - Use TelecomManager
                val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                
                try {
                    telecomManager.acceptRingingCall()
                    Log.d(TAG, "Call answered using TelecomManager")
                } catch (e: SecurityException) {
                    Log.e(TAG, "SecurityException: Missing ANSWER_PHONE_CALLS permission", e)
                }
            } else {
                // Older Android versions - Use reflection or media button intent
                answerCallLegacy(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to answer call", e)
        }
    }

    @Suppress("DEPRECATION")
    private fun answerCallLegacy(context: Context) {
        try {
            // Method 1: Media button approach
            val mediaButtonIntent = Intent(Intent.ACTION_MEDIA_BUTTON)
            mediaButtonIntent.putExtra(
                Intent.EXTRA_KEY_EVENT,
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_HEADSETHOOK)
            )
            context.sendOrderedBroadcast(mediaButtonIntent, "android.permission.CALL_PRIVILEGED")
            
            Log.d(TAG, "Call answered using legacy method")
        } catch (e: Exception) {
            Log.e(TAG, "Legacy answer method failed", e)
        }
    }
}

