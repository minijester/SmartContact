package com.minijester.smartcontact.contact.data.datasource.system

import com.minijester.smartcontact.contact.data.entity.ContactEntity

interface SystemContactDataSource {
    suspend fun getContacts(existContact: Map<String, ContactEntity>): List<ContactEntity>
}