package com.github.labpro22.a17.nimons360.data.auth

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.github.labpro22.a17.nimons360.data.security.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import android.util.Base64
import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import org.json.JSONObject

data class UserSession(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val token: String = ""
)

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

object TokenManager {
    private lateinit var dataStore: DataStore<Preferences>
    private val cryptoManager = CryptoManager()
    private val jwtKey = stringPreferencesKey("encrypted_jwt")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userEmailKey = stringPreferencesKey("user_email")

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var _sessionFlow: StateFlow<UserSession>

    fun init(context: Context) {
        dataStore = context.applicationContext.dataStore

        _sessionFlow = dataStore.data.map { prefs ->
            UserSession(
                id = prefs[userIdKey]?.toInt() ?: 0,
                name = prefs[userNameKey] ?: "",
                email = prefs[userEmailKey] ?: "",
                token = decryptToken(prefs[jwtKey])
            )}.distinctUntilChanged()
            .stateIn(
                scope = scope,
                started = SharingStarted.Eagerly,
                initialValue = UserSession()
            )
    }

    val sessionFlow: StateFlow<UserSession>
        get() = _sessionFlow

    val tokenFlow: Flow<String>
        get() = sessionFlow.map { it.token }.distinctUntilChanged()

    suspend fun saveUserSession(id: Int, name: String, email: String, rawToken: String) {
        val encrypted = cryptoManager.encrypt(rawToken)
        val base64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)

        dataStore.edit { prefs ->
            prefs[jwtKey] = base64
            prefs[userIdKey] = id.toString()
            prefs[userNameKey] = name
            prefs[userEmailKey] = email
        }
    }

    suspend fun saveUserInfo(id: Int, name: String, email: String) {
        dataStore.edit { prefs ->
            prefs[userIdKey] = id.toString()
            prefs[userNameKey] = name
            prefs[userEmailKey] = email
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }   // Clear everything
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

    private fun decryptToken(base64: String?): String {
        if (base64 == null) return ""
        return try {
            val encrypted = Base64.decode(base64, Base64.NO_WRAP)
            cryptoManager.decrypt(encrypted)
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Extract email from payload JWT manually.
     */
    fun getEmailFromToken(token: String?): String? {
        if (token.isNullOrBlank()) return null
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null

            val payload = String(Base64.decode(parts[1], Base64.DEFAULT))
            val jsonObject = JSONObject(payload)
            jsonObject.getString("email")
        } catch (_: Exception) {
            null
        }
    }
}