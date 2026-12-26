package com.example.docsheba.core.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.firebase.auth.FirebaseAuth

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

    fun getToken(): String? {
        val cachedToken = prefs.getString("token", null)
        val firebaseToken = FirebaseAuth.getInstance().currentUser?.uid
        return cachedToken ?: firebaseToken
    }

    fun getUserId(): String? {
        val cachedUid = prefs.getString("user_id", null)
        val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid
        return firebaseUid ?: cachedUid
    }

    fun getEmail(): String? {
        val cachedEmail = prefs.getString("email", null)
        val firebaseEmail = FirebaseAuth.getInstance().currentUser?.email
        return firebaseEmail ?: cachedEmail
    }

    fun getName(): String? = prefs.getString("name", null)
    fun getRole(): String = prefs.getString("role", "guest") ?: "guest"
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank() || FirebaseAuth.getInstance().currentUser != null

    fun setLanguage(lang: String) = prefs.edit().putString("lang", lang).apply()
    fun getLanguage(): String = prefs.getString("lang", "en") ?: "en"

    fun clearSession() {
        val lang = getLanguage()
        try {
            FirebaseAuth.getInstance().signOut()
        } catch (_: Exception) {}
        prefs.edit().clear().putString("lang", lang).apply()
    }
}