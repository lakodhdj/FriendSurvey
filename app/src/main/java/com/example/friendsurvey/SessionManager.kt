// File path: .../app/src/main/java/com/example/friendsurvey/SessionManager.kt

package com.example.friendsurvey

import android.content.Context
import android.content.SharedPreferences

object SessionManager {
    private const val PREFS_NAME = "FriendSurveyPrefs"
    private const val KEY_USER_ID = "user_id"
    // --- ДОБАВЛЕН НОВЫЙ КЛЮЧ ---
    private const val KEY_USER_USERNAME = "user_username"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // --- ИЗМЕНЕНА ФУНКЦИЯ: ТЕПЕРЬ СОХРАНЯЕМ И ID, И ЛОГИН ---
    fun saveSession(userId: Long, username: String) {
        val editor = prefs?.edit()
        editor?.putLong(KEY_USER_ID, userId)
        editor?.putString(KEY_USER_USERNAME, username)
        editor?.apply()
    }

    fun getUserId(): Long {
        return prefs?.getLong(KEY_USER_ID, -1) ?: -1
    }

    // --- ДОБАВЛЕНА НОВАЯ ФУНКЦИЯ ДЛЯ ПОЛУЧЕНИЯ ЛОГИНА ---
    fun getUsername(): String? {
        return prefs?.getString(KEY_USER_USERNAME, null)
    }

    fun clearSession() {
        val editor = prefs?.edit()
        editor?.clear()
        editor?.apply()
    }
}
