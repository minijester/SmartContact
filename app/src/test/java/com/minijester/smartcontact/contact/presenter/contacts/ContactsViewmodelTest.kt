package com.minijester.smartcontact.contact.presenter.contacts

import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.usecase.GetContactListUseCase
import com.minijester.smartcontact.contact.domain.usecase.UpdateFavoriteContactStatusUseCase
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactsViewmodelTest {

    @MockK
    lateinit var getContactListUseCase: GetContactListUseCase

    @MockK
    lateinit var updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var contactsViewmodel: ContactsViewmodel

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initially fetches contacts should updates state`() = runTest {
        val contact = listOf(
            Contact(
                id = "1",
                name = "John",
                phoneNumber = "0812345678",
                isFavorite = true,
                photoUri = null
            ),
            Contact(
                id = "2",
                name = "John2",
                phoneNumber = "08223456789",
                isFavorite = false,
                photoUri = null
            ),
        )
        coEvery { getContactListUseCase() } returns contact

        contactsViewmodel =
            ContactsViewmodel(getContactListUseCase, updateFavoriteContactStatusUseCase)
        val emissions = mutableListOf<ContactsState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactsViewmodel.state.collect { emissions.add(it) }
        }
        runCurrent()

        val finalState = emissions.last()
        assertEquals(2, finalState.contacts.size)
        assertEquals(1, finalState.favoriteContacts.size)
        assertEquals("John", finalState.favoriteContacts.first().name)

        collectJob.cancel()
    }

    @Test
    fun `searching for contact should updates list after debounce`() = runTest {
        val contact = listOf(
            Contact(
                id = "1",
                name = "John",
                phoneNumber = "0812345678",
                isFavorite = true,
                photoUri = null
            ),
            Contact(
                id = "2",
                name = "Jane2",
                phoneNumber = "08223456789",
                isFavorite = false,
                photoUri = null
            ),
        )
        coEvery { getContactListUseCase() } returns contact

        contactsViewmodel =
            ContactsViewmodel(getContactListUseCase, updateFavoriteContactStatusUseCase)
        val emissions = mutableListOf<ContactsState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactsViewmodel.state.collect { emissions.add(it) }
        }
        runCurrent()

        contactsViewmodel.onAction(ContactsAction.OnSearchQueryChange("Joh"))

        assertEquals(2, emissions.last().contacts.size)
        advanceTimeBy(501L)
        runCurrent()

        assertEquals(1, emissions.last().contacts.size)
        assertEquals("John", emissions.last().contacts.first().name)

        collectJob.cancel()
    }

    @Test
    fun `tab selection should updates state`() = runTest {
        coEvery { getContactListUseCase() } returns emptyList()
        contactsViewmodel =
            ContactsViewmodel(getContactListUseCase, updateFavoriteContactStatusUseCase)

        val emissions = mutableListOf<ContactsState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactsViewmodel.state.collect { emissions.add(it) }
        }

        contactsViewmodel.onAction(ContactsAction.OnTabSelected(1))
        runCurrent()

        assertEquals(1, emissions.last().selectedTabIndex)
        collectJob.cancel()
    }

    @Test
    fun `onAction toggle favorite calls update use case and refreshes contact list`() = runTest {
        val initialContact = Contact(
            id = "1",
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )
        val updatedContact = initialContact.copy(isFavorite = true)

        coEvery { getContactListUseCase() } returns listOf(initialContact) andThen listOf(
            updatedContact
        )
        contactsViewmodel =
            ContactsViewmodel(getContactListUseCase, updateFavoriteContactStatusUseCase)
        val emissions = mutableListOf<ContactsState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactsViewmodel.state.collect { emissions.add(it) }
        }
        runCurrent()
        contactsViewmodel.onAction(ContactsAction.OnToggleFavoriteBook(initialContact, true))
        advanceUntilIdle()

        coVerify(exactly = 1) {
            updateFavoriteContactStatusUseCase(initialContact, true)
        }

        val finalState = emissions.last()
        assertEquals(true, finalState.contacts.first().isFavorite)
        assertEquals("John", finalState.favoriteContacts.first().name)

        collectJob.cancel()
    }
}