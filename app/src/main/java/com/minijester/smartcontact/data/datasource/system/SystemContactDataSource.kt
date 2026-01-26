package com.minijester.smartcontact.data.datasource.system

import com.minijester.smartcontact.data.entity.ContactEntity
import com.minijester.smartcontact.domain.model.Contact

interface SystemContactDataSource {
    suspend fun getContacts(existContact: Map<String, ContactEntity>): List<ContactEntity>
}