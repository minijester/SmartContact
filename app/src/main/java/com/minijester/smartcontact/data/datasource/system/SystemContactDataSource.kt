package com.minijester.smartcontact.data.datasource.system

import com.minijester.smartcontact.domain.model.Contact

interface SystemContactDataSource {
    suspend fun getContacts(): List<Contact>
}