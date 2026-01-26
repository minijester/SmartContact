package com.minijester.smartcontact.contact.presenter.contacts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minijester.smartcontact.contact.domain.model.Contact

@Composable
fun ContactsScreenRoot(
    contactsViewmodel: ContactsViewmodel = hiltViewModel(),
    onContactClick: (Contact) -> Unit,
) {
    val state by contactsViewmodel.state.collectAsStateWithLifecycle()
    ContactsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ContactsAction.OnClickContact -> ContactsAction.OnClickContact(
                    action.contact
                )

                else -> Unit
            }
            contactsViewmodel.onAction(action)
        }
    )
}

@Composable
fun ContactsScreen(
    state: ContactsState,
    onAction: (ContactsAction) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val pagerState = rememberPagerState { 2 }
    val contactsListState = rememberLazyListState()
    val favoriteContactsListState = rememberLazyListState()

    LaunchedEffect(state.contacts) {
        contactsListState.animateScrollToItem(0)
    }

    LaunchedEffect(state.selectedTabIndex) {
        pagerState.animateScrollToPage(state.selectedTabIndex)
    }

    LaunchedEffect(pagerState.currentPage) {
        onAction(ContactsAction.OnTabSelected(pagerState.currentPage))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

    }
}