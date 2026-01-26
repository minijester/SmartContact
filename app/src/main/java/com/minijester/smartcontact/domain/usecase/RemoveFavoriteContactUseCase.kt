package com.minijester.smartcontact.domain.usecase

import com.minijester.smartcontact.domain.model.Contact
import com.minijester.smartcontact.domain.repository.ContactRepository
import javax.inject.Inject

class RemoveFavoriteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact): Boolean {
        return repository.removeFavoriteContact(contact)
    }
}