package com.clay.homecinema.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.clay.homecinema.model.Episode

object StremioDeepLink {

    /**
     * Attempt to open an episode in Stremio with fallback chain.
     * Returns true if any intent was successfully launched.
     */
    fun openEpisode(
        context: Context,
        episode: Episode,
        customUriTemplate: String? = null
    ): Boolean {
        val imdb = episode.ids.imdb ?: return false

        val uris = mutableListOf<String>()

        // Custom template from settings (if provided)
        customUriTemplate?.let { uris.add(it.replace("{imdb}", imdb).replace("{season}", episode.season.toString()).replace("{episode}", episode.episode.toString())) }

        // Default fallback chain
        uris.addAll(listOf(
            "stremio://detail/series/$imdb/$imdb:${episode.season}:${episode.episode}",
            "stremio://detail/series/$imdb",
            "stremio://"
        ))

        val pm = context.packageManager
        for (uriString in uris) {
            val uri = Uri.parse(uriString)
            val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.startActivity(intent)
                    return true
                } catch (e: Exception) {
                    // Continue to next fallback
                }
            }
        }
        return false
    }

    /**
     * Open Stremio at show level.
     */
    fun openShow(context: Context, imdbId: String?): Boolean {
        val imdb = imdbId ?: return false
        val uri = Uri.parse("stremio://detail/series/$imdb")
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Launch Stremio app directly.
     */
    fun launchStremio(context: Context): Boolean {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage("com.stremio.one")
        return if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                true
            } catch (e: Exception) {
                false
            }
        } else false
    }
}