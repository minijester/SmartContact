package com.minijester.smartcontact.contact.data.repository

import com.minijester.smartcontact.contact.data.datasource.local.ContactDao
import com.minijester.smartcontact.contact.data.datasource.system.SystemContactDataSourceImpl
import com.minijester.smartcontact.contact.data.entity.ContactEntity
import com.minijester.smartcontact.contact.data.security.CryptoManager
import com.minijester.smartcontact.contact.domain.model.Contact
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ContactRepositoryImplTest {

    @MockK
    private lateinit var contactDao: ContactDao

    @MockK
    private lateinit var systemContactDataSource: SystemContactDataSourceImpl

    @MockK
    private lateinit var cryptoManager: CryptoManager
    private lateinit var repository: ContactRepositoryImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        repository = ContactRepositoryImpl(
            contactDao = contactDao,
            systemContactDataSource = systemContactDataSource,
            cryptoManager = cryptoManager
        )

        every { cryptoManager.encrypt(any()) } returns ("enc" to "iv")
        every { cryptoManager.decrypt(any(), any()) } returns "081-234-5678"
    }

    @Test
    fun `getContacts returns cache and skips sync when data is not expired`() = runTest {
        val cached = listOf(
            ContactEntity(
                id = "1",
                displayName = "John",
                encryptedPhone = "enc",
                initializeVector = "iv",
                isFavorite = false,
                lastUpdated = System.currentTimeMillis(),
                photoUri = null
            )
        )
        coEvery { contactDao.getContacts() } returns cached
        coEvery { contactDao.getLastSyncTimestamp() } returns System.currentTimeMillis()
        coEvery { systemContactDataSource.getContacts(any()) } returns cached

        val result = repository.getContacts()

        assertEquals(cached.size, result.size)
        coVerify(exactly = 0) { contactDao.upsertContacts(any()) }
    }

    @Test
    fun `getContacts call background sync if cache is expired`() = runTest {
        val expiredTime = System.currentTimeMillis() - (8 * 24 * 60 * 60 * 1000L)
        val cached = listOf(
            ContactEntity(
                id = "1",
                displayName = "John",
                encryptedPhone = "enc",
                initializeVector = "iv",
                isFavorite = false,
                lastUpdated = expiredTime,
                photoUri = null
            )
        )
        coEvery { contactDao.getContacts() } returns cached
        coEvery { contactDao.getLastSyncTimestamp() } returns expiredTime
        coEvery { systemContactDataSource.getContacts(any()) } returns cached
        repository.getContacts()

        coVerify(exactly = 1) { contactDao.upsertContacts(any()) }
    }

    @Test
    fun `updateFavoriteContactStatus should call dao updateFavoriteContactStatus`() = runTest {
        val contact = Contact(
            id = "1",
            name = "John",
            phoneNumber = "0812345678",
            isFavorite = false,
            photoUri = null
        )
        coEvery { contactDao.updateFavoriteContactStatus(any(), any()) } returns Unit
        repository.updateFavoriteContactStatus(contact = contact, isFavorite = true)
        coVerify(exactly = 1) {
            contactDao.updateFavoriteContactStatus(
                contactId = contact.id,
                true
            )
        }
    }

    @Test
    fun `getContactById returns decrypted contact when ID exists`() = runTest {
        val contactId = "1"
        val mockContact = ContactEntity(
            id = "1",
            displayName = "John",
            encryptedPhone = "enc",
            initializeVector = "iv",
            isFavorite = false,
            lastUpdated = System.currentTimeMillis(),
            photoUri = null
        )
        val expectedPhone = "081-234-5678"

        coEvery { contactDao.getContactDetail(contactId) } returns mockContact
        every { cryptoManager.decrypt("encrypted_blob", "random_iv") } returns expectedPhone

        val result = repository.getContactDetail(contactId)

        assertEquals("1", result?.id)
        assertEquals("John", result?.name)
        assertEquals(expectedPhone, result?.phoneNumber)
        assertEquals(false, result?.isFavorite)
        assertEquals(null, result?.photoUri)
    }

    @Test
    fun `getContactById returns decrypted contact when ID not exists`() = runTest {
        val contactId = "12"
        coEvery { contactDao.getContactDetail(contactId) } returns null
        val result = repository.getContactDetail(contactId)

        assertEquals(null, result)
    }
}
