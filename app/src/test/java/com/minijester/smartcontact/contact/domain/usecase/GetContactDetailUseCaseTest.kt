package com.minijester.smartcontact.contact.domain.usecase

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetContactDetailUseCaseTest {

    @MockK
    private lateinit var repository: ContactRepository

    private lateinit var getContactDetailUseCase: GetContactDetailUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        getContactDetailUseCase = GetContactDetailUseCase(repository)
    }

    @Test
    fun `invoke should return contact by id`() = runTest {
        val contact = Contact(
            id = "1",
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )
        coEvery { repository.getContactDetail(any()) } returns contact

        val result = getContactDetailUseCase("1")
        coVerify { repository.getContactDetail(any()) }
        assertEquals(contact, result)
    }
}