package com.minijester.smartcontact.contact.domain.usecase

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import javax.inject.Inject

class UpdateFavoriteContactStatusUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(contact: Contact, isFavorite: Boolean) {
        return repository.updateFavoriteContactStatus(contact, isFavorite)
    }
}