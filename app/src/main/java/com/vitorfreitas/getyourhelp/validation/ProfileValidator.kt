package com.vitorfreitas.getyourhelp.validation

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/**
 * Checks for the profile forms (personal information, password) and reviews.
 * Each function returns an error message to show under the field, or null when the value is fine.
 * Plain Kotlin (no Android classes).
 */
object ProfileValidator {
    const val MAX_ADDRESS_LENGTH = 150
    const val MAX_REVIEW_LENGTH = 500

    /** Digits with optional spaces, dashes, brackets and a leading +, e.g. "+353 87 123 4567". */
    private val phonePattern = Regex("^\\+?[0-9 ()-]+$")

    /** Optional. When given, it must look like a phone number with 7 to 15 digits. */
    fun phone(value: String): String? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return null
        val digits = trimmed.count { it.isDigit() }
        return when {
            !phonePattern.matches(trimmed) -> "Use only digits, spaces and an optional + at the start."
            digits !in 7..15 -> "Enter a phone number with 7 to 15 digits."
            else -> null
        }
    }

    /** Optional, up to [MAX_ADDRESS_LENGTH] characters. */
    fun address(value: String): String? =
        if (value.trim().length > MAX_ADDRESS_LENGTH) "Use at most $MAX_ADDRESS_LENGTH characters." else null

    fun currentPassword(value: String): String? =
        if (value.isEmpty()) "Enter your current password." else null

    /** The usual new-password rules, and it must differ from the current one. */
    fun changedPassword(current: String, new: String): String? =
        AuthValidator.newPassword(new) ?: if (new == current) "Choose a password different from your current one." else null

    fun reviewRating(stars: Int): String? = if (stars !in 1..5) "Tap a star to rate." else null

    fun reviewComment(value: String): String? =
        if (value.trim().length > MAX_REVIEW_LENGTH) "Use at most $MAX_REVIEW_LENGTH characters." else null
}
