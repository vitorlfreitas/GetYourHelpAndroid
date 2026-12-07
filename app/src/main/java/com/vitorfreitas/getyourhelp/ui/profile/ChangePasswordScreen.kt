package com.vitorfreitas.getyourhelp.ui.profile

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.ui.components.PasswordTextField
import com.vitorfreitas.getyourhelp.validation.AuthValidator
import com.vitorfreitas.getyourhelp.validation.ProfileValidator

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Change the password: the current one (Firebase asks for it again), the new one, and the new one repeated. */
@Composable
fun ChangePasswordScreen(busy: Boolean, onChange: (current: String, new: String) -> Unit, onBack: () -> Unit) {
    // Plain remember on purpose: passwords should not be written into the saved instance state.
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val currentError = ProfileValidator.currentPassword(current)
    val newError = ProfileValidator.changedPassword(current, new)
    val confirmationError = AuthValidator.confirmPassword(new, confirmation)

    fun submit() {
        showErrors = true
        if (listOf(currentError, newError, confirmationError).any { it != null } || busy) return
        onChange(current, new)
    }

    ProfilePage("Change password", onBack) {
        Text(
            "For your security, enter your current password first. The new one needs at least ${AuthValidator.MIN_PASSWORD_LENGTH} characters.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        PasswordTextField(
            value = current, onValueChange = { current = it }, label = "Current password",
            error = currentError.takeIf { showErrors }, visible = visible, onToggleVisible = { visible = !visible },
            imeAction = ImeAction.Next, onDone = ::submit
        )
        PasswordTextField(
            value = new, onValueChange = { new = it }, label = "New password",
            error = newError.takeIf { showErrors }, visible = visible, onToggleVisible = { visible = !visible },
            imeAction = ImeAction.Next, onDone = ::submit
        )
        PasswordTextField(
            value = confirmation, onValueChange = { confirmation = it }, label = "Confirm new password",
            error = confirmationError.takeIf { showErrors }, visible = visible, onToggleVisible = { visible = !visible },
            imeAction = ImeAction.Done, onDone = ::submit
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = ::submit, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Change password") }
    }
}
