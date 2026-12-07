package com.vitorfreitas.getyourhelp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vitorfreitas.getyourhelp.data.RatingSummary
import com.vitorfreitas.getyourhelp.data.ReviewRecord
import com.vitorfreitas.getyourhelp.ui.components.EmptyState
import com.vitorfreitas.getyourhelp.ui.components.InitialsAvatar
import com.vitorfreitas.getyourhelp.ui.components.RatingStars
import com.vitorfreitas.getyourhelp.ui.components.formatRating
import com.vitorfreitas.getyourhelp.ui.components.starColor
import com.vitorfreitas.getyourhelp.ui.formatRelativeTime
import com.vitorfreitas.getyourhelp.ui.theme.AppTheme

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** The reviews other people wrote about the user after completed tasks: the average, how the stars split, and each review. */
@Composable
fun ReviewsScreen(reviews: List<ReviewRecord>, onBack: () -> Unit) {
    val rating = remember(reviews) { RatingSummary.of(reviews) }
    ProfilePage("Reviews", onBack) {
        if (reviews.isEmpty()) {
            EmptyState(
                title = "No reviews yet",
                message = "After a task is completed, the requester and the helper can rate each other. Your reviews will appear here.",
                icon = Icons.Outlined.StarOutline
            )
        } else {
            RatingOverview(rating)
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                reviews.forEach { ReviewCard(it) }
            }
        }
    }
}

/** The big average with its stars, next to a bar for each number of stars. */
@Composable
private fun RatingOverview(rating: RatingSummary) {
    Card(colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.card), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(110.dp)) {
                Text(formatRating(rating.average), style = MaterialTheme.typography.displaySmall)
                RatingStars(rating.average, starSize = 18.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    reviewCount(rating.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (stars in 5 downTo 1) {
                    val count = rating.starCounts[stars - 1]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$stars", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(14.dp))
                        LinearProgressIndicator(
                            progress = { count.toFloat() / rating.count },
                            color = starColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round,
                            drawStopIndicator = {},
                            modifier = Modifier.weight(1f).height(8.dp)
                        )
                        Text(
                            "$count",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: ReviewRecord) {
    // Reviews saved before names were stored have no reviewer name
    val reviewer = review.reviewerName.ifBlank { "A GetYourHelp user" }
    Card(colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.card), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(reviewer, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(reviewer, style = MaterialTheme.typography.titleSmall)
                    if (review.taskTitle.isNotBlank()) {
                        Text(
                            review.taskTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    formatRelativeTime(review.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            RatingStars(review.rating.toDouble())
            if (review.comment.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(review.comment, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
