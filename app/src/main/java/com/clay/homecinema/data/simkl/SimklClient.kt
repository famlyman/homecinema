package com.clay.homecinema.data.simkl

import com.clay.homecinema.BuildConfig
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeIds
import com.clay.homecinema.model.EpisodeSource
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

object SimklClient {
    private const val BASE_URL = "https://api.simkl.com"
    private const val CLIENT_ID = BuildConfig.SIMKL_CLIENT_ID
    private const val CLIENT_SECRET = BuildConfig.SIMKL_CLIENT_SECRET

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
        .build()

    // ==================== Device Code Auth ====================

    suspend fun requestDeviceCode(): SimklDeviceCodeResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            SimklDeviceCodeRequest.serializer(),
            SimklDeviceCodeRequest(CLIENT_ID)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/device")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(SimklDeviceCodeResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class SimklDeviceCodeRequest(val client_id: String)

    suspend fun pollForToken(deviceCode: String): SimklTokenResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            SimklTokenRequest.serializer(),
            SimklTokenRequest(CLIENT_ID, CLIENT_SECRET, deviceCode)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/token")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(SimklTokenResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class SimklTokenRequest(
        val client_id: String,
        val client_secret: String,
        val code: String,
        val grant_type: String = "urn:ietf:params:oauth:grant-type:device_code"
    )

    suspend fun refreshAccessToken(refreshToken: String): SimklTokenResponse? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            SimklRefreshRequest.serializer(),
            SimklRefreshRequest(CLIENT_ID, CLIENT_SECRET, refreshToken)
        )
        val request = Request.Builder()
            .url("$BASE_URL/oauth/token")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) {
                response.body?.string()?.let { json.decodeFromString(SimklTokenResponse.serializer(), it) }
            } else {
                null
            }
        }
    }

    @kotlinx.serialization.Serializable
    private data class SimklRefreshRequest(
        val client_id: String,
        val client_secret: String,
        val refresh_token: String,
        val grant_type: String = "refresh_token"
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
            .header("simkl-api-key", CLIENT_ID)
            .header("Content-Type", "application/json")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (response.isSuccessful) response.body?.string() else null
        }
    }

    /**
     * Fetch user's watchlist with episodes.
     * Returns shows the user is tracking.
     */
    suspend fun fetchWatchlist(tokenStore: TokenStore): List<Episode> = withContext(Dispatchers.IO) {
        val tokens = tokenStore.simklTokens.first() ?: return@withContext emptyList()
        if (tokens.isExpired) {
            refreshIfNeeded(tokenStore) ?: return@withContext emptyList()
        }

        val response = authenticatedGet(tokens.accessToken, "/sync/watchlist")
        response?.let { parseWatchlistResponse(it) } ?: emptyList()
    }

    /**
     * Fetch upcoming episodes (calendar) for next N days.
     */
    suspend fun fetchUpcoming(tokenStore: TokenStore, days: Int = 7): List<Episode> = withContext(Dispatchers.IO) {
        val tokens = tokenStore.simklTokens.first() ?: return@withContext emptyList()
        if (tokens.isExpired) {
            refreshIfNeeded(tokenStore) ?: return@withContext emptyList()
        }

        val startDate = Clock.System.now().toString().substring(0, 10)
        val response = authenticatedGet(tokens.accessToken, "/calendar/upcoming", mapOf("start_date" to startDate, "days" to days.toString()))
        response?.let { parseCalendarResponse(it) } ?: emptyList()
    }

    private suspend fun refreshIfNeeded(tokenStore: TokenStore): SimklTokenResponse? {
        val tokens = tokenStore.simklTokens.first() ?: return null
        tokens.refreshToken?.let { refresh ->
            val newTokens = refreshAccessToken(refresh)
            newTokens?.let { tokenResponse ->
                val expiresAt = Clock.System.now().plusSeconds(tokenResponse.expires_in.toLong())
                val pair = com.clay.homecinema.data.TokenPair(
                    tokenResponse.access_token,
                    tokenResponse.refresh_token,
                    expiresAt
                )
                tokenStore.setSimklTokens(pair)
            }
            return newTokens
        }
        return null
    }

    private fun parseWatchlistResponse(jsonString: String): List<Episode> {
        val response = json.decodeFromString(SimklWatchlistResponse.serializer(), jsonString)
        return response.shows.flatMap { item ->
            val show = item.show
            item.episodes?.map { ep ->
                Episode(
                    id = "simkl:${show.ids.simkl}:S${ep.season}E${ep.episode}",
                    showTitle = show.title,
                    season = ep.season,
                    episode = ep.episode,
                    title = ep.title,
                    airedAt = ep.aired?.let { Instant.parse(it) },
                    ids = EpisodeIds(
                        simkl = show.ids.simkl,
                        imdb = show.ids.imdb,
                        tmdb = show.ids.tmdb,
                        tvdb = show.ids.tvdb,
                        trakt = show.ids.trakt
                    ),
                    artwork = null,
                    source = EpisodeSource.SIMKL,
                    showId = show.ids.simkl.toString(),
                    overview = ep.overview
                )
            } ?: emptyList()
        }
    }

    private fun parseCalendarResponse(jsonString: String): List<Episode> {
        val response = json.decodeFromString(SimklCalendarResponse.serializer().listType(), jsonString)
        return response.flatMap { day ->
            day.shows.map { item ->
                val show = item.show
                val ep = item.episode
                Episode(
                    id = "simkl:${show.ids.simkl}:S${ep.season}E${ep.episode}",
                    showTitle = show.title,
                    season = ep.season,
                    episode = ep.episode,
                    title = ep.title,
                    airedAt = ep.aired?.let { Instant.parse(it) },
                    ids = EpisodeIds(
                        simkl = show.ids.simkl,
                        imdb = show.ids.imdb,
                        tmdb = show.ids.tmdb,
                        tvdb = show.ids.tvdb,
                        trakt = show.ids.trakt
                    ),
                    artwork = null,
                    source = EpisodeSource.SIMKL,
                    showId = show.ids.simkl.toString(),
                    overview = ep.overview
                )
            }
        }
    }

    // ==================== Helpers ====================

    fun isConfigured(): Boolean {
        return CLIENT_ID != "YOUR_SIMKL_CLIENT_ID" && CLIENT_SECRET != "YOUR_SIMKL_CLIENT_SECRET"
    }
}