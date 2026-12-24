package com.depositsaathi.presentation.screen.camera

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.depositsaathi.R
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase
import com.depositsaathi.presentation.common.label
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(onDone: () -> Unit, viewModel: CameraViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    fun isGranted() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

    var granted by remember { mutableStateOf(isGranted()) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) request.launch(Manifest.permission.CAMERA) }
    // The user may have allowed it in the phone settings and come back.
    LifecycleResumeEffect(Unit) {
        granted = isGranted()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.phase == PhotoPhase.MOVE_IN) R.string.take_move_in else R.string.take_move_out,
                        ),
                    )
                },
                actions = { TextButton(onClick = onDone) { Text(stringResource(R.string.camera_done)) } },
            )
        },
    ) { padding ->
        if (granted) {
            Camera(state, viewModel::selectArea, viewModel::take, Modifier.padding(padding))
        } else {
            PermissionNeeded(
                onAllow = { request.launch(Manifest.permission.CAMERA) },
                onSettings = {
                    val uri = "package:${context.packageName}".toUri()
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
                },
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun Camera(
    state: CameraState,
    onArea: (PhotoArea) -> Unit,
    onTake: (suspend (File) -> Unit) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            // About 3 megapixels: enough to see damage, small enough to upload on mobile data.
            imageCaptureResolutionSelector = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(Size(2048, 1536), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
                ).build()
        }
    }
    DisposableEffect(lifecycleOwner) {
        controller.bindToLifecycle(lifecycleOwner)
        onDispose { controller.unbind() }
    }

    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PhotoArea.entries.forEach { area ->
                FilterChip(
                    selected = area == state.area,
                    onClick = { onArea(area) },
                    label = { Text(stringResource(area.label)) },
                )
            }
        }
        AndroidView(
            factory = { PreviewView(it).apply { this.controller = controller } },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        val count = state.counts[state.area] ?: 0
        Text(pluralStringResource(R.plurals.camera_count, count, count), Modifier.padding(top = 8.dp))
        if (state.failed) {
            Text(
                stringResource(R.string.camera_failed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        Button(
            onClick = { onTake { file -> controller.capture(file) } },
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) { Text(stringResource(R.string.camera_shutter)) }
    }
}

@Composable
private fun PermissionNeeded(onAllow: () -> Unit, onSettings: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.camera_permission), textAlign = TextAlign.Center)
        Button(onClick = onAllow) { Text(stringResource(R.string.camera_allow)) }
        // After two refusals Android stops asking, so the settings page is the only way left.
        TextButton(onClick = onSettings) { Text(stringResource(R.string.open_settings)) }
    }
}

private suspend fun LifecycleCameraController.capture(file: File) = suspendCancellableCoroutine { continuation ->
    takePicture(
        ImageCapture.OutputFileOptions.Builder(file).build(),
        { it.run() },
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(results: ImageCapture.OutputFileResults) = continuation.resume(Unit)
            override fun onError(exception: ImageCaptureException) = continuation.resumeWithException(exception)
        },
    )
}
