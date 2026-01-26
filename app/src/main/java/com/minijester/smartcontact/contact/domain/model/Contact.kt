package com.minijester.smartcontact.contact.domain.model

data class Contact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val isFavorite: Boolean,
    val photoUri: String?,
)
