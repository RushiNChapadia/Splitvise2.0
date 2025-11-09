package com.code4galaxy.splitvise.presentation.view.feature.friend

import android.Manifest
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

data class ContactData(
    val name: String = "",
    val email: String = "",
    val phone: String = ""
)

@Composable
fun rememberContactPicker(
    onContactPicked: (ContactData) -> Unit
): () -> Unit {
    val context = LocalContext.current


    val contactPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri: Uri? ->
            uri?.let { pickedUri ->
                val contact = readContact(context, pickedUri)
                onContactPicked(contact)
            }
        }


    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) contactPickerLauncher.launch(null)
            else Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
        }


    return remember {
        {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }
}


private fun readContact(context: Context, uri: Uri): ContactData {
    val resolver = context.contentResolver
    var name = ""
    var phone = ""
    var email = ""

    val cursor = resolver.query(uri, null, null, null, null)
    cursor?.use { c ->
        if (c.moveToFirst()) {
            val nameIndex = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
            if (nameIndex >= 0) name = c.getString(nameIndex)

            val idIndex = c.getColumnIndex(ContactsContract.Contacts._ID)
            val contactId = c.getString(idIndex)
            val hasPhoneIndex = c.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
            val hasPhone = c.getInt(hasPhoneIndex) > 0

            if (hasPhone) {
                val phoneCursor = resolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId),
                    null
                )
                phoneCursor?.use { pc ->
                    if (pc.moveToFirst()) {
                        val phoneIndex =
                            pc.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        phone = pc.getString(phoneIndex)
                    }
                }
            }

            val emailCursor = resolver.query(
                ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                null,
                "${ContactsContract.CommonDataKinds.Email.CONTACT_ID} = ?",
                arrayOf(contactId),
                null
            )
            emailCursor?.use { ec ->
                if (ec.moveToFirst()) {
                    val emailIndex =
                        ec.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS)
                    email = ec.getString(emailIndex)
                }
            }
        }
    }

    return ContactData(name = name, phone = phone, email = email)
}
