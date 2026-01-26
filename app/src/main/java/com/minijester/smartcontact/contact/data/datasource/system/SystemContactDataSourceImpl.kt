package com.minijester.smartcontact.contact.data.datasource.system

import android.content.ContentResolver
import android.provider.ContactsContract
import com.minijester.smartcontact.contact.data.entity.ContactEntity
import com.minijester.smartcontact.contact.data.security.CryptoManager
import javax.inject.Inject

class SystemContactDataSourceImpl @Inject constructor(
    private val contentResolver: ContentResolver,
    private val cryptoManager: CryptoManager
) : SystemContactDataSource {
    override suspend fun getContacts(existContact: Map<String, ContactEntity>): List<ContactEntity> {
        val contact = mutableListOf<ContactEntity>()
        val now = System.currentTimeMillis()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
        )

        contentResolver.query(
            uri, projection, null, null, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val name = cursor.getString(1) ?: ""
                val phone = cursor.getString(2) ?: ""
                val photoUri = cursor.getString(3)
                val (encryptedPhone, iv) = cryptoManager.encrypt(phone)
                contact.add(
                    ContactEntity(
                        id = id,
                        displayName = name,
                        encryptedPhone = encryptedPhone,
                        initializeVector = iv,
                        isFavorite = existContact[id]?.isFavorite ?: false,
                        lastUpdated = now,
                        photoUri = photoUri
                    )
                )
            }
        }
        return contact
    }
}