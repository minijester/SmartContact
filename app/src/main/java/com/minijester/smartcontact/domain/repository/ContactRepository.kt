package com.minijester.smartcontact.domain.repository

import com.minijester.smartcontact.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    suspend fun getContacts(): Flow<List<Contact>>
    suspend fun addFavoriteContact(contact: Contact): Boolean
    suspend fun removeFavoriteContact(contact: Contact): Boolean
    suspend fun clearFavoriteContact(): Boolean
}