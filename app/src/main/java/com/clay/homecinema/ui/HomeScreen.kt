package com.clay.homecinema.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.TvLazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.rememberFocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.data.AppConfigStore
import com.clay.homecinema.data.AppLauncher
import com.clay.homecinema.data.EpisodeRepository
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.data.episodes.EpisodeSyncWorker
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeSource
import com.clay.homecinema.model.PinnedApp
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onAuthComplete: (EpisodeSource) -> Unit = {}
) {
    val context = LocalContext.current
    val appConfigStore = AppConfigStore.getInstance(context)
    val tokenStore = TokenStore.getInstance(context)

    // Scope for repository and background work
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main) }

    // Repository
    val episodeRepository = remember { EpisodeRepository(tokenStore, scope = scope) }

    // State from DataStore
    val pinnedApps by appConfigStore.pinnedApps.collectAsStateWithLifecycle()
    val accentColorName by appConfigStore.accentColorName.collectAsStateWithLifecycle()
    val rowsVisibility by appConfigStore.rowsVisibility.collectAsStateWithLifecycle()
    val syncIntervalHours by appConfigStore.syncIntervalHours.collectAsStateWithLifecycle()

    // Episode state
    val episodes by episodeRepository.episodes.collectAsStateWithLifecycle()
    val isLoading by episodeRepository.isLoading.collectAsStateWithLifecycle()
    val error by episodeRepository.error.collectAsStateWithLifecycle()

    // Focus requesters for each row
    val appsFocusRequester = rememberFocusRequester()
    val episodesFocusRequester = rememberFocusRequester()

    // Schedule background sync on config change
    LaunchedEffect(syncIntervalHours) {
        EpisodeSyncWorker.schedule(context, syncIntervalHours)
    }

    // Initial load
    LaunchedEffect(Unit) {
        episodeRepository.refresh()
    }

    // Determine accent variant
    val accentVariant = com.clay.homecinema.ui.theme.AccentVariant.valueOf(accentColorName)

    HomeCinemaTheme(accent = accentVariant) {
        Box(modifier = modifier.fillMaxSize()) {
            // Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            )

            // Main content - vertical scrolling list of rows
            TvLazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    top = 48.dp,
                    bottom = 96.dp,
                    start = 0.dp,
                    end = 0.dp
                )
            ) {
                items(rowsVisibility.entries.toList()) { (rowId, visible) ->
                    if (!visible) return@items

                    when (rowId) {
                        "apps" -> {
                            item {
                                AppsRow(
                                    apps = pinnedApps,
                                    focusRequester = appsFocusRequester,
                                    onAppClick = { app ->
                                        if (AppLauncher.isInstalled(context, app.packageName)) {
                                            AppLauncher.launchApp(context, app.packageName)
                                        }
                                    }
                                )
                            }
                        }
                        "episodes" -> {
                            item {
                                EpisodesRow(
                                    episodes = episodes,
                                    isLoading = isLoading,
                                    error = error,
                                    focusRequester = episodesFocusRequester,
                                    onEpisodeClick = { episode ->
                                        val success = com.clay.homecinema.util.StremioDeepLink.openEpisode(context, episode)
                                        if (!success) {
                                            // Could show toast/error
                                        }
                                    },
                                    onConnectTrakt = { onAuthComplete(EpisodeSource.TRAKT) },
                                    onConnectSimkl = { onAuthComplete(EpisodeSource.SIMKL) }
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}