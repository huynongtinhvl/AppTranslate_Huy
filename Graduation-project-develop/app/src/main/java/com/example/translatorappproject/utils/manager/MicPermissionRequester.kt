package com.example.translatorappproject.utils.manager

import android.Manifest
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
import androidx.compose.ui.res.stringResource
import com.example.translatorappproject.R
import com.example.translatorappproject.presentation.components.bottomsheet.NeedPermissionBottomSheet

interface MicPermissionRequester {
    fun request()
}

@Composable
fun rememberMicPermissionRequester(
    onGranted: () -> Unit
): MicPermissionRequester {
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
            activity?.let {
                if (it.getMicPermissionState(hasRequestedBefore) == PermissionState.PERMANENTLY_DENIED) {
                    showPermissionBottomSheet = true
                }
            }
        }
    }

    NeedPermissionBottomSheet(
        isVisible = showPermissionBottomSheet,
        title = stringResource(R.string.permission_need_mic_title),
        description = stringResource(R.string.permission_need_mic_description),
        onAllowAccept = {
            showPermissionBottomSheet = false
            context.openAppSettings()
        },
        onReject = { showPermissionBottomSheet = false },
        onDismiss = { showPermissionBottomSheet = false }
    )

    return remember(onGranted) {
        object : MicPermissionRequester {
            override fun request() {
                if (activity == null) return

                when (activity.getMicPermissionState(hasRequestedBefore)) {
                    PermissionState.GRANTED -> onGranted()
                    PermissionState.CAN_REQUEST -> permissionLauncher.launch(
                        Manifest.permission.RECORD_AUDIO
                    )
                    PermissionState.PERMANENTLY_DENIED -> showPermissionBottomSheet = true
                }
            }
        }
    }
}
