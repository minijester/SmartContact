package com.minijester.smartcontact.data.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.minijester.smartcontact.data.entity.ContactEntity

@Database(entities = [ContactEntity::class], version = 1)
abstract class ContactDataBase : RoomDatabase() {
    abstract val contactDao: ContactDao
}