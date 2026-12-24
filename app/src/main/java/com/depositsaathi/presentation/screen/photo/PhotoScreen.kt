package com.depositsaathi.presentation.screen.photo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.depositsaathi.R
import com.depositsaathi.presentation.common.display
import com.depositsaathi.presentation.common.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScreen(onDone: () -> Unit, viewModel: PhotoViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val photo = state?.photo
    val title = photo?.let {
        stringResource(R.string.photo_title, stringResource(it.phase.label), stringResource(it.area.label))
    }.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    TextButton(onClick = { confirmDelete = true }, enabled = photo != null) {
                        Text(stringResource(R.string.delete))
                    }
                    TextButton(onClick = onDone) { Text(stringResource(R.string.close)) }
                },
            )
        },
    ) { padding ->
        if (photo == null) return@Scaffold
        Column(Modifier.padding(padding)) {
            AsyncImage(
                model = photo.file,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            Text(stringResource(R.string.photo_taken, photo.takenAt.display()), Modifier.padding(16.dp))
            if (state?.unchanged == false) {
                Text(
                    stringResource(R.string.photo_changed),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.photo_delete_title)) },
            text = { Text(stringResource(R.string.photo_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onDone)
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
