package com.vitorfreitas.getyourhelp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.data.AppUser
import com.vitorfreitas.getyourhelp.ui.components.FormTextField
import com.vitorfreitas.getyourhelp.validation.AuthValidator
import com.vitorfreitas.getyourhelp.validation.ProfileValidator

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/**
 * Edit the name, phone number and address. The email is shown but cannot be changed, because it is
 * the account's sign-in. Field errors appear after the first save attempt.
 */
@Composable
fun PersonalInfoScreen(user: AppUser, busy: Boolean, onSave: (name: String, phone: String, address: String) -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(user.displayName) }
    var phone by rememberSaveable { mutableStateOf(user.phone) }
    var address by rememberSaveable { mutableStateOf(user.address) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val nameError = AuthValidator.name(name)
    val phoneError = ProfileValidator.phone(phone)
    val addressError = ProfileValidator.address(address)
    val changed = name.trim() != user.displayName || phone.trim() != user.phone || address.trim() != user.address

    fun save() {
        showErrors = true
        if (listOf(nameError, phoneError, addressError).any { it != null } || busy || !changed) return
        onSave(name, phone, address)
    }

    ProfilePage("Personal information", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FormTextField(
                value = name, onValueChange = { name = it }, label = "Name", icon = Icons.Outlined.Person,
                error = nameError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                hint = "Shown to people on your tasks and applications"
            )
            FormTextField(
                value = phone, onValueChange = { phone = it }, label = "Phone (optional)", icon = Icons.Outlined.Phone,
                error = phoneError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                hint = "Only you can see it"
            )
            FormTextField(
                value = address, onValueChange = { address = it }, label = "Address (optional)", icon = Icons.Outlined.Home,
                error = addressError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { save() }),
                hint = "Only you can see it"
            )
            // The sign-in email, read-only
            OutlinedTextField(
                value = user.email,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                supportingText = { Text("Your sign-in email can't be changed") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = ::save, enabled = !busy && changed, modifier = Modifier.fillMaxWidth()) {
            Text(if (changed) "Save changes" else "No changes to save")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Tasks and applications you already posted keep the name they were created with.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
