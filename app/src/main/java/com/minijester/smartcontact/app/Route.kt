package com.minijester.smartcontact.app

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Contacts : Route

    @Serializable
    data class ContactDetail(val contactId: String) : Route
}