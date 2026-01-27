package com.minijester.smartcontact.contact.domain.repository

import com.minijester.smartcontact.contact.domain.model.Contact

interface ContactRepository {
    suspend fun getContacts(): List<Contact>
    suspend fun updateFavoriteContactStatus(contact: Contact, isFavorite: Boolean)
    suspend fun getContactDetail(contactId: String): Contact?
}