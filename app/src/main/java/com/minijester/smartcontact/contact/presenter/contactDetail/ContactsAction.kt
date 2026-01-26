package com.minijester.smartcontact.contact.presenter.contactDetail

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.presenter.contacts.ContactsAction

sealed interface ContactDetailAction {
    data class OnToggleFavoriteBook(val contact: Contact, val isFavorite: Boolean) :
        ContactDetailAction
    data class OnButtonDialClick(val phoneNumber: String) : ContactDetailAction
    data object OnBackClick : ContactDetailAction
    data class OnShareIconClick(val contact: Contact) : ContactDetailAction
}