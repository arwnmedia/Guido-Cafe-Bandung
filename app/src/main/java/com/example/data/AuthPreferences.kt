package com.example.data

import android.content.Context
import android.content.SharedPreferences

data class AuthState(
    val isLoggedIn: Boolean = false,
    val savedUsername: String = "",
    val hasAccount: Boolean = false
)

class AuthPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("guido_auth_prefs", Context.MODE_PRIVATE)

    fun readAuthState(): AuthState {
        val user = prefs.getString(KEY_USER, null)
        val pass = prefs.getString(KEY_PASS, null)
        val session = prefs.getBoolean(KEY_SESSION, false)
        val hasAcc = !user.isNullOrEmpty() && !pass.isNullOrEmpty()
        return AuthState(
            isLoggedIn = session && hasAcc,
            savedUsername = user.orEmpty(),
            hasAccount = hasAcc
        )
    }

    fun getSelectedDate(): String {
        return prefs.getString(KEY_SELECTED_DATE, null) ?: GuidoCalculations.getToday()
    }

    fun setSelectedDate(date: String) {
        prefs.edit().putString(KEY_SELECTED_DATE, date).apply()
    }

    fun attemptLogin(username: String, password: String): LoginResult {
        val u = username.trim()
        val savedUser = prefs.getString(KEY_USER, null)
        val savedPass = prefs.getString(KEY_PASS, null)

        if (savedUser.isNullOrEmpty() || savedPass.isNullOrEmpty()) {
            if (u.length < 3) {
                return LoginResult.Error("Username minimal 3 huruf.")
            }
            if (password.length < 4) {
                return LoginResult.Error("Password minimal 4 karakter.")
            }
            prefs.edit()
                .putString(KEY_USER, u)
                .putString(KEY_PASS, password)
                .putBoolean(KEY_SESSION, true)
                .apply()
            return LoginResult.Success(readAuthState())
        }

        return if (u == savedUser && password == savedPass) {
            prefs.edit().putBoolean(KEY_SESSION, true).apply()
            LoginResult.Success(readAuthState())
        } else {
            LoginResult.Error("Username / password salah. Coba lagi.")
        }
    }

    fun logout(): AuthState {
        prefs.edit().putBoolean(KEY_SESSION, false).apply()
        return readAuthState()
    }

    fun resetLogin(): AuthState {
        prefs.edit()
            .remove(KEY_USER)
            .remove(KEY_PASS)
            .putBoolean(KEY_SESSION, false)
            .apply()
        return readAuthState()
    }

    sealed interface LoginResult {
        data class Success(val state: AuthState) : LoginResult
        data class Error(val message: String) : LoginResult
    }

    companion object {
        private const val KEY_USER = "guido_user"
        private const val KEY_PASS = "guido_pass"
        private const val KEY_SESSION = "guido_session"
        private const val KEY_SELECTED_DATE = "guido_selected_date"
    }
}
