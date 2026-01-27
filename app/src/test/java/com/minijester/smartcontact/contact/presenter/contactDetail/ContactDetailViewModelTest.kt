package com.minijester.smartcontact.contact.presenter.contactDetail

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.minijester.smartcontact.app.Route
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.usecase.GetContactDetailUseCase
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ContactDetailViewModelTest {

    @MockK
    private lateinit var getContactDetailUseCase: GetContactDetailUseCase

    @MockK
    private lateinit var updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase

    private val testContactId = "1"
    private val savedStateHandle = SavedStateHandle(mapOf("contactId" to testContactId))
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var contactDetailViewModel: ContactDetailViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization should trigger fetchContactDetail and update state`() = runTest {
        val contact = Contact(
            id = testContactId,
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )

        coEvery { getContactDetailUseCase(testContactId) } returns contact
        contactDetailViewModel = ContactDetailViewModel(
            savedStateHandle = savedStateHandle,
            getContactDetailUseCase = getContactDetailUseCase,
            updateFavoriteContactStatusUseCase = updateFavoriteContactStatusUseCase
        )
        val emissions = mutableListOf<ContactDetailState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactDetailViewModel.state.collect { emissions.add(it) }
        }
        runCurrent()

        coVerify(exactly = 1) { getContactDetailUseCase(testContactId) }
        assertEquals(2, emissions.size)
        assertEquals(null, emissions[0].contact)
        assertEquals(contact, emissions[1].contact)
        collectJob.cancel()
    }

    @Test
    fun `onAction with ToggleFavorite should call useCase and refresh data`() = runTest {
        val initialContact = Contact(
            id = testContactId,
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )
        val updatedContact = initialContact.copy(isFavorite = true)

        coEvery { getContactDetailUseCase(testContactId) } returns initialContact andThen updatedContact
        contactDetailViewModel = ContactDetailViewModel(
            savedStateHandle = savedStateHandle,
            getContactDetailUseCase = getContactDetailUseCase,
            updateFavoriteContactStatusUseCase = updateFavoriteContactStatusUseCase
        )
        val emissions = mutableListOf<ContactDetailState>()
        val collectJob = launch(StandardTestDispatcher(testScheduler)) {
            contactDetailViewModel.state.collect { emissions.add(it) }
        }
        runCurrent()
        contactDetailViewModel.onAction(
            ContactDetailAction.OnToggleFavoriteBook(
                initialContact,
                true
            )
        )
        advanceUntilIdle()

        coVerify(exactly = 1) { updateFavoriteContactStatusUseCase(initialContact, true) }
        coVerify(exactly = 2) { getContactDetailUseCase(testContactId) } // One on start, one after update
        assertEquals(true, emissions.last().contact?.isFavorite)
        collectJob.cancel()
    }
}