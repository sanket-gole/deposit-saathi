package com.depositsaathi.presentation.screen.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.depositsaathi.R
import com.depositsaathi.domain.model.Photo
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase
import com.depositsaathi.presentation.common.display
import com.depositsaathi.presentation.common.label

/** Move-in photos on the left, move-out photos on the right, grouped by area. */
@Composable
fun PhotoSection(photos: List<Photo>, onTakePhotos: (PhotoPhase) -> Unit, onOpenPhoto: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.photos_title), style = MaterialTheme.typography.titleLarge)
        if (photos.isEmpty()) Text(stringResource(R.string.photos_empty))
        Button(onClick = { onTakePhotos(PhotoPhase.MOVE_IN) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.take_move_in))
        }
        OutlinedButton(onClick = { onTakePhotos(PhotoPhase.MOVE_OUT) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.take_move_out))
        }
        PhotoArea.entries.forEach { area ->
            val inArea = photos.filter { it.area == area }
            if (inArea.isNotEmpty()) {
                Text(stringResource(area.label), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhotoPhase.entries.forEach { phase ->
                        PhotoColumn(phase, inArea.filter { it.phase == phase }, onOpenPhoto, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoColumn(phase: PhotoPhase, photos: List<Photo>, onOpenPhoto: (String) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(phase.label), style = MaterialTheme.typography.labelLarge)
        if (photos.isEmpty()) {
            Text(stringResource(R.string.photos_missing), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        photos.forEach { photo ->
            AsyncImage(
                model = photo.file,
                contentDescription = stringResource(
                    R.string.photo_description,
                    stringResource(phase.label), stringResource(photo.area.label), photo.takenAt.display(),
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenPhoto(photo.id) },
            )
            Text(photo.takenAt.display(), style = MaterialTheme.typography.bodySmall)
        }
    }
}
