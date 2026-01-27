package com.minijester.smartcontact.contact.presenter.contacts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minijester.smartcontact.R
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.presenter.contacts.components.ContactList
import com.minijester.smartcontact.contact.presenter.contacts.components.ContactSearchBar
import com.minijester.smartcontact.core.theme.DarkBlue
import com.minijester.smartcontact.core.theme.DesertWhite
import com.minijester.smartcontact.core.theme.SandYellow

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
                is ContactsAction.OnContactClick -> onContactClick(action.contact)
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
        ContactSearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            searchQuery = state.searchQuery,
            onSearchQueryChange = {
                onAction(ContactsAction.OnSearchQueryChange(it))
            },
            onImeSearch = {
                keyboardController?.hide()
            }
        )
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            color = DesertWhite,
            shape = RoundedCornerShape(
                32.dp
            )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SecondaryTabRow(
                    selectedTabIndex = state.selectedTabIndex,
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    containerColor = DesertWhite,
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(state.selectedTabIndex),
                            color = SandYellow
                        )
                    }
                ) {
                    Tab(
                        selected = state.selectedTabIndex == 0,
                        onClick = {
                            onAction(ContactsAction.OnTabSelected(0))
                        },
                        modifier = Modifier.weight(1f),
                        selectedContentColor = DarkBlue,
                    ) {
                        Text(
                            text = stringResource(R.string.contacts_titles),
                            modifier = Modifier
                                .padding(vertical = 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Tab(
                        selected = state.selectedTabIndex == 1,
                        onClick = {
                            onAction(ContactsAction.OnTabSelected(1))
                        },
                        modifier = Modifier.weight(1f),
                        selectedContentColor = DarkBlue,
                    ) {
                        Text(
                            text = stringResource(R.string.favorites_titles),
                            modifier = Modifier
                                .padding(vertical = 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                HorizontalPager(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = pagerState
                ) { pageIndex ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        if (!state.isLoading) {
                            when (pageIndex) {
                                0 -> {
                                    when {
                                        !state.errorMessage.isNullOrBlank() -> {
                                            Text(
                                                text = stringResource(R.string.no_search_results),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }

                                        state.contacts.isEmpty() -> {
                                            Text(
                                                text = stringResource(R.string.no_contacts),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }

                                        else -> {
                                            ContactList(
                                                modifier = Modifier.fillMaxSize(),
                                                contacts = state.contacts,
                                                onContactClick = { contact ->
                                                    onAction(ContactsAction.OnContactClick(contact = contact))
                                                },
                                                onToggleFavoriteClick = { contact ->
                                                    onAction(
                                                        ContactsAction.OnToggleFavoriteBook(
                                                            contact = contact,
                                                            isFavorite = !contact.isFavorite
                                                        )
                                                    )
                                                },
                                                scrollState = contactsListState,
                                            )
                                        }
                                    }
                                }

                                1 -> {
                                    if (state.favoriteContacts.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.no_favorite_contacts),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else {
                                        ContactList(
                                            modifier = Modifier.fillMaxSize(),
                                            contacts = state.favoriteContacts,
                                            onContactClick = { contact ->
                                                onAction(ContactsAction.OnContactClick(contact = contact))
                                            },
                                            onToggleFavoriteClick = { contact ->
                                                onAction(
                                                    ContactsAction.OnToggleFavoriteBook(
                                                        contact = contact,
                                                        isFavorite = !contact.isFavorite
                                                    )
                                                )
                                            },
                                            scrollState = favoriteContactsListState,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ContactScreenPreview() {
    ContactsScreen(
        state = ContactsState(
            searchQuery = "abc",
            contacts = listOf(
                Contact(
                    id = "1",
                    name = "Name1",
                    phoneNumber = "0321234231",
                    isFavorite = false,
                    photoUri = null
                ),
                Contact(
                    id = "2",
                    name = "Name2",
                    phoneNumber = "0321234232",
                    isFavorite = false,
                    photoUri = null
                ),
                Contact(
                    id = "3",
                    name = "Name3",
                    phoneNumber = "0321234233",
                    isFavorite = false,
                    photoUri = null
                )
            ),
            favoriteContacts = mutableListOf(
                Contact(
                    id = "4",
                    name = "Fav1",
                    phoneNumber = "0321234231",
                    isFavorite = false,
                    photoUri = null
                ),
                Contact(
                    id = "5",
                    name = "Fav2",
                    phoneNumber = "0321234232",
                    isFavorite = false,
                    photoUri = null
                ),
                Contact(
                    id = "6",
                    name = "Fav3",
                    phoneNumber = "0321234233",
                    isFavorite = false,
                    photoUri = null
                )
            ),
        ),
        onAction = {}
    )
}