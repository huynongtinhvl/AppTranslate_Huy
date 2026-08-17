package com.example.translatorappproject.utils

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
import com.example.translatorappproject.presentation.components.bottomsheet.DownloadPermissionBottomSheet
import com.example.translatorappproject.utils.manager.PermissionState
import com.example.translatorappproject.utils.manager.getWritePermissionState
import com.example.translatorappproject.utils.manager.openAppSettings
import com.example.translatorappproject.utils.manager.writePermission

interface WritePermissionRequester {
    fun request()
}

@Composable
fun rememberWritePermissionRequester(
    onGranted: () -> Unit
): WritePermissionRequester {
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
                if (it.getWritePermissionState(hasRequestedBefore) == PermissionState.PERMANENTLY_DENIED) {
                    showPermissionBottomSheet = true
                }
            }
        }
    }

    DownloadPermissionBottomSheet(
        isVisible = showPermissionBottomSheet,
        onAllowAccept = {
            showPermissionBottomSheet = false
            context.openAppSettings()
        },
        onReject = { showPermissionBottomSheet = false },
        onDismiss = { showPermissionBottomSheet = false }
    )

    return remember(onGranted) {
        object : WritePermissionRequester {
            override fun request() {
                if (activity == null) return

                when (activity.getWritePermissionState(hasRequestedBefore)) {
                    PermissionState.GRANTED -> onGranted()
                    PermissionState.CAN_REQUEST -> permissionLauncher.launch(
                        writePermission
                    )

                    PermissionState.PERMANENTLY_DENIED -> showPermissionBottomSheet = true
                }
            }
        }
    }
}