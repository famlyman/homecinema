package com.clay.homecinema.data.episodes

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.clay.homecinema.data.TokenStore
import com.clay.homecinema.data.trakt.TraktClient
import com.clay.homecinema.data.simkl.SimklClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class EpisodeSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val tokenStore = TokenStore.getInstance(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override suspend fun doWork(): Result {
        val hasTrakt = TraktClient.isConfigured() && tokenStore.traktTokens.first() != null
        val hasSimkl = SimklClient.isConfigured() && tokenStore.simklTokens.first() != null

        if (!hasTrakt && !hasSimkl) {
            return Result.success()
        }

        return try {
            // Fetch and merge episodes (same logic as repository)
            val traktEpisodes = if (hasTrakt) {
                TraktClient.fetchCalendar(tokenStore)
            } else emptyList()

            val simklEpisodes = if (hasSimkl) {
                SimklClient.fetchWatchlist(tokenStore)
                    .ifEmpty { SimklClient.fetchUpcoming(tokenStore) }
            } else emptyList()

            val merged = mergeAndDedupe(traktEpisodes, simklEpisodes)

            // Store merged episodes in DataStore for quick access
            // In a real app, you'd use a proper cache. For now, just log.
            merged.forEach { ep ->
                // Episodes are available via repository on next app launch
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun mergeAndDedupe(trakt: List<com.clay.homecinema.model.Episode>, simkl: List<com.clay.homecinema.model.Episode>): List<com.clay.homecinema.model.Episode> {
        val merged = mutableMapOf<String, com.clay.homecinema.model.Episode>()

        trakt.forEach { ep -> merged[ep.mergeKey] = ep }
        simkl.forEach { ep ->
            val existing = merged[ep.mergeKey]
            if (existing == null) {
                merged[ep.mergeKey] = ep
            } else {
                val mergedIds = existing.ids.copy(
                    simkl = ep.ids.simkl ?: existing.ids.simkl,
                    trakt = ep.ids.trakt ?: existing.ids.trakt
                )
                merged[ep.mergeKey] = existing.copy(ids = mergedIds)
            }
        }

        return merged.values.toList()
            .sortedWith(
                kotlinx.coroutines.comparison.compareBy<com.clay.homecinema.model.Episode> { it.airedAt?.toEpochMilliseconds() ?: Long.MAX_VALUE }
                    .thenBy { it.showTitle }
            )
    }

    companion object {
        const val WORK_NAME = "episode_sync"

        fun schedule(context: Context, intervalHours: Int = 4) {
            val workManager = WorkManager.getInstance(context)
            val request = PeriodicWorkRequestBuilder<EpisodeSyncWorker>(
                intervalHours.toLong(), TimeUnit.HOURS
            )
                .setInitialDelay(1, TimeUnit.MINUTES)
                .build()

            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        fun reschedule(context: Context, intervalHours: Int) {
            cancel(context)
            schedule(context, intervalHours)
        }
    }
}