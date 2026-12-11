package com.clay.homecinema.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.TvLazyListScope
import androidx.compose.foundation.lazy.TvLazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeSource
import com.clay.homecinema.ui.cards.EpisodeCard
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun EpisodesRow(
    episodes: List<Episode>,
    isLoading: Boolean,
    error: String?,
    onEpisodeClick: (Episode) -> Unit,
    onConnectTrakt: () -> Unit,
    onConnectSimkl: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    focusRequester: FocusRequester = rememberFocusRequester()
) {
    val context = LocalContext.current
    val hasTrakt = TokenStore.getInstance(context).traktTokens.first() != null
    val hasSimkl = TokenStore.getInstance(context).simklTokens.first() != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row header with connect buttons if needed
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(com.clay.homecinema.R.string.row_episodes),
                fontSize = 24.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )

            if (!hasTrakt || !hasSimkl) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!hasTrakt) {
                        Button(
                            onClick = onConnectTrakt,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(stringResource(com.clay.homecinema.R.string.connect_trakt), fontSize = 14.sp)
                        }
                    }
                    if (!hasSimkl) {
                        Button(onClick = onConnectSimkl) {
                            Text(stringResource(com.clay.homecinema.R.string.connect_simkl), fontSize = 14.sp)
                        }
                    }
                }
            } else if (episodes.isNotEmpty()) {
                Text(
                    text = "${episodes.size} episodes",
                    fontSize = 16.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isLoading) {
            // Loading state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(end = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            }
        } else if (error != null) {
            // Error state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(end = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = error,
                        fontSize = 18.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = stringResource(com.clay.homecinema.R.string.no_episodes),
                        fontSize = 16.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else if (episodes.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(end = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(com.clay.homecinema.R.string.no_episodes),
                        fontSize = 18.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    if (!hasTrakt || !hasSimkl) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!hasTrakt) {
                                Button(onClick = onConnectTrakt) {
                                    Text(stringResource(com.clay.homecinema.R.string.connect_trakt), fontSize = 14.sp)
                                }
                            }
                            if (!hasSimkl) {
                                Button(onClick = onConnectSimkl) {
                                    Text(stringResource(com.clay.homecinema.R.string.connect_simkl), fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Episodes list
            TvLazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .focusRequester(focusRequester)
                    .padding(end = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 0.dp, end = 48.dp)
            ) {
                items(episodes) { episode ->
                    val itemFocusRequester = rememberFocusRequester()
                    EpisodeCard(
                        episode = episode,
                        modifier = Modifier.focusRequester(itemFocusRequester),
                        isFocused = itemFocusRequester.isFocused,
                        onClick = { onEpisodeClick(episode) }
                    )
                }
            }
        }
    }
}