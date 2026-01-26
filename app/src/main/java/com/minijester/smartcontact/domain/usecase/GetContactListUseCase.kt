package com.minijester.smartcontact.domain.usecase

import com.minijester.smartcontact.domain.model.Contact
import com.minijester.smartcontact.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import javax.inject.Inject

class GetContactListUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(): List<Contact> {
        return repository.getContacts()
    }
}