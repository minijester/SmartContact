package com.minijester.smartcontact.contact.presenter.contacts

import com.minijester.smartcontact.contact.domain.model.Contact

data class ContactsState(
    val searchQuery: String = "",
    val contacts: List<Contact> = emptyList(),
    val favoriteContacts: List<Contact> = emptyList(),
    val selectedTabIndexed: Int = 0,
    val errorMessage: String? = null,
)
