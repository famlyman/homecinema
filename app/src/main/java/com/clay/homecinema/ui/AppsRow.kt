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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.TvLazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusRequester.createRefs
import androidx.compose.ui.focus.rememberFocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.data.AppLauncher
import com.clay.homecinema.data.AppConfigStore
import com.clay.homecinema.model.PinnedApp
import com.clay.homecinema.ui.cards.AppCard
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AppsRow(
    apps: List<PinnedApp>,
    onAppClick: (PinnedApp) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    focusRequester: FocusRequester = rememberFocusRequester()
) {
    val context = LocalContext.current
    val visibleApps = apps.filter { it.isVisible }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(com.clay.homecinema.R.string.row_apps),
                fontSize = 24.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${visibleApps.size} apps",
                fontSize = 16.sp,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Horizontal list of apps
        TvLazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .focusRequester(focusRequester),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 0.dp, end = 48.dp)
        ) {
            items(visibleApps) { app ->
                val itemFocusRequester = rememberFocusRequester()
                AppCard(
                    app = app,
                    modifier = Modifier.focusRequester(itemFocusRequester),
                    isFocused = itemFocusRequester.isFocused,
                    onClick = {
                        onAppClick(app)
                    }
                )
            }
        }
    }
}