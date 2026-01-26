package com.minijester.smartcontact.contact.domain.usecase

import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import javax.inject.Inject

class ClearFavoriteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke() {
        return repository.clearFavoriteContact()
    }
}