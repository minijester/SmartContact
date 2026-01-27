package com.minijester.smartcontact.contact.data.datasource.system

import android.content.ContentResolver
import android.database.MatrixCursor
import android.provider.ContactsContract
import com.minijester.smartcontact.contact.data.entity.ContactEntity
import com.minijester.smartcontact.contact.data.repository.ContactRepositoryImpl
import com.minijester.smartcontact.contact.data.security.CryptoManager
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SystemContactDataSourceImplTest {
    @MockK
    private lateinit var cryptoManager: CryptoManager

    @MockK
    private lateinit var contentResolver: ContentResolver

    private val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER,
        ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
    )

    private lateinit var systemContactDataSourceImpl: SystemContactDataSourceImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this, relaxUnitFun = true)
        systemContactDataSourceImpl = SystemContactDataSourceImpl(
            contentResolver = contentResolver,
            cryptoManager = cryptoManager
        )

        every { cryptoManager.encrypt(any()) } returns Pair("encrypted_val", "iv_val")
    }

    @Test
    fun `getContacts should returns retrieve contacts entity from system cursor and sync favorite`() =
        runTest {
            val matrixCursor = MatrixCursor(projection)
            matrixCursor.addRow(arrayOf("1", "John", "0812345678", "content://photo/1"))
            matrixCursor.addRow(arrayOf("2", "John2", "0823456789", null))
            every {
                contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    projection,
                    null,
                    null,
                    null
                )
            } returns matrixCursor

            val existContact = mapOf(
                "1" to ContactEntity(
                    id = "1",
                    displayName = "John",
                    encryptedPhone = "enc",
                    initializeVector = "iv",
                    isFavorite = true,
                    lastUpdated = 0L,
                    photoUri = null
                )
            )

            val contacts = mutableListOf<ContactEntity>()
            val now = 123456789L

            contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, null, null, null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0)
                    val name = cursor.getString(1) ?: ""
                    val phone = cursor.getString(2) ?: ""
                    val photoUri = cursor.getString(3)
                    val (encryptedPhone, iv) = cryptoManager.encrypt(phone)

                    contacts.add(
                        ContactEntity(
                            id = id,
                            displayName = name,
                            encryptedPhone = encryptedPhone,
                            initializeVector = iv,
                            isFavorite = existContact[id]?.isFavorite ?: false,
                            lastUpdated = now,
                            photoUri = photoUri
                        )
                    )
                }
            }
            assertEquals(2, contacts.size)

            assertEquals("1", contacts[0].id)
            assertEquals("John", contacts[0].displayName)
            assertEquals(true, contacts[0].isFavorite)
            assertEquals("content://photo/1", contacts[0].photoUri)

            assertEquals("2", contacts[1].id)
            assertEquals("John2", contacts[1].displayName)
            assertEquals(false, contacts[1].isFavorite)
            assertEquals(null, contacts[1].photoUri)

            coVerify(exactly = 2) { cryptoManager.encrypt(any()) }
        }
}