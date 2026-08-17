package com.example.translatorappproject.utils.manager

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.translatorappproject.presentation.components.bottomsheet.NeedPermissionBottomSheet

interface GalleryPermissionRequester {
    fun request()
}

@Composable
fun rememberGalleryPermissionRequester(
    onGranted: () -> Unit
): GalleryPermissionRequester {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var hasRequestedBefore by rememberSaveable { mutableStateOf(false) }
    var showPermissionBottomSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasRequestedBefore = true
        if (isGranted) {
            onGranted()
        } else {
            // check permanently denied chưa
            activity?.let {
                if (it.getGalleryPermissionState(true) == PermissionState.PERMANENTLY_DENIED) {
                    showPermissionBottomSheet = true
                }
            }
        }
    }

    NeedPermissionBottomSheet(
        isVisible = showPermissionBottomSheet,
        onAllowAccept = {
            showPermissionBottomSheet = false
            context.openAppSettings()
        },
        onReject = { showPermissionBottomSheet = false },
        onDismiss = { showPermissionBottomSheet = false }
    )

    return remember(onGranted) {
        object : GalleryPermissionRequester {
            override fun request() {
                if (activity == null) return

                when (activity.getGalleryPermissionState(hasRequestedBefore)) {
                    PermissionState.GRANTED -> onGranted()
                    PermissionState.CAN_REQUEST -> permissionLauncher.launch(
                        galleryPermission
                    )

                    PermissionState.PERMANENTLY_DENIED -> showPermissionBottomSheet = true
                }
            }
        }
    }
}
