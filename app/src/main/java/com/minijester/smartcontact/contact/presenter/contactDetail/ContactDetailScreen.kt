package com.minijester.smartcontact.contact.presenter.contactDetail

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minijester.smartcontact.contact.presenter.contacts.ContactsAction
import com.minijester.smartcontact.contact.presenter.contacts.ContactsScreen
import androidx.core.net.toUri

@Composable
fun ContactDetailScreenRoot(
    contactDetailViewModel: ContactDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val state by contactDetailViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ContactDetailScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ContactDetailAction.OnButtonDialClick -> {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:${action.phoneNumber}".toUri())
                    context.startActivity(intent)
                }

                else -> Unit
            }
            contactDetailViewModel.onAction(action)
        }
    )
}

@Composable
fun ContactDetailScreen(
    state: ContactDetailState,
    onAction: (ContactDetailAction) -> Unit
) {

}