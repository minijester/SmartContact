package com.minijester.smartcontact.contact.domain.usecase

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class UpdateFavoriteContactStatusUseCaseTest {
    @MockK
    private lateinit var repository: ContactRepository

    private lateinit var updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        updateFavoriteContactStatusUseCase = UpdateFavoriteContactStatusUseCase(repository)
    }

    @Test
    fun `invoke should call update favorite status`() = runTest {
        val contact = Contact(
            id = "1",
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )
        coEvery { repository.updateFavoriteContactStatus(any(), any()) } returns Unit
        updateFavoriteContactStatusUseCase(contact = contact, isFavorite = false)
        coVerify { repository.updateFavoriteContactStatus(any(), any()) }
    }
}