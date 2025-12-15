package com.autocall.answer.util

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {

    companion object {
        private const val PREF_NAME = "auto_call_answer_prefs"
        private const val KEY_AUTO_ANSWER_ENABLED = "auto_answer_enabled"
        private const val KEY_ANSWER_DELAY = "answer_delay"
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isAutoAnswerEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_AUTO_ANSWER_ENABLED, false)
    }

    fun setAutoAnswerEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_AUTO_ANSWER_ENABLED, enabled).apply()
    }

    fun getAnswerDelay(): Int {
        return sharedPreferences.getInt(KEY_ANSWER_DELAY, 1000) // Default 1 second
    }

    fun setAnswerDelay(delayMs: Int) {
        sharedPreferences.edit().putInt(KEY_ANSWER_DELAY, delayMs).apply()
    }
}

