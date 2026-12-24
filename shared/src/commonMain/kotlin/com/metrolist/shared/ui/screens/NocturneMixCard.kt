/*
 * Nocturne Android interface
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.artist_play_all
import com.metrolist.shared.generated.resources.song_count
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NocturneMixCard(
    title: String,
    songs: List<SongItem>,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val covers =
        remember(songs) {
            songs.asSequence().mapNotNull { it.previewThumbnailUrl }.distinct().take(3).toList()
        }
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = onPlay,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.22f)),
        color = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
    ) {
        Row(
            modifier =
                Modifier
                    .background(Brush.horizontalGradient(listOf(scheme.primaryContainer, scheme.surfaceContainer)))
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (covers.isNotEmpty()) {
                Box(Modifier.size(80.dp, 72.dp), contentAlignment = Alignment.CenterStart) {
                    for (index in covers.indices.reversed()) {
                        AsyncImage(
                            model = covers[index],
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .offset(x = (index * 8).dp)
                                    .rotate((index * 8 - 5).toFloat())
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(scheme.surfaceContainerHigh),
                        )
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(Res.plurals.song_count, songs.size, songs.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = MetrolistIcons.Rounded.PlayArrow,
                contentDescription = stringResource(Res.string.artist_play_all),
                tint = scheme.onPrimary,
                modifier = Modifier.size(48.dp).background(scheme.primary, CircleShape).padding(10.dp),
            )
        }
    }
}
