package com.vitorfreitas.getyourhelp.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Interests
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.BuildConfig
import com.vitorfreitas.getyourhelp.data.AppUser
import com.vitorfreitas.getyourhelp.data.RatingSummary
import com.vitorfreitas.getyourhelp.data.ReviewRecord
import com.vitorfreitas.getyourhelp.data.TaskItem
import com.vitorfreitas.getyourhelp.data.TaskStatus
import com.vitorfreitas.getyourhelp.data.ThemePreference
import com.vitorfreitas.getyourhelp.ui.components.ConfirmDialog
import com.vitorfreitas.getyourhelp.ui.components.InitialsAvatar
import com.vitorfreitas.getyourhelp.ui.components.formatRating
import com.vitorfreitas.getyourhelp.ui.components.starColor
import com.vitorfreitas.getyourhelp.ui.theme.AppTheme

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Where each row of the Profile tab leads. */
data class ProfileActions(
    val onOpenPersonalInfo: () -> Unit,
    val onOpenPassword: () -> Unit,
    val onOpenReviews: () -> Unit,
    val onOpenInterests: () -> Unit,
    val onThemeChange: (ThemePreference) -> Unit,
    val onSignOut: () -> Unit
)

/**
 * The Profile tab, laid out like the account page of most mobile apps: who you are and your rating
 * at the top, then grouped rows that open the account, review and preference screens, then sign out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: AppUser,
    tasks: List<TaskItem>,
    reviews: List<ReviewRecord>,
    theme: ThemePreference,
    actions: ProfileActions
) {
    val rating = remember(reviews) { RatingSummary.of(reviews) }
    var showTheme by rememberSaveable { mutableStateOf(false) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Profile") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            ProfileHeader(user)
            Spacer(Modifier.height(20.dp))
            ProfileStats(rating, tasks, user.uid, onOpenReviews = actions.onOpenReviews)

            SettingsSection("Account") {
                SettingsRow(Icons.Outlined.Person, "Personal information", "Name, phone and address", onClick = actions.onOpenPersonalInfo)
                SectionDivider()
                if (user.hasPassword) {
                    SettingsRow(Icons.Outlined.Lock, "Password", "Change your password", onClick = actions.onOpenPassword)
                } else {
                    // Google accounts have no password in this app: Google looks after it
                    SettingsRow(Icons.Outlined.Lock, "Password", "You sign in with Google, so there is no password to change here.")
                }
            }

            SettingsSection("Activity") {
                SettingsRow(
                    Icons.Outlined.StarOutline,
                    "Reviews",
                    if (rating.count == 0) "No reviews yet"
                    else "${formatRating(rating.average)} average from ${reviewCount(rating.count)}",
                    onClick = actions.onOpenReviews
                )
            }

            SettingsSection("Preferences") {
                SettingsRow(
                    Icons.Outlined.Interests,
                    "Task interests",
                    user.helperCategories.joinToString { it.label }.ifEmpty { "Choose the kinds of tasks you'd like to help with" },
                    onClick = actions.onOpenInterests
                )
                SectionDivider()
                SettingsRow(Icons.Outlined.DarkMode, "Appearance", theme.label, onClick = { showTheme = true })
            }

            Spacer(Modifier.height(24.dp))
            Card(colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.card), modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("Sign out", color = MaterialTheme.colorScheme.error) },
                    leadingContent = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable(role = Role.Button) { confirmSignOut = true }
                )
            }
            Text(
                "GetYourHelp ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
            )
        }
    }

    if (showTheme) {
        ThemeDialog(current = theme, onSelect = { actions.onThemeChange(it); showTheme = false }, onDismiss = { showTheme = false })
    }
    if (confirmSignOut) {
        ConfirmDialog(
            "Sign out?", "You'll need to sign in again to use GetYourHelp.", "Sign out",
            onConfirm = actions.onSignOut, onDismiss = { confirmSignOut = false }, destructive = true
        )
    }
}

/** "1 review" or "12 reviews". */
fun reviewCount(count: Int): String = if (count == 1) "1 review" else "$count reviews"

@Composable
private fun ProfileHeader(user: AppUser) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        InitialsAvatar(user.displayName, size = 88.dp)
        Spacer(Modifier.height(12.dp))
        Text(user.displayName, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Rating (star and average, opens the reviews), tasks posted, and tasks completed as a helper. */
@Composable
private fun ProfileStats(rating: RatingSummary, tasks: List<TaskItem>, userId: String, onOpenReviews: () -> Unit) {
    val posted = tasks.count { it.ownerId == userId }
    val helped = tasks.count { it.assignedHelperId == userId && it.status == TaskStatus.COMPLETED }
    Card(colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.card), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            StatCell(
                label = if (rating.count == 0) "No reviews yet" else reviewCount(rating.count),
                modifier = Modifier.weight(1f).clickable(onClickLabel = "Open reviews", onClick = onOpenReviews)
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = starColor, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (rating.count == 0) "–" else formatRating(rating.average), style = MaterialTheme.typography.titleLarge)
            }
            VerticalDivider(Modifier.padding(vertical = 12.dp))
            StatCell(label = "Tasks posted", modifier = Modifier.weight(1f)) {
                Text("$posted", style = MaterialTheme.typography.titleLarge)
            }
            VerticalDivider(Modifier.padding(vertical = 12.dp))
            StatCell(label = "Tasks helped", modifier = Modifier.weight(1f)) {
                Text("$helped", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
private fun StatCell(label: String, modifier: Modifier = Modifier, value: @Composable () -> Unit) {
    Column(modifier.padding(vertical = 14.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) { value() }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** A titled group of rows on one card. */
@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
    Card(colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.card), modifier = Modifier.fillMaxWidth()) {
        content()
    }
}

@Composable
private fun SectionDivider() = HorizontalDivider(Modifier.padding(start = 56.dp), color = MaterialTheme.colorScheme.outlineVariant)

/** One row: icon, title, a short summary, and an arrow when it opens something. No [onClick]: just information. */
@Composable
private fun SettingsRow(icon: ImageVector, title: String, summary: String, onClick: (() -> Unit)? = null) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(summary, maxLines = 2) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = onClick?.let {
            { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    )
}

/** Pick light, dark or the phone's setting. The choice applies straight away. */
@Composable
private fun ThemeDialog(current: ThemePreference, onSelect: (ThemePreference) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Appearance") },
        text = {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ThemePreference.entries.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = option == current, role = Role.RadioButton, onClick = { onSelect(option) })
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == current, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(option.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
