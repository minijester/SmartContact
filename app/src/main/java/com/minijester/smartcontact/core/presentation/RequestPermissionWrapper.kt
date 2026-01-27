package com.minijester.smartcontact.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestPermissionWrapper(
    permission: String,
    content: @Composable () -> Unit
) {
    val permissionState = rememberPermissionState(
        permission = permission
    )

    when {
        permissionState.status.isGranted -> {
            content()
        }
        permissionState.status.shouldShowRationale -> {
            PermissionRationale(
                onRetry = { permissionState.launchPermissionRequest() }
            )
        }
        else -> {
            SideEffect {
                permissionState.launchPermissionRequest()
            }
        }
    }
}