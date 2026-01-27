package com.minijester.smartcontact.contact.presenter.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.minijester.smartcontact.contact.domain.model.Contact

@Composable
fun ContactList(
    contacts: List<Contact>,
    onContactClick: (Contact) -> Unit,
    onToggleFavoriteClick: (Contact) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: LazyListState = rememberLazyListState()
) {
    LazyColumn(
        modifier = modifier,
        state = scrollState,
        contentPadding = PaddingValues(
            top = 12.dp,
            start = 12.dp,
            end = 12.dp,
            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(contacts) { contact ->
            ContactListItem(
                contact = contact,
                onItemClick = {
                    onContactClick(contact)
                },
                onStarClick = {
                    onToggleFavoriteClick(contact)
                }
            )
        }
    }
}

@Preview
@Composable
fun ContactListPreview() {
    ContactList(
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
        onContactClick = {},
        onToggleFavoriteClick = {},
    )
}