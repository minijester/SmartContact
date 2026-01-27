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

class GetContactListUseCaseTest {

    @MockK
    private lateinit var repository: ContactRepository

    private lateinit var getContactListUseCase: GetContactListUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        getContactListUseCase = GetContactListUseCase(repository)
    }

    @Test
    fun `invoke should return contacts`() = runTest {
        val contacts = listOf(
            Contact(
                id = "1",
                name = "John",
                phoneNumber = "0812345678",
                isFavorite = false,
                photoUri = null
            ),
            Contact(
                id = "2",
                name = "John",
                phoneNumber = "08223456789",
                isFavorite = false,
                photoUri = null
            ),
        )
        coEvery { repository.getContacts() } returns contacts

        val result = getContactListUseCase()
        coVerify { repository.getContacts() }
        assertEquals(contacts, result)
    }
}