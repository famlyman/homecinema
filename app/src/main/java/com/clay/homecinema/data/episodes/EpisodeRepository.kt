package com.clay.homecinema.data.episodes

import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.data.trakt.TraktClient
import com.clay.homecinema.data.simkl.SimklClient
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class EpisodeRepository(
    private val tokenStore: TokenStore,
    private val traktClient: TraktClient = TraktClient,
    private val simklClient: SimklClient = SimklClient,
    private val scope: CoroutineScope
) {
    private val _episodes = MutableStateFlow<List<Episode>>(emptyList())
    val episodes: StateFlow<List<Episode>> = _episodes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _lastSync = MutableStateFlow<Instant?>(null)
    val lastSync: StateFlow<Instant?> = _lastSync

    init {
        // Observe token changes to trigger refresh
        scope.launch {
            combine(
                tokenStore.traktTokens.distinctUntilChanged(),
                tokenStore.simklTokens.distinctUntilChanged()
            ) { trakt, simkl ->
                trakt != null || simkl != null
            }.distinctUntilChanged()
                .onEach { hasTokens ->
                    if (hasTokens) {
                        refresh()
                    }
                }
                .collect()
        }
    }

    fun refresh() {
        scope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val merged = mergeEpisodes()
                _episodes.value = merged
                _lastSync.value = Clock.System.now()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load episodes"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun mergeEpisodes(): List<Episode> {
        val traktEpisodes = if (TraktClient.isConfigured()) {
            traktClient.fetchCalendar(tokenStore)
        } else emptyList()

        val simklEpisodes = if (SimklClient.isConfigured()) {
            // Try watchlist first, fallback to upcoming
            simklClient.fetchWatchlist(tokenStore)
                .ifEmpty { simklClient.fetchUpcoming(tokenStore) }
        } else emptyList()

        return mergeAndDedupe(traktEpisodes, simklEpisodes)
    }

    private fun mergeAndDedupe(trakt: List<Episode>, simkl: List<Episode>): List<Episode> {
        val merged = mutableMapOf<String, Episode>()

        // Trakt as primary source
        trakt.forEach { ep ->
            merged[ep.mergeKey] = ep
        }

        // Simkl: add if new, or merge additional IDs
        simkl.forEach { ep ->
            val existing = merged[ep.mergeKey]
            if (existing == null) {
                merged[ep.mergeKey] = ep
            } else {
                // Merge IDs - prefer non-null values
                val mergedIds = existing.ids.copy(
                    simkl = ep.ids.simkl ?: existing.ids.simkl,
                    trakt = ep.ids.trakt ?: existing.ids.trakt
                )
                merged[ep.mergeKey] = existing.copy(
                    ids = mergedIds,
                    // Keep Trakt as primary source but mark as having Simkl data too
                    overview = ep.overview ?: existing.overview
                )
            }
        }

        // Sort by air date (soonest first), then by show title
        return merged.values.toList()
            .sortedWith(
                compareBy<Episode> { it.airedAt?.toEpochMilliseconds() ?: Long.MAX_VALUE }
                    .thenBy { it.showTitle }
                    .thenBy { it.season }
                    .thenBy { it.episode }
            )
    }
}