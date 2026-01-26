package com.minijester.smartcontact.data.repository

import com.minijester.smartcontact.data.datasource.local.ContactDao
import com.minijester.smartcontact.data.datasource.system.SystemContactDataSource
import com.minijester.smartcontact.data.security.CryptoManager
import com.minijester.smartcontact.domain.model.Contact
import com.minijester.smartcontact.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val contactDao: ContactDao,
    private val systemContactDataSource: SystemContactDataSource,
    private val cryptoManager: CryptoManager,
) : ContactRepository {
    override suspend fun getContacts(): List<Contact> {
        TODO("Not yet implemented")
    }

    override suspend fun getFavoriteContact(): List<Contact> {
        TODO("Not yet implemented")
    }

    override suspend fun addFavoriteContact(contact: Contact): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun removeFavoriteContact(contact: Contact): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun clearFavoriteContact(): Boolean {
        TODO("Not yet implemented")
    }
}