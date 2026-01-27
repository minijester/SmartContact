package com.minijester.smartcontact.contact.data.repository

import com.minijester.smartcontact.contact.data.datasource.local.ContactDao
import com.minijester.smartcontact.contact.data.datasource.system.SystemContactDataSourceImpl
import com.minijester.smartcontact.contact.data.security.CryptoManager
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val contactDao: ContactDao,
    private val systemContactDataSource: SystemContactDataSourceImpl,
    private val cryptoManager: CryptoManager,
) : ContactRepository {

    private val WEEKLY_SYNC_TIME = 604_800_000L

    override suspend fun getContacts(): List<Contact> =
        withContext(Dispatchers.IO) {
            val cachedContact = contactDao.getContacts()
            val lastSync = contactDao.getLastSyncTimestamp() ?: 0L
            val isExpired = (System.currentTimeMillis() - lastSync) > WEEKLY_SYNC_TIME
            if (cachedContact.isEmpty() || isExpired) {
                val contact =
                    systemContactDataSource.getContacts(cachedContact.associateBy { it.id }).also {
                        contactDao.upsertContacts(it)
                    }
                return@withContext contact.map {
                    Contact(
                        id = it.id,
                        name = it.displayName,
                        phoneNumber = cryptoManager.decrypt(it.encryptedPhone, it.initializeVector),
                        isFavorite = it.isFavorite,
                        photoUri = it.photoUri
                    )
                }
            }
            return@withContext cachedContact.map {
                Contact(
                    id = it.id,
                    name = it.displayName,
                    phoneNumber = cryptoManager.decrypt(it.encryptedPhone, it.initializeVector),
                    isFavorite = it.isFavorite,
                    photoUri = it.photoUri
                )
            }
        }

    override suspend fun updateFavoriteContactStatus(contact: Contact, isFavorite: Boolean) =
        withContext(Dispatchers.IO) {
            contactDao.updateFavoriteContactStatus(contactId = contact.id, isFavorite = isFavorite)
        }

    override suspend fun getContactDetail(contactId: String): Contact? =
        withContext(Dispatchers.IO) {
            val contactEntity = contactDao.getContactDetail(contactId = contactId)
            if (contactEntity == null) return@withContext null
            else return@withContext Contact(
                id = contactEntity.id,
                name = contactEntity.displayName,
                phoneNumber = cryptoManager.decrypt(
                    contactEntity.encryptedPhone,
                    contactEntity.initializeVector
                ),
                isFavorite = contactEntity.isFavorite,
                photoUri = contactEntity.photoUri
            )
        }
}