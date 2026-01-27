package com.minijester.smartcontact.contact.domain.usecase

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import javax.inject.Inject

class GetContactDetailUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contactId: String): Contact? {
        return repository.getContactDetail(contactId = contactId)
    }
}