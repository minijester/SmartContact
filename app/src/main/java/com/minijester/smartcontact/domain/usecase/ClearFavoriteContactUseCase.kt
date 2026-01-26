package com.minijester.smartcontact.domain.usecase

import com.minijester.smartcontact.domain.repository.ContactRepository
import javax.inject.Inject

class ClearFavoriteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke() {
        return repository.clearFavoriteContact()
    }
}