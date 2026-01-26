package com.minijester.smartcontact.domain.repository

import com.minijester.smartcontact.domain.model.Contact

interface ContactRepository {
    suspend fun getContacts(): List<Contact>
    suspend fun updateFavoriteContactStatus(contact: Contact, isFavorite: Boolean)
    suspend fun clearFavoriteContact()
}