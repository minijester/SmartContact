package com.minijester.smartcontact.data.datasource.system

import android.content.ContentResolver
import javax.inject.Inject

class SystemContactDataSourceImpl @Inject constructor(
    private val contentResolver: ContentResolver,
) : SystemContactDataSource {
}