package com.minijester.smartcontact.app

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Contacts : Route

    @Serializable
    data object FavoriteContacts : Route
}