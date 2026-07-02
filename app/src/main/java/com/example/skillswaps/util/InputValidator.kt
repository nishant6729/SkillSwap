package com.example.skillswaps.util

import android.util.Patterns

/**
 * Utility object for input validation across forms.
 */
object InputValidator {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    fun getPasswordStrength(password: String): PasswordStrength {
        if (password.length < 6) return PasswordStrength.WEAK
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }

        val score = listOf(hasUpperCase, hasLowerCase, hasDigit, hasSpecial, password.length >= 8)
            .count { it }

        return when {
            score >= 4 -> PasswordStrength.STRONG
            score >= 3 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
    }

    fun isValidPhone(phone: String): Boolean {
        return phone.length >= 10 && phone.all { it.isDigit() || it == '+' || it == '-' || it == ' ' }
    }

    fun isValidName(name: String): Boolean {
        return name.isNotBlank() && name.length >= 2
    }

    fun isDescriptionValid(description: String, minWords: Int = 50, maxWords: Int = 100): DescriptionValidation {
        val words = description.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            words.size < minWords -> DescriptionValidation.TooShort(words.size, minWords)
            words.size > maxWords -> DescriptionValidation.TooLong(words.size, maxWords)
            else -> DescriptionValidation.Valid(words.size)
        }
    }

    enum class PasswordStrength { WEAK, MEDIUM, STRONG }

    sealed class DescriptionValidation {
        data class Valid(val wordCount: Int) : DescriptionValidation()
        data class TooShort(val wordCount: Int, val minimum: Int) : DescriptionValidation()
        data class TooLong(val wordCount: Int, val maximum: Int) : DescriptionValidation()
    }
}
