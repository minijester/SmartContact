package com.minijester.smartcontact.di

import android.content.ContentResolver
import android.content.Context
import androidx.room.Room
import com.minijester.smartcontact.contact.data.datasource.local.ContactDao
import com.minijester.smartcontact.contact.data.datasource.local.ContactDataBase
import com.minijester.smartcontact.contact.data.repository.ContactRepositoryImpl
import com.minijester.smartcontact.contact.data.security.CryptoManager
import com.minijester.smartcontact.contact.domain.repository.ContactRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideContentResolver(@ApplicationContext context: Context): ContentResolver =
        context.contentResolver

    @Provides
    @Singleton
    fun provideCryptoManager(): CryptoManager = CryptoManager()

    @Provides
    @Singleton
    fun provideContactDatabase(@ApplicationContext context: Context): ContactDataBase =
        Room.databaseBuilder(context, ContactDataBase::class.java, "contacts.db").build()

    @Provides
    fun provideContactDao(contactDatabase: ContactDataBase): ContactDao = contactDatabase.contactDao

    @Provides
    @Singleton
    fun provideRepository(contactRepository: ContactRepositoryImpl): ContactRepository =
        contactRepository
}