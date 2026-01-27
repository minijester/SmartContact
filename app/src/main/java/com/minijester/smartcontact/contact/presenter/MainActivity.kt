package com.minijester.smartcontact.contact.presenter

import android.Manifest.permission.READ_CONTACTS
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.minijester.smartcontact.app.App
import com.minijester.smartcontact.core.presentation.RequestPermissionWrapper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RequestPermissionWrapper(
                permission = READ_CONTACTS
            ) {
                App()
            }
        }
    }
}