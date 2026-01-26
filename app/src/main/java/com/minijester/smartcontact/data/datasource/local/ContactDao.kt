package com.minijester.smartcontact.data.datasource.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.minijester.smartcontact.data.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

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
    @Query("UPDATE contacts SET isFavorite = 0")
    suspend fun clearFavoriteContact()
}