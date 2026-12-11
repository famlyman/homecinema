package com.clay.homecinema.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.TvLazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.rememberFocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.data.AppConfigStore
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.data.episodes.EpisodeSyncWorker
import com.clay.homecinema.model.AccentVariant
import com.clay.homecinema.model.PinnedApp
import com.clay.homecinema.model.SyncInterval
import com.clay.homecinema.ui.cards.AppCard
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appConfigStore = AppConfigStore.getInstance(context)
    val tokenStore = TokenStore.getInstance(context)

    val pinnedApps by appConfigStore.pinnedApps.collectAsStateWithLifecycle()
    val accentColorName by appConfigStore.accentColorName.collectAsStateWithLifecycle()
    val syncIntervalHours by appConfigStore.syncIntervalHours.collectAsStateWithLifecycle()
    val rowsVisibility by appConfigStore.rowsVisibility.collectAsStateWithLifecycle()

    val traktTokens by tokenStore.traktTokens.collectAsStateWithLifecycle()
    val simklTokens by tokenStore.simklTokens.collectAsStateWithLifecycle()

    val focusRequester = rememberFocusRequester()
    var selectedSection by remember { mutableStateOf(0) }

    val sections = listOf("accounts", "appearance", "apps", "sync")

    HomeCinemaTheme(accent = AccentVariant.valueOf(accentColorName)) {
        Column(modifier = modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = stringResource(com.clay.homecinema.R.string.settings_title),
                    fontSize = 32.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp),
                color = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
            )

            // Section tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                sections.forEachIndexed { index, section ->
                    val label = when (section) {
                        "accounts" -> "Accounts"
                        "appearance" -> "Appearance"
                        "apps" -> "Apps Row"
                        "sync" -> "Sync"
                        else -> section
                    }
                    val isSelected = selectedSection == index
                    Text(
                        text = label,
                        fontSize = 20.sp,
                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                        color = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .focusRequester(rememberFocusRequester())
                            .onFocusChanged { if (it.isFocused) selectedSection = index }
                    )
                }
            }

            // Section content
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedSection) {
                    0 -> AccountsSection(traktTokens, simklTokens)
                    1 -> AppearanceSection(accentColorName, appConfigStore)
                    2 -> AppsSection(pinnedApps, appConfigStore)
                    3 -> SyncSection(syncIntervalHours, appConfigStore)
                }
            }
        }
    }
}

@Composable
fun AccountsSection(
    traktTokens: com.clay.homecinema.data.TokenPair?,
    simklTokens: com.clay.homecinema.data.TokenPair?
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Trakt
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Trakt.tv", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        Text(
                            text = if (traktTokens != null) "Connected" else "Not connected",
                            fontSize = 14.sp,
                            color = if (traktTokens != null) Color(0xFF00FF88) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (traktTokens != null) {
                        Button(onClick = { /* TODO: disconnect */ }) {
                            Text("Disconnect", fontSize = 14.sp)
                        }
                    } else {
                        Button(onClick = { /* TODO: connect */ }) {
                            Text("Connect", fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Simkl
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Simkl", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                        Text(
                            text = if (simklTokens != null) "Connected" else "Not connected",
                            fontSize = 14.sp,
                            color = if (simklTokens != null) Color(0xFFFF006E) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (simklTokens != null) {
                        Button(onClick = { /* TODO: disconnect */ }) {
                            Text("Disconnect", fontSize = 14.sp)
                        }
                    } else {
                        Button(onClick = { /* TODO: connect */ }) {
                            Text("Connect", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppearanceSection(
    accentColorName: String,
    appConfigStore: AppConfigStore
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Accent Color", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AccentVariant.entries.forEach { color ->
                        val isSelected = color.name == accentColorName
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .border(if (isSelected) 4.dp else 0.dp, androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                .background(color.hex.toColor(), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                .focusRequester(rememberFocusRequester())
                                .onFocusChanged { if (it.isFocused) appConfigStore.setAccentColor(color.name) }
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", modifier = Modifier.padding(16.dp), tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppsSection(
    pinnedApps: List<PinnedApp>,
    appConfigStore: AppConfigStore
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Pinned Apps (drag to reorder, long-press to hide)", fontSize = 18.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

        androidx.compose.foundation.lazy.TvLazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 48.dp)
        ) {
            items(pinnedApps) { app ->
                val itemFocusRequester = androidx.compose.ui.focus.rememberFocusRequester()
                com.clay.homecinema.ui.cards.AppCard(
                    app = app,
                    modifier = Modifier
                        .focusRequester(itemFocusRequester)
                        .onFocusChanged { if (it.isFocused) { /* highlight */ } },
                    isFocused = itemFocusRequester.isFocused,
                    onClick = { /* TODO: reorder/hide UI */ }
                )
            }
        }
    }
}

@Composable
fun SyncSection(
    syncIntervalHours: Int,
    appConfigStore: AppConfigStore
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Auto-sync Interval", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SyncInterval.OPTIONS.forEach { interval ->
                        val isSelected = interval.hours == syncIntervalHours
                        Button(
                            onClick = { appConfigStore.setSyncInterval(interval.hours) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(if (isSelected) 3.dp else 0.dp, androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(interval.label, fontSize = 16.sp)
                        }
                    }
                }

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Manual Refresh", fontSize = 18.sp)
                    Button(onClick = { /* TODO: trigger refresh */ }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Text("Refresh Now", fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Row visibility toggles
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Row Visibility", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                // TODO: Add toggles for each row
            }
        }
    }
}