package com.minijester.smartcontact.domain.usecase

import com.minijester.smartcontact.domain.repository.ContactRepository
import javax.inject.Inject

class GetContactListUseCase @Inject constructor(
    private val repository: ContactRepository
) {
}