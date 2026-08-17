package com.example.translatorappproject.presentation.feature.cameratranslator

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.translatorappproject.R
import com.example.translatorappproject.data.source.LanguageData
import com.example.translatorappproject.presentation.components.ChooseLanguageBottomSheet
import com.example.translatorappproject.presentation.feature.cameratranslator.components.CameraPreviewView
import com.example.translatorappproject.presentation.theme.TranslatorBgUnselected
import com.example.translatorappproject.presentation.theme.TranslatorPrimary
import com.example.translatorappproject.utils.manager.rememberCameraPermissionRequester
import com.example.translatorappproject.utils.toast.LocalToastController
import com.example.translatorappproject.utils.toast.ToastVariant
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun CameraTranslatorScreen(
    onNavigateToPreview: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraTranslatorViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toastController = LocalToastController.current

    val cameraPermission = rememberCameraPermissionRequester(
        onGranted = { viewModel.handleEvent(CameraTranslatorContract.Event.OnPermissionResult(true)) },
        onDenied = { viewModel.handleEvent(CameraTranslatorContract.Event.OnPermissionResult(false)) }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.handleEvent(CameraTranslatorContract.Event.OnGalleryImagePicked(uri))
        }
    }

    LaunchedEffect(Unit) {
        cameraPermission.request()
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is CameraTranslatorContract.Effect.NavigateToPreview -> {
                    onNavigateToPreview(effect.imageUri)
                }

                is CameraTranslatorContract.Effect.ShowError -> {
                    toastController.showToast(effect.message, ToastVariant.FAILURE)
                }

                is CameraTranslatorContract.Effect.RequestCameraPermission -> {
                    cameraPermission.request()
                }

                is CameraTranslatorContract.Effect.OpenGallery -> {
                    galleryLauncher.launch("image/*")
                }

                is CameraTranslatorContract.Effect.NavigateBack -> onBack()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (state.hasCameraPermission) {
            CameraPreviewView(
                isFlashOn = state.isFlashOn,
                triggerCapture = state.isCapturing,
                onPhotoTaken = { uri ->
                    viewModel.handleEvent(CameraTranslatorContract.Event.OnPhotoTaken(uri))
                },
                onCaptureFailed = {
                    viewModel.handleEvent(CameraTranslatorContract.Event.OnCaptureFailed)
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.library_camera_permission_required),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            TargetLanguageChip(
                label = state.targetLanguage.displayName,
                onClick = {
                    viewModel.handleEvent(CameraTranslatorContract.Event.OnChooseTargetLanguage)
                }
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = {
                    viewModel.handleEvent(CameraTranslatorContract.Event.OnPickFromGallery)
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_gallery),
                    contentDescription = stringResource(R.string.action_open_gallery),
                    tint = Color.White
                )
            }

            IconButton(
                onClick = {
                    if (state.hasCameraPermission) {
                        viewModel.handleEvent(CameraTranslatorContract.Event.OnCaptureClick)
                    } else {
                        viewModel.handleEvent(
                            CameraTranslatorContract.Event.OnPermissionResult(false)
                        )
                    }
                },
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_capture),
                    contentDescription = stringResource(R.string.action_capture),
                    tint = TranslatorPrimary
                )
            }

            IconButton(
                onClick = {
                    viewModel.handleEvent(CameraTranslatorContract.Event.OnToggleFlash)
                }
            ) {
                Icon(
                    painter = painterResource(
                        if (state.isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off
                    ),
                    contentDescription = stringResource(R.string.action_flash),
                    tint = Color.White
                )
            }
        }
    }

    if (state.showLanguagePicker) {
        ChooseLanguageBottomSheet(
            languages = LanguageData.LANGUAGE_LIST,
            selectedLanguage = state.targetLanguage,
            onSelect = { language ->
                viewModel.handleEvent(
                    CameraTranslatorContract.Event.OnLanguageSelected(language)
                )
            },
            onDismiss = {
                viewModel.handleEvent(CameraTranslatorContract.Event.OnDismissLanguagePicker)
            }
        )
    }
}

@Composable
private fun TargetLanguageChip(
    label: String,
    onClick: () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        color = TranslatorBgUnselected.copy(alpha = 0.9f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = TranslatorPrimary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CameraTranslatorPreviewContent(
    state: CameraTranslatorContract.State,
    onEvent: (CameraTranslatorContract.Event) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (state.hasCameraPermission) {
            // CameraPreviewView is not renderable in preview — show placeholder
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Camera Preview",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.library_camera_permission_required),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            TargetLanguageChip(
                label = state.targetLanguage.displayName,
                onClick = { onEvent(CameraTranslatorContract.Event.OnChooseTargetLanguage) }
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { onEvent(CameraTranslatorContract.Event.OnPickFromGallery) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_gallery),
                    contentDescription = stringResource(R.string.action_open_gallery),
                    tint = Color.White
                )
            }

            IconButton(
                onClick = { onEvent(CameraTranslatorContract.Event.OnCaptureClick) },
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_capture),
                    contentDescription = stringResource(R.string.action_capture),
                    tint = TranslatorPrimary
                )
            }

            IconButton(onClick = { onEvent(CameraTranslatorContract.Event.OnToggleFlash) }) {
                Icon(
                    painter = painterResource(
                        if (state.isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off
                    ),
                    contentDescription = stringResource(R.string.action_flash),
                    tint = Color.White
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true, name = "Camera - No Permission")
@Composable
private fun CameraNoPermissionPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        CameraTranslatorPreviewContent(
            state = CameraTranslatorContract.State(
                hasCameraPermission = false,
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                )
            )
        )
    }
}


@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Camera - Ready (Flash On)"
)
@Composable
private fun CameraWithPermissionFlashOnPreview() {
    com.example.translatorappproject.presentation.theme.AppTheme {
        CameraTranslatorPreviewContent(
            state = CameraTranslatorContract.State(
                hasCameraPermission = true,
                isFlashOn = true,
                targetLanguage = com.example.translatorappproject.domain.model.LanguageItem(
                    code = "vi", displayName = "Vietnamese", locale = "vi"
                )
            )
        )
    }
}
