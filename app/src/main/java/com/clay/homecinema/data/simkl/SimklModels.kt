package com.clay.homecinema.data.simkl

import com.clay.homecinema.model.DeviceCodeResponse
import com.clay.homecinema.model.TokenResponse
import kotlinx.serialization.Serializable

// Device code flow
@Serializable
data class SimklDeviceCodeResponse(
    val device_code: String,
    val user_code: String,
    val verification_url: String,
    val expires_in: Int,
    val interval: Int
) : DeviceCodeResponse

@Serializable
data class SimklTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val refresh_token: String?,
    val scope: String?
) : TokenResponse

// Watchlist
@Serializable
data class SimklWatchlistResponse(
    val shows: List<SimklWatchlistShow>
)

@Serializable
data class SimklWatchlistShow(
    val show: SimklShow,
    val episodes: List<SimklEpisode>? = null,
    val last_watched_at: String? = null
)

@Serializable
data class SimklShow(
    val title: String,
    val year: Int?,
    val ids: SimklIds
)

@Serializable
data class SimklIds(
    val simkl: Int,
    val imdb: String?,
    val tmdb: Int?,
    val tvdb: Int?,
    val trakt: Int?
)

@Serializable
data class SimklEpisode(
    val season: Int,
    val episode: Int,
    val title: String,
    val overview: String?,
    val aired: String?,
    val ids: SimklEpisodeIds
)

@Serializable
data class SimklEpisodeIds(
    val simkl: Int,
    val imdb: String?,
    val tmdb: Int?,
    val tvdb: Int?,
    val trakt: Int?
)

// Calendar / Upcoming
@Serializable
data class SimklCalendarResponse(
    val date: String,
    val shows: List<SimklCalendarShow>
)

@Serializable
data class SimklCalendarShow(
    val show: SimklShow,
    val episode: SimklEpisode
)

// Error
@Serializable
data class SimklError(
    val error: String,
    val error_description: String?,
    val error_code: Int?
)