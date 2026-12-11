package com.clay.homecinema.ui.cards

import androidx.compose.foundation.Image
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.placeholder
import coil3.compose.error
import coil3.compose.crossfade
import coil3.request.ImageRequest
import coil3.transform.RoundedCornersTransformation
import com.clay.homecinema.model.Episode
import com.clay.homecinema.model.EpisodeSource
import com.clay.homecinema.ui.theme.AccentColor
import com.clay.homecinema.ui.theme.HomeCinemaTheme
import kotlinx.datetime.format.DateTimeFormatter

@Composable
fun EpisodeCard(
    episode: Episode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFocused: Boolean = false
) {
    val focusedScale = if (isFocused) 1.1f else 1f
    val focusedElevation = if (isFocused) 20.dp else 8.dp
    val posterWidth = 220.dp
    val posterHeight = 330.dp // 2:3 aspect ratio

    Card(
        modifier = modifier
            .width(posterWidth)
            .height(posterHeight + 80.dp) // Extra space for text overlay
            .graphicsLayer {
                scaleX = focusedScale
                scaleY = focusedScale
                translationZ = if (isFocused) 20f else 0f
            }
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        elevation = focusedElevation,
        border = androidx.compose.ui.graphics.BorderStroke(
            width = if (isFocused) 3.dp else 0.dp,
            color = AccentColor()
        ),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Top
        ) {
            // Poster image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(posterHeight)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                val posterUrl = episode.artwork?.posterUrl()
                    ?: "https://via.placeholder.com/220x330/1A1A24/FFFFFF?text=${episode.showTitle.replace(" ", "+")}"

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(posterUrl)
                        .crossfade(true)
                        .transformations(RoundedCornersTransformation(16f))
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .build(),
                    contentDescription = "${episode.showTitle} poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(posterHeight)
                )

                // Source badge (top-right)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(posterHeight)
                        .padding(12.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(
                                color = when (episode.source) {
                                    EpisodeSource.TRAKT -> Color(0xFF00E5FF).copy(alpha = 0.9f)
                                    EpisodeSource.SIMKL -> Color(0xFFFF006E).copy(alpha = 0.9f)
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                    ) {
                        Text(
                            text = when (episode.source) {
                                EpisodeSource.TRAKT -> "TRAKT"
                                EpisodeSource.SIMKL -> "SIMKL"
                            },
                            fontSize = 10.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = Color(0xFF0D0D12),
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Focus ring overlay
                if (isFocused) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(posterHeight)
                            .border(4.dp, AccentColor(), RoundedCornerShape(16.dp))
                    )
                }
            }

            // Episode info overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = episode.showTitle,
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = episode.seasonEpisodeTag,
                        fontSize = 13.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        color = AccentColor()
                    )

                    Text(
                        text = episode.title,
                        fontSize = 13.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                episode.airedAt?.let { aired ->
                    Text(
                        text = "Airs ${DateTimeFormatter.ISO_DATE_TIME.format(aired)}",
                        fontSize = 11.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}