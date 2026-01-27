package com.minijester.smartcontact.contact.presenter.contacts

import com.minijester.smartcontact.contact.domain.model.Contact

data class ContactsState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val contacts: List<Contact> = emptyList(),
    val favoriteContacts: MutableList<Contact> = mutableListOf(),
    val selectedTabIndex: Int = 0,
    val errorMessage: String? = null,
)
