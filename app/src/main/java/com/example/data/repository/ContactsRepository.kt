package com.example.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.core.PhoneNumberUtils
import com.example.data.model.ContactInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactsRepository(private val context: Context) {

    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun loadDeviceContacts(): Result<List<ContactInfo>> = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) {
            return@withContext Result.failure(SecurityException("Contacts permission not granted."))
        }
        runCatching {
            val byKey = LinkedHashMap<String, ContactInfo>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)

                while (cursor.moveToNext()) {
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    if (number.isEmpty()) continue
                    val key = PhoneNumberUtils.normalizeKey(number)
                    if (key.isEmpty() || byKey.containsKey(key)) continue
                    val name = cursor.getString(nameIdx)?.trim().orEmpty().ifEmpty { number }
                    val photoUri = cursor.getString(photoIdx)
                    byKey[key] = ContactInfo(
                        id = cursor.getString(idIdx) ?: key,
                        displayName = name,
                        phoneNumber = number,
                        normalizedKey = key,
                        photoUri = photoUri
                    )
                }
            }
            byKey.values.toList()
        }
    }
}
