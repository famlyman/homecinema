package com.clay.homecinema.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.datetime.Instant
import kotlinx.datetime.Clock

// Trakt tokens
private val TRAKT_ACCESS_TOKEN = PreferencesKeys.stringKey("trakt_access_token")
private val TRAKT_REFRESH_TOKEN = PreferencesKeys.stringKey("trakt_refresh_token")
private val TRAKT_EXPIRES_AT = PreferencesKeys.longKey("trakt_expires_at")

// Simkl tokens
private val SIMKL_ACCESS_TOKEN = PreferencesKeys.stringKey("simkl_access_token")
private val SIMKL_REFRESH_TOKEN = PreferencesKeys.stringKey("simkl_refresh_token")
private val SIMKL_EXPIRES_AT = PreferencesKeys.longKey("simkl_expires_at")

data class TokenPair(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Instant? = null
) {
    val isExpired: Boolean
        get() = expiresAt?.let { it <= Clock.System.now() } ?: false
}

class TokenStore private constructor(context: Context) {
    private val dataStore = context.preferencesDataStore("tokens")

    // Trakt
    val traktTokens: Flow<TokenPair?> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs ->
            val access = prefs[TRAKT_ACCESS_TOKEN] ?: return@map null
            val refresh = prefs[TRAKT_REFRESH_TOKEN]
            val expires = prefs[TRAKT_EXPIRES_AT]?.let { Instant.fromEpochMilliseconds(it) }
            TokenPair(access, refresh, expires)
        }

    suspend fun setTraktTokens(pair: TokenPair) {
        dataStore.edit { prefs ->
            prefs[TRAKT_ACCESS_TOKEN] = pair.accessToken
            pair.refreshToken?.let { prefs[TRAKT_REFRESH_TOKEN] = it }
            pair.expiresAt?.let { prefs[TRAKT_EXPIRES_AT] = it.toEpochMilliseconds() }
        }.await()
    }

    suspend fun clearTraktTokens() {
        dataStore.edit { prefs ->
            prefs[TRAKT_ACCESS_TOKEN] = null
            prefs[TRAKT_REFRESH_TOKEN] = null
            prefs[TRAKT_EXPIRES_AT] = null
        }.await()
    }

    // Simkl
    val simklTokens: Flow<TokenPair?> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs ->
            val access = prefs[SIMKL_ACCESS_TOKEN] ?: return@map null
            val refresh = prefs[SIMKL_REFRESH_TOKEN]
            val expires = prefs[SIMKL_EXPIRES_AT]?.let { Instant.fromEpochMilliseconds(it) }
            TokenPair(access, refresh, expires)
        }

    suspend fun setSimklTokens(pair: TokenPair) {
        dataStore.edit { prefs ->
            prefs[SIMKL_ACCESS_TOKEN] = pair.accessToken
            pair.refreshToken?.let { prefs[SIMKL_REFRESH_TOKEN] = it }
            pair.expiresAt?.let { prefs[SIMKL_EXPIRES_AT] = it.toEpochMilliseconds() }
        }.await()
    }

    suspend fun clearSimklTokens() {
        dataStore.edit { prefs ->
            prefs[SIMKL_ACCESS_TOKEN] = null
            prefs[SIMKL_REFRESH_TOKEN] = null
            prefs[SIMKL_EXPIRES_AT] = null
        }.await()
    }

    companion object {
        @Suppress("UNUSED_PARAMETER")
        private var INSTANCE: TokenStore? = null

        fun getInstance(context: Context): TokenStore {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TokenStore(appContext).also { INSTANCE = it }
            }
        }
    }
}