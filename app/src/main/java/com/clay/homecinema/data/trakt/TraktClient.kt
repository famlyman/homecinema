package com.clay.homecinema.data.trakt

import com.clay.homecinema.BuildConfig
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeIds
import com.clay.homecinema.model.EpisodeSource
import com.clay.homecinema.model.Artwork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor

object TraktClient {
    private const val BASE_URL = "https://api.trakt.tv"
    private const val CLIENT_ID = BuildConfig.TRAKT_CLIENT_ID
    private const val CLIENT_SECRET = BuildConfig.TRAKT_CLIENT_SECRET

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
        .build()

    // ==================== Device Code Auth ====================

    suspend fun requestDeviceCode(): TraktDeviceCodeResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            TraktDeviceCodeRequest.serializer(),
            TraktDeviceCodeRequest(CLIENT_ID)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/device/code")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(TraktDeviceCodeResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class TraktDeviceCodeRequest(val client_id: String)

    suspend fun pollForToken(deviceCode: String): TraktTokenResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            TraktTokenRequest.serializer(),
            TraktTokenRequest(CLIENT_ID, CLIENT_SECRET, deviceCode)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/device/token")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(TraktTokenResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class TraktTokenRequest(
        val client_id: String,
        val client_secret: String,
        val code: String,
        val grant_type: String = "urn:ietf:params:oauth:grant-type:device_code"
    )

    suspend fun refreshAccessToken(refreshToken: String): TraktTokenResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            TraktRefreshRequest.serializer(),
            TraktRefreshRequest(CLIENT_ID, CLIENT_SECRET, refreshToken)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/token")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(TraktTokenResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class TraktRefreshRequest(
        val client_id: String,
        val client_secret: String,
        val refresh_token: String,
        val grant_type: String = "refresh_token",
        val redirect_uri: String = "urn:ietf:wg:oauth:2.0:oob"
    )

    // ==================== API Calls ====================

    private suspend fun authenticatedGet(
        accessToken: String,
        path: String,
        queryParams: Map<String, String> = emptyMap()
    ): String? = withContext(Dispatchers.IO) {
        val url = StringBuilder("$BASE_URL$path")
        if (queryParams.isNotEmpty()) {
            url.append("?")
            url.append(queryParams.entries.joinToString("&") { "${it.key}=${it.value}" })
        }
        val request = Request.Builder()
            .url(url.toString())
            .header("Authorization", "Bearer $accessToken")
            .header("trakt-api-version", "2")
            .header("trakt-api-key", CLIENT_ID)
            .header("Content-Type", "application/json")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) response.body?.string() else null
        }
    }

    /**
     * Fetch calendar (upcoming episodes for shows in user's library) for next N days.
     * This is the "Trakt Calendar" approach - shows what airs soon.
     */
    suspend fun fetchCalendar(
        tokenStore: TokenStore,
        days: Int = 7
    ): List<Episode> = withContext(Dispatchers.IO) {
        val tokens = tokenStore.traktTokens.first() ?: return@withContext emptyList()
        if (tokens.isExpired) {
            refreshIfNeeded(tokenStore) ?: return@withContext emptyList()
        }

        val startDate = Clock.System.now().toString().substring(0, 10) // YYYY-MM-DD
        val response = authenticatedGet(tokens.accessToken, "/calendars/my/shows/$startDate/$days")
        response?.let { parseCalendarResponse(it, tokens.accessToken) } ?: emptyList()
    }

    /**
     * Fetch watched progress - can be used to determine "up next to watch".
     * Returns shows with episode completion status.
     */
    suspend fun fetchWatchedProgress(tokenStore: TokenStore): List<TraktWatchedProgress> = withContext(Dispatchers.IO) {
        val tokens = tokenStore.traktTokens.first() ?: return@withContext emptyList()
        if (tokens.isExpired) {
            refreshIfNeeded(tokenStore) ?: return@withContext emptyList()
        }

        val response = authenticatedGet(tokens.accessToken, "/sync/watched/shows")
        response?.let { json.decodeFromString(TraktWatchedProgress.serializer().listType(), it) } ?: emptyList()
    }

    /**
     * Fetch playback history - most recently watched episodes.
     */
    suspend fun fetchPlaybackHistory(tokenStore: TokenStore, limit: Int = 20): List<TraktCalendarResponse> = withContext(Dispatchers.IO) {
        val tokens = tokenStore.traktTokens.first() ?: return@withContext emptyList()
        if (tokens.isExpired) {
            refreshIfNeeded(tokenStore) ?: return@withContext emptyList()
        }

        val response = authenticatedGet(tokens.accessToken, "/sync/playback/episodes", mapOf("limit" to limit.toString()))
        response?.let { json.decodeFromString(TraktCalendarResponse.serializer().listType(), it) } ?: emptyList()
    }

    private suspend fun refreshIfNeeded(tokenStore: TokenStore): TraktTokenResponse? {
        val tokens = tokenStore.traktTokens.first() ?: return null
        tokens.refreshToken?.let { refresh ->
            val newTokens = refreshAccessToken(refresh)
            newTokens?.let { tokenResponse ->
                val expiresAt = Clock.System.now().plusSeconds(tokenResponse.expires_in.toLong())
                val pair = com.clay.homecinema.data.TokenPair(
                    tokenResponse.access_token,
                    tokenResponse.refresh_token,
                    expiresAt
                )
                tokenStore.setTraktTokens(pair)
            }
            return newTokens
        }
        return null
    }

    private fun parseCalendarResponse(jsonString: String, accessToken: String): List<Episode> {
        val items = json.decodeFromString(TraktCalendarResponse.serializer().listType(), jsonString)
        return items.map { item ->
            val show = item.show
            val ep = item.episode
            Episode(
                id = "trakt:${show.ids.trakt}:S${ep.season}E${ep.number}",
                showTitle = show.title,
                season = ep.season,
                episode = ep.number,
                title = ep.title,
                airedAt = ep.first_aired?.let { Instant.parse(it) } ?: item.first_aired_utc?.let { Instant.parse(it) },
                ids = EpisodeIds(
                    trakt = show.ids.trakt,
                    imdb = show.ids.imdb,
                    tmdb = show.ids.tmdb,
                    tvdb = show.ids.tvdb
                ),
                artwork = null, // Will be enriched via TMDB
                source = EpisodeSource.TRAKT,
                showId = show.ids.trakt.toString(),
                overview = ep.overview
            )
        }
    }

    // ==================== Helpers ====================

    fun isConfigured(): Boolean {
        return CLIENT_ID != "YOUR_TRAKT_CLIENT_ID" && CLIENT_SECRET != "YOUR_TRAKT_CLIENT_SECRET"
    }
}