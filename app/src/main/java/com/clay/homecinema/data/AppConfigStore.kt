package com.clay.homecinema.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.rxjava3.preferencesDataStore
import com.clay.homecinema.model.PinnedApp
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

private val PINNED_APPS_KEY = PreferencesKeys.stringKey("pinned_apps_json")
private val ACCENT_COLOR_KEY = PreferencesKeys.stringKey("accent_color")
private val SYNC_INTERVAL_KEY = PreferencesKeys.intKey("sync_interval_hours")
private val ROWS_VISIBILITY_KEY = PreferencesKeys.stringKey("rows_visibility_json")

private val gson = Json { prettyPrint = true }
private val appListType = kotlinx.serialization.json.jsonArray<PinnedApp>().type

class AppConfigStore private constructor(context: Context) {
    private val dataStore = context.preferencesDataStore("app_config")

    val pinnedApps: Flow<List<PinnedApp>> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs ->
            val json = prefs[PINNED_APPS_KEY] ?: ""
            if (json.isBlank()) {
                PinnedApp.DEFAULT_APPS
            } else {
                try {
                    gson.decodeFromString(appListType, json)
                } catch (e: Exception) {
                    PinnedApp.DEFAULT_APPS
                }
            }
        }

    val accentColorName: Flow<String> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs -> prefs[ACCENT_COLOR_KEY] ?: "CYAN" }

    val syncIntervalHours: Flow<Int> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs -> prefs[SYNC_INTERVAL_KEY] ?: 4 }

    val rowsVisibility: Flow<Map<String, Boolean>> = dataStore.data
        .catch { e -> e.printStackTrace(); emit(emptyPreferences()) }
        .map { prefs ->
            val json = prefs[ROWS_VISIBILITY_KEY] ?: ""
            if (json.isBlank()) {
                mapOf("apps" to true, "episodes" to true)
            } else {
                try {
                    gson.decodeFromString(kotlinx.serialization.json.jsonMap<String, Boolean>().type, json)
                } catch (e: Exception) {
                    mapOf("apps" to true, "episodes" to true)
                }
            }
        }

    suspend fun setPinnedApps(apps: List<PinnedApp>) {
        val json = gson.encodeToString(appListType, apps)
        dataStore.edit { it[PINNED_APPS_KEY] = json }.await()
    }

    suspend fun setAccentColor(name: String) {
        dataStore.edit { it[ACCENT_COLOR_KEY] = name }.await()
    }

    suspend fun setSyncInterval(hours: Int) {
        dataStore.edit { it[SYNC_INTERVAL_KEY] = hours }.await()
    }

    suspend fun setRowVisibility(rowId: String, visible: Boolean) {
        dataStore.updateData { prefs ->
            val json = prefs[ROWS_VISIBILITY_KEY] ?: ""
            val current = if (json.isBlank()) {
                mapOf("apps" to true, "episodes" to true)
            } else {
                try {
                    gson.decodeFromString(kotlinx.serialization.json.jsonMap<String, Boolean>().type, json)
                } catch (e: Exception) {
                    mapOf("apps" to true, "episodes" to true)
                }
            }
            val updated = current + (rowId to visible)
            prefs[ROWS_VISIBILITY_KEY] = gson.encodeToString(kotlinx.serialization.json.jsonMap<String, Boolean>().type, updated)
        }.await()
    }

    suspend fun reorderApps(fromIndex: Int, toIndex: Int) {
        val apps = pinnedApps.first()
        if (fromIndex >= 0 && fromIndex < apps.size && toIndex >= 0 && toIndex < apps.size) {
            val newApps = apps.toMutableList()
            val item = newApps.removeAt(fromIndex)
            newApps.add(toIndex, item)
            // Update order field
            val withOrder = newApps.mapIndexed { index, app ->
                app.copy(order = index)
            }
            setPinnedApps(withOrder)
        }
    }

    suspend fun toggleAppVisibility(packageName: String) {
        val apps = pinnedApps.first()
        val updated = apps.map { app ->
            if (app.packageName == packageName) app.copy(isVisible = !app.isVisible) else app
        }
        setPinnedApps(updated)
    }

    companion object {
        @Suppress("UNUSED_PARAMETER")
        private var INSTANCE: AppConfigStore? = null

        fun getInstance(context: Context): AppConfigStore {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppConfigStore(appContext).also { INSTANCE = it }
            }
        }
    }
}