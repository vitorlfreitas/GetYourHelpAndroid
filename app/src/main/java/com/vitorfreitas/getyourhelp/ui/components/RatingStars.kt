package com.vitorfreitas.getyourhelp.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** The colour of a filled star (the theme's amber). */
val starColor: Color
    @Composable get() = MaterialTheme.colorScheme.tertiary

/** Five stars showing a rating from 0 to 5, rounded to the nearest half star. Read-only. */
@Composable
fun RatingStars(rating: Double, modifier: Modifier = Modifier, starSize: Dp = 16.dp) {
    val halves = Math.round(rating.coerceIn(0.0, 5.0) * 2).toInt()
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = "Rated ${formatRating(rating)} out of 5" }) {
        for (star in 1..5) {
            val filled = halves >= star * 2 - 1
            val icon = when {
                halves >= star * 2 -> Icons.Filled.Star
                filled -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }
            Icon(
                icon,
                contentDescription = null,
                tint = if (filled) starColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

/** Five stars to tap when rating someone. [rating] is 0 when nothing is chosen yet. */
@Composable
fun StarRatingInput(rating: Int, onRatingChange: (Int) -> Unit, modifier: Modifier = Modifier, starSize: Dp = 40.dp) {
    Row(modifier.selectableGroup()) {
        for (star in 1..5) {
            val filled = star <= rating
            Icon(
                if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "$star ${if (star == 1) "star" else "stars"}",
                tint = if (filled) starColor else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .selectable(selected = star == rating, role = Role.RadioButton, onClick = { onRatingChange(star) })
                    .padding(4.dp) // a slightly bigger touch target than the star itself
                    .size(starSize)
            )
        }
    }
}

/** A word for each number of stars, shown under the stars while rating. */
fun ratingLabel(stars: Int): String = when (stars) {
    1 -> "Poor"
    2 -> "Fair"
    3 -> "Good"
    4 -> "Very good"
    5 -> "Excellent"
    else -> "Tap a star to rate"
}

/** An average with one decimal, e.g. "4.7". */
fun formatRating(average: Double): String = String.format(Locale.getDefault(), "%.1f", average)
