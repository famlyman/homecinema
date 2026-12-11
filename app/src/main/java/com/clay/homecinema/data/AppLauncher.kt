package com.clay.homecinema.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.clay.homecinema.model.PinnedApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppLauncher {

    /**
     * Launch an app by package name using Leanback intent (for TV apps) with fallback.
     */
    fun launchApp(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        return try {
            // Try Leanback launch intent first (for Android TV apps)
            val leanbackIntent = pm.getLeanbackLaunchIntentForPackage(packageName)
            if (leanbackIntent != null) {
                leanbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(leanbackIntent)
                true
            } else {
                // Fallback: standard launch intent
                val launchIntent = pm.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    true
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Check if an app is installed.
     */
    fun isInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Load the TV banner (320x180) for an app, or fallback to icon.
     * Returns a Compose ImageBitmap.
     */
    suspend fun loadAppBanner(context: Context, packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        return@withContext try {
            // Try to get banner first (TV apps)
            val bannerDrawable: Drawable? = pm.getApplicationBanner(packageName)
            if (bannerDrawable != null) {
                bannerDrawable.toBitmap()
            } else {
                // Fallback: load large icon and scale
                val iconDrawable = pm.getApplicationIcon(packageName)
                iconDrawable.toBitmap()
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Open an episode in Stremio via deep link with fallback chain.
     */
    fun openEpisodeInStremio(
        context: Context,
        imdbId: String?,
        season: Int,
        episode: Int
    ): Boolean {
        val imdb = imdbId ?: return false

        val uris = listOf(
            // Episode-specific deep link (preferred format)
            "stremio://detail/series/$imdb/$imdb:$season:$episode",
            // Show detail fallback
            "stremio://detail/series/$imdb",
            // App launch fallback
            "stremio://"
        )

        val pm = context.packageManager
        for (uriString in uris) {
            val uri = Uri.parse(uriString)
            val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(pm) != null) {
                try {
                    context.startActivity(intent)
                    return true
                } catch (e: Exception) {
                    // Try next URI
                }
            }
        }
        return false
    }

    /**
     * Open Stremio at show level (fallback when episode deep link fails).
     */
    fun openShowInStremio(context: Context, imdbId: String?): Boolean {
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
        return launchApp(context, "com.stremio.one")
    }
}