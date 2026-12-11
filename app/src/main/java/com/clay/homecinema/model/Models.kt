package com.clay.homecinema.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

// ==================== Pinned Apps ====================

@Serializable
data class PinnedApp(
    val label: String,
    val packageName: String,
    val isVisible: Boolean = true,
    val order: Int = 0
) {
    companion object {
        val DEFAULT_APPS = listOf(
            PinnedApp("Kodi", "org.xbmc.kodi", order = 0),
            PinnedApp("YouTube", "com.google.android.youtube.tv", order = 1),
            PinnedApp("Netflix", "com.netflix.ninja", order = 2),
            PinnedApp("Prime Video", "com.amazon.amazonvideo.livingroom", order = 3),
            PinnedApp("Stremio", "com.stremio.one", order = 4),
            PinnedApp("Proton VPN", "ch.protonvpn.android", order = 5)
        )
    }
}

// ==================== Episode Models ====================

enum class EpisodeSource { TRAKT, SIMKL }

@Serializable
data class EpisodeIds(
    val trakt: Int? = null,
    val imdb: String? = null,
    val tmdb: Int? = null,
    val tvdb: Int? = null,
    val simkl: Int? = null
) {
    val mergeKey: String
        get() = "${imdb ?: trakt ?: tmdb ?: tvdb ?: simkl}:${season}:${episode}"
        // Note: season/episode not in this class, mergeKey computed in Episode
}

@Serializable
data class Artwork(
    val poster: String? = null,      // TMDB poster path (e.g. "/xYz.jpg")
    val fanart: String? = null,      // TMDB backdrop path
    val thumb: String? = null        // Small thumbnail
) {
    fun posterUrl(size: PosterSize = PosterSize.W342): String? = poster?.let { "https://image.tmdb.org/t/p/${size.code}$it" }
    fun fanartUrl(size: FanartSize = FanartSize.W780): String? = fanart?.let { "https://image.tmdb.org/t/p/${size.code}$it" }
}

enum class PosterSize(val code: String) { W154("w154"), W185("w185"), W342("w342"), W500("w500"), W780("w780"), ORIGINAL("original") }
enum class FanartSize(val code: String) { W300("w300"), W780("w780"), W1280("w1280"), ORIGINAL("original") }

@Serializable
data class Episode(
    val id: String,                    // "trakt:12345:S01E02" or "simkl:67890:S01E02"
    val showTitle: String,
    val season: Int,
    val episode: Int,
    val title: String,
    val airedAt: Instant?,
    val ids: EpisodeIds,
    val artwork: Artwork? = null,
    val source: EpisodeSource,
    val showId: String? = null,        // Trakt/Simkl show ID for deep-linking
    val overview: String? = null
) {
    val displayTitle: String
        get() = "$showTitle — ${String.format("S%02dE%02d", season, episode)}: $title"

    val seasonEpisodeTag: String
        get() = String.format("S%02dE%02d", season, episode)

    val mergeKey: String
        get() = "${ids.imdb ?: ids.tmdb ?: ids.tvdb ?: ids.trakt ?: ids.simkl}:$season:$episode"
}

// ==================== API Response Models (Trakt) ====================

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
    val first_aired: String?,  // ISO8601
    val ids: TraktEpisodeIds
)

@Serializable
data class TraktEpisodeIds(
    val trakt: Int,
    val imdb: String?,
    val tmdb: Int?,
    val tvdb: Int?
)

@Serializable
data class TraktCalendarItem(
    val show: TraktShow,
    val episode: TraktEpisode
)

// ==================== API Response Models (Simkl) ====================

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
    val aired: String?,  // ISO8601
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

@Serializable
data class SimklWatchlistItem(
    val show: SimklShow,
    val episodes: List<SimklEpisode>? = null
)

// ==================== OAuth Models ====================

@Serializable
data class DeviceCodeResponse(
    val device_code: String,
    val user_code: String,
    val verification_url: String,
    val expires_in: Int,
    val interval: Int
)

@Serializable
data class TokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val refresh_token: String?,
    val scope: String?
)

// ==================== Settings Models ====================

enum class AccentVariant(val name: String, val primary: androidx.compose.ui.graphics.Color, val secondary: androidx.compose.ui.graphics.Color, val tertiary: androidx.compose.ui.graphics.Color) {
    CYAN("Electric Cyan", androidx.compose.ui.graphics.Color(0xFF00E5FF), androidx.compose.ui.graphics.Color(0xFF00FF88), androidx.compose.ui.graphics.Color(0xFFFF006E)),
    MAGENTA("Vibrant Magenta", androidx.compose.ui.graphics.Color(0xFFFF006E), androidx.compose.ui.graphics.Color(0xFF00E5FF), androidx.compose.ui.graphics.Color(0xFF00FF88)),
    GREEN("Neon Green", androidx.compose.ui.graphics.Color(0xFF00FF88), androidx.compose.ui.graphics.Color(0xFFFF006E), androidx.compose.ui.graphics.Color(0xFF00E5FF)),
    ORANGE("Sunset Orange", androidx.compose.ui.graphics.Color(0xFFFF8800), androidx.compose.ui.graphics.Color(0xFF00FF88), androidx.compose.ui.graphics.Color(0xFF00E5FF)),
    PURPLE("Electric Purple", androidx.compose.ui.graphics.Color(0xFFAA00FF), androidx.compose.ui.graphics.Color(0xFFFF8800), androidx.compose.ui.graphics.Color(0xFF00FF88))
}

// Legacy alias for settings storage
typealias AccentColor = AccentVariant

data class SyncInterval(val hours: Int, val label: String) {
    companion object {
        val OPTIONS = listOf(
            SyncInterval(4, "4 hours"),
            SyncInterval(12, "12 hours"),
            SyncInterval(24, "24 hours")
        )
    }
}