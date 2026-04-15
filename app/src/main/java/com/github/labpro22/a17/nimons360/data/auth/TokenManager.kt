package com.github.labpro22.a17.nimons360.data.auth

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.github.labpro22.a17.nimons360.data.security.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import android.util.Base64
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(context: Context) {
    private val dataStore = context.applicationContext.dataStore
    private val cryptoManager = CryptoManager()
    private val jwtKey = stringPreferencesKey("encrypted_jwt")

    suspend fun saveToken(token: String) {
        val encrypted = cryptoManager.encrypt(token)
        val base64 = Base64.encodeToString(encrypted, Base64.DEFAULT)
        dataStore.edit { it[jwtKey] = base64 }
    }

    val tokenFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[jwtKey]?.let { base64 ->
            try {
                val encrypted = Base64.decode(base64, Base64.DEFAULT)
                cryptoManager.decrypt(encrypted)
            } catch (_: Exception) {
                null // If decryption fails, treat as no token
            }
        }
    }

    fun isTokenValid(token: String?): Boolean {
        if (token.isNullOrBlank()) return false

        return try {
            val parts = token.split(".")
            if (parts.size < 2) return false

            val payload = String(Base64.decode(parts[1], Base64.DEFAULT))
            val jsonObject = JSONObject(payload)

            if (!jsonObject.has("exp")) return true

            val expirationTime = jsonObject.getLong("exp")
            val currentTime = System.currentTimeMillis() / 1000

            currentTime < expirationTime
        } catch (_: Exception) {
            false
        }
    }

    suspend fun clearToken() {
        dataStore.edit { it.remove(jwtKey) }
    }
}