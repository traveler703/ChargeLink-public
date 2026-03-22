package com.example.chargelinkapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_session"
)

data class UserSession(
    val userId: Long,
    val phone: String?,
    val nickname: String?,
    val email: String?
)

@Singleton
class UserSessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore get() = context.userSessionDataStore

    private companion object {
        val KEY_USER_ID = longPreferencesKey("user_id")
        val KEY_PHONE = stringPreferencesKey("phone")
        val KEY_NICKNAME = stringPreferencesKey("nickname")
        val KEY_EMAIL = stringPreferencesKey("email")
    }

    val userSessionFlow: Flow<UserSession?> = dataStore.data.map { prefs ->
        val userId = prefs[KEY_USER_ID]
        if (userId != null) {
            UserSession(
                userId = userId,
                phone = prefs[KEY_PHONE],
                nickname = prefs[KEY_NICKNAME],
                email = prefs[KEY_EMAIL]
            )
        } else {
            null
        }
    }

    suspend fun updateSession(userId: Long, phone: String?, nickname: String?, email: String?) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            if (phone != null) {
                prefs[KEY_PHONE] = phone
            } else {
                prefs.remove(KEY_PHONE)
            }
            if (nickname != null) {
                prefs[KEY_NICKNAME] = nickname
            } else {
                prefs.remove(KEY_NICKNAME)
            }
            if (email != null) {
                prefs[KEY_EMAIL] = email
            } else {
                prefs.remove(KEY_EMAIL)
            }
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    suspend fun getUserId(): Long? {
        return dataStore.data.map { prefs -> prefs[KEY_USER_ID] }.first()
    }

    suspend fun getPhoneNumber(): String? {
        return dataStore.data.map { prefs -> prefs[KEY_PHONE] }.first()
    }
}

