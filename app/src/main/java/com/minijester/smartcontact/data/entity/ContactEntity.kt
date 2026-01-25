package com.minijester.smartcontact.data.entity

import androidx.room.PrimaryKey

data class ContactEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val encryptedPhone: String,
)
