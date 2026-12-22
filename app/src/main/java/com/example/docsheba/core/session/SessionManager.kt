package com.example.docsheba.core.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "doc_sheba_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveSession(token: String, userId: String, email: String, name: String, role: String) {
        prefs.edit()
            .putString("token", token)
            .putString("user_id", userId)
            .putString("email", email)
            .putString("name", name)
            .putString("role", role.trim().lowercase())
            .apply()
    }

    fun getToken(): String? = prefs.getString("token", null)
    fun getUserId(): String? = prefs.getString("user_id", null)
    fun getEmail(): String? = prefs.getString("email", null)
    fun getName(): String? = prefs.getString("name", null)
    fun getRole(): String = prefs.getString("role", "guest") ?: "guest"
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun setLanguage(lang: String) = prefs.edit().putString("lang", lang).apply()
    fun getLanguage(): String = prefs.getString("lang", "en") ?: "en"

    fun clearSession() {
        val lang = getLanguage()
        prefs.edit().clear().putString("lang", lang).apply()
    }
}