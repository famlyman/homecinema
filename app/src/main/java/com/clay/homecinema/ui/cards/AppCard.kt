package com.clay.homecinema.ui.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.data.AppLauncher
import com.clay.homecinema.model.PinnedApp
import com.clay.homecinema.ui.theme.AccentColor
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AppCard(
    app: PinnedApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFocused: Boolean = false
) {
    val context = LocalContext.current
    var bannerBitmap by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<ImageBitmap?>(null) }
    var isInstalled by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

    // Load banner on first composition
    LaunchedEffect(app.packageName) {
        val installed = AppLauncher.isInstalled(context, app.packageName)
        isInstalled = installed
        if (installed) {
            val bitmap = kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    AppLauncher.loadAppBanner(context, app.packageName)
                }
            }
            bannerBitmap = bitmap
        }
    }

    val focusedScale = if (isFocused) 1.08f else 1f
    val focusedElevation = if (isFocused) 16.dp else 4.dp
    val borderColor = if (isFocused) AccentColor() else Color.Transparent
    val alpha = if (isInstalled) 1f else 0.5f

    Card(
        modifier = modifier
            .width(280.dp)
            .height(180.dp)
            .graphicsLayer {
                scaleX = focusedScale
                scaleY = focusedScale
            }
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        elevation = focusedElevation,
        border = androidx.compose.ui.graphics.BorderStroke(2.dp, borderColor),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        ),
        onClick = if (isInstalled) onClick else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            // Banner background
            if (bannerBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bannerBitmap!!,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            } else {
                // Placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            )
                        )
                    )
            )

            // App label at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = app.label,
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.Ellipsis
                )
                if (!isInstalled) {
                    Text(
                        text = stringResource(com.clay.homecinema.R.string.app_not_installed, app.label),
                        fontSize = 14.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Focus indicator ring
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .border(4.dp, AccentColor(), RoundedCornerShape(12.dp))
                )
            }
        }
    }
}