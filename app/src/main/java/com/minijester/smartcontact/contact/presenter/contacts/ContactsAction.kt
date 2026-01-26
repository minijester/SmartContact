package com.minijester.smartcontact.contact.presenter.contacts

import com.minijester.smartcontact.contact.domain.model.Contact

sealed interface ContactsAction {
    data class OnSearchQueryChange(val query: String) : ContactsAction
    data class OnAddFavoriteBook(val contact: Contact, val isFavorite: Boolean) : ContactsAction
    data class OnClickContact(val contact: Contact) : ContactsAction
    data class OnTabSelected(val index: Int) : ContactsAction
}