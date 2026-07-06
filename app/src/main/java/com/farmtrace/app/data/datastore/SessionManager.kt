// data/datastore/SessionManager.kt
package com.farmtrace.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("farmtrace_session")

class SessionManager(private val context: Context) {

    companion object {
        val KEY_TOKEN  = stringPreferencesKey("jwt_token")
        val KEY_ROLE   = stringPreferencesKey("user_role")
        val KEY_STATUS = stringPreferencesKey("user_status")
        val KEY_NAME   = stringPreferencesKey("user_name")
        val KEY_EMAIL  = stringPreferencesKey("user_email")
        val KEY_FORCE_CHANGE = booleanPreferencesKey("force_password_change")
        val KEY_NOTIFICATION = booleanPreferencesKey("has_notification")
    }

    // ── Save after login ──────────────────────────────────────────────────────
    // status is nullable: backend's AuthResponse.status is null for CLERK/ADMIN,
    // populated (PENDING/APPROVED/REJECTED) for FARMER. If null, we simply don't
    // write the key — reading it back later correctly returns null via the Flow.
    suspend fun saveSession(
        token: String,
        role: String,
        status: String?,
        forcePasswordChange: Boolean = false,
        hasNotification: Boolean = false
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN]        = token
            prefs[KEY_ROLE]         = role
            if (status != null) {
                prefs[KEY_STATUS] = status
            } else {
                prefs.remove(KEY_STATUS)
            }
            prefs[KEY_FORCE_CHANGE] = forcePasswordChange
            prefs[KEY_NOTIFICATION] = hasNotification
        }
    }

    suspend fun saveUserInfo(name: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NAME]  = name
            prefs[KEY_EMAIL] = email
        }
    }

    suspend fun updateStatus(status: String) {
        context.dataStore.edit { prefs -> prefs[KEY_STATUS] = status }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    // ── Read as Flow ──────────────────────────────────────────────────────────
    val token: Flow<String?>  = context.dataStore.data.map { it[KEY_TOKEN] }
    val role: Flow<String?>   = context.dataStore.data.map { it[KEY_ROLE] }
    val status: Flow<String?> = context.dataStore.data.map { it[KEY_STATUS] }
    val name: Flow<String?>   = context.dataStore.data.map { it[KEY_NAME] }
    val email: Flow<String?>  = context.dataStore.data.map { it[KEY_EMAIL] }
    val forcePasswordChange: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_FORCE_CHANGE] ?: false }
    val hasNotification: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_NOTIFICATION] ?: false }

    val isLoggedIn: Flow<Boolean> =
        context.dataStore.data.map { it[KEY_TOKEN] != null }
}