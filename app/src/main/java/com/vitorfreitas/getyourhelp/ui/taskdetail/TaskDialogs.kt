package com.vitorfreitas.getyourhelp.ui.taskdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.ui.components.StarRatingInput
import com.vitorfreitas.getyourhelp.ui.components.ratingLabel
import com.vitorfreitas.getyourhelp.validation.ProfileValidator

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Reasons a user can pick when reporting a task. The chosen text is stored in the report. */
private val reportReasons = listOf(
    "Unsafe or potentially dangerous",
    "Misleading information",
    "Prohibited task",
    "Incorrect payment information",
    "Other"
)

/** Report a task with a reason and optional details. The report is stored for review; the task is not removed. */
@Composable
fun ReportTaskDialog(onSubmit: (reason: String, details: String) -> Unit, onDismiss: () -> Unit) {
    var reason by rememberSaveable { mutableStateOf(reportReasons.first()) }
    var details by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report task") },
        text = {
            Column {
                reportReasons.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = reason == option, onClick = { reason = option })
                        Text(option, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(details, { details = it }, label = { Text("Additional details (optional)") }, minLines = 2)
            }
        },
        confirmButton = { Button(onClick = { onSubmit(reason, details) }) { Text("Submit report") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/**
 * Rate the other person from 1 to 5 stars, with an optional comment, after the task is completed.
 * [initialRating] is the star tapped on the task page to open this dialog.
 */
@Composable
fun ReviewDialog(otherName: String, initialRating: Int, onSubmit: (rating: Int, comment: String) -> Unit, onDismiss: () -> Unit) {
    var rating by rememberSaveable { mutableIntStateOf(initialRating) }
    var comment by rememberSaveable { mutableStateOf("") }
    val commentError = ProfileValidator.reviewComment(comment)
    val canSubmit = ProfileValidator.reviewRating(rating) == null && commentError == null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate ${otherName.substringBefore(' ')}") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "How was it working with $otherName? Your review appears on their profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                StarRatingInput(rating, onRatingChange = { rating = it })
                Text(ratingLabel(rating), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    comment,
                    { comment = it },
                    label = { Text("Comment (optional)") },
                    isError = commentError != null,
                    supportingText = { Text(commentError ?: "${comment.trim().length} / ${ProfileValidator.MAX_REVIEW_LENGTH}") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { Button(onClick = { onSubmit(rating, comment) }, enabled = canSubmit) { Text("Submit review") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
