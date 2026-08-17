package com.example.translatorappproject.presentation.feature.cameratranslator.components

import android.net.Uri
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.translatorappproject.presentation.feature.cameratranslator.helper.CameraXController
import kotlinx.coroutines.launch

@Composable
fun CameraPreviewView(
    isFlashOn: Boolean,
    triggerCapture: Boolean,
    onPhotoTaken: (Uri) -> Unit,
    onCaptureFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember { CameraXController(context.applicationContext) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val scope = rememberCoroutineScope()

    // rebind khi flash thay đổi, CameraX rebuild ImageCapture
    LaunchedEffect(isFlashOn) {
        runCatching { controller.bind(lifecycleOwner, previewView, isFlashOn) }
            .onFailure { onCaptureFailed() }
    }

    // trigger capture khi flip sang true
    LaunchedEffect(triggerCapture) {
        if (triggerCapture) {
            scope.launch {
                runCatching { controller.takePicture() }
                    .onSuccess { uri -> onPhotoTaken(uri) }
                    .onFailure { onCaptureFailed() }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { controller.shutdown() }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
