package com.clay.homecinema.data.trakt

import com.clay.homecinema.model.DeviceCodeResponse
import com.clay.homecinema.model.TokenResponse
import kotlinx.serialization.Serializable

// Device code flow
@Serializable
data class TraktDeviceCodeResponse(
    val device_code: String,
    val user_code: String,
    val verification_url: String,
    val expires_in: Int,
    val interval: Int
) : DeviceCodeResponse

@Serializable
data class TraktTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val refresh_token: String?,
    val scope: String?
) : TokenResponse

// Calendar / Up Next
@Serializable
data class TraktCalendarResponse(
    val show: TraktShow,
    val episode: TraktEpisode,
    val first_aired_utc: String?  // When this episode airs
)

@Serializable
data class TraktShow(
    val title: String,
    val year: Int?,
    val ids: TraktIds
)

@Serializable
data class TraktIds(
    val trakt: Int,
    val slug: String?,
    val imdb: String?,
    val tmdb: Int?,
    val tvdb: Int?
)

@Serializable
data class TraktEpisode(
    val season: Int,
    val number: Int,
    val title: String,
    val overview: String?,
    val first_aired: String?,
    val ids: TraktEpisodeIds
)

@Serializable
data class TraktEpisodeIds(
    val trakt: Int,
    val imdb: String?,
    val tmdb: Int?,
    val tvdb: Int?
)

// Watched progress (for "up next to watch")
@Serializable
data class TraktWatchedProgress(
    val show: TraktShow,
    val seasons: List<TraktWatchedSeason>
)

@Serializable
data class TraktWatchedSeason(
    val number: Int,
    val episodes: List<TraktWatchedEpisode>
)

@Serializable
data class TraktWatchedEpisode(
    val number: Int,
    val completed: Boolean,
    val last_watched_at: String?
)

// Search (for finding show by IMDb)
@Serializable
data class TraktSearchResult(
    val type: String,
    val score: Double,
    val show: TraktShow?
)

// Error
@Serializable
data class TraktError(
    val error: String,
    val error_description: String?,
    val error_code: Int?
)