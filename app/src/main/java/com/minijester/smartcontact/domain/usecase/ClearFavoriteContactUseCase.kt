package com.minijester.smartcontact.domain.usecase

import com.minijester.smartcontact.domain.model.Contact
import com.minijester.smartcontact.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ClearFavoriteContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(): Boolean {
        return repository.clearFavoriteContact()
    }
}