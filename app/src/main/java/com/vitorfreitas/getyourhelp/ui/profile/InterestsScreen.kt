package com.vitorfreitas.getyourhelp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.data.TaskCategory
import com.vitorfreitas.getyourhelp.ui.components.icon

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** The categories of work the user would like to help with, used to point them to matching tasks. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsScreen(saved: List<TaskCategory>, busy: Boolean, onSave: (List<TaskCategory>) -> Unit, onBack: () -> Unit) {
    // Saved as names, because a rememberSaveable value must fit in a Bundle
    var selectedNames by rememberSaveable { mutableStateOf(saved.map { it.name }) }
    val selected = TaskCategory.entries.filter { it.name in selectedNames }
    val changed = selected.toSet() != saved.toSet()

    ProfilePage("Task interests", onBack) {
        Text(
            "Pick the kinds of tasks you'd like to help with. We use them to point you to tasks you'll like.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskCategory.entries.forEach { category ->
                val isSelected = category in selected
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedNames = if (isSelected) selectedNames - category.name else selectedNames + category.name },
                    label = { Text(category.label) },
                    leadingIcon = {
                        Icon(if (isSelected) Icons.Filled.Check else category.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            // Saved in the same order as the chips on screen
            onClick = { onSave(selected) },
            enabled = !busy && changed,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (changed) "Save interests" else "No changes to save") }
    }
}
