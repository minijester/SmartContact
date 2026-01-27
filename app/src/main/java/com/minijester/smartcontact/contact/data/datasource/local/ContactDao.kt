package com.minijester.smartcontact.contact.data.datasource.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.minijester.smartcontact.contact.data.entity.ContactEntity
import com.minijester.smartcontact.contact.domain.model.Contact

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts")
    fun getContacts(): List<ContactEntity>

    @Query("SELECT MAX(lastUpdated) FROM contacts")
    suspend fun getLastSyncTimestamp(): Long?

    @Upsert
    suspend fun upsertContacts(contacts: List<ContactEntity>)

    @Query("UPDATE contacts SET isFavorite = :isFavorite WHERE id = :contactId")
    suspend fun updateFavoriteContactStatus(contactId: String, isFavorite: Boolean)

    @Query("SELECT * FROM contacts WHERE id = :contactId")
    suspend fun getContactDetail(contactId: String): ContactEntity?
}