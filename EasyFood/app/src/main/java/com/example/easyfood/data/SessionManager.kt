package com.example.easyfood.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Build

class SessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun setLoggedIn(isLoggedIn: Boolean, role: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
            sharedPreferences.edit()
                .putBoolean(KEY_LOGGED_IN, isLoggedIn)
                .putString(KEY_ROLE, role)
                .apply()
        }
    }

    fun isLoggedIn(): Boolean { 
        return sharedPreferences.getBoolean(KEY_LOGGED_IN, false)
    }

    fun getRole(): String? {
        return sharedPreferences.getString(KEY_ROLE, null)
    }

    fun clearSession() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
            sharedPreferences.edit().clear().apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "easyfood_session_prefs"
        private const val KEY_LOGGED_IN = "key_logged_in"
        private const val KEY_ROLE = "key_role"

        const val ROLE_USER = "user"
        const val ROLE_ADMIN = "admin"
    }
}



