package com.minijester.smartcontact.contact.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val encryptedPhone: String,
    val initializeVector: String,
    val isFavorite: Boolean = false,
    val lastUpdated: Long,
    val photoUri: String?,
)
