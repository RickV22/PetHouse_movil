package com.pethouse.app.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.pethouse.app.data.models.UserResponse

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("pethouse_session", Context.MODE_PRIVATE)

    private val gson = Gson()

    fun saveSession(user: UserResponse, token: String) {
        prefs.edit()
            .putString("user", gson.toJson(user))
            .putString("access_token", token)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun getToken(): String? = prefs.getString("access_token", null)

    fun getUser(): UserResponse? {
        val userJson = prefs.getString("user", null) ?: return null
        return gson.fromJson(userJson, UserResponse::class.java)
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun getUserId(): Int = getUser()?.id ?: -1

    fun getUserName(): String = getUser()?.name ?: ""

    fun isAdmin(): Boolean = getUser()?.roleId == 1
}