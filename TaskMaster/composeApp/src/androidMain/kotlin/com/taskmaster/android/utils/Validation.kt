package com.taskmaster.android.utils

object Validation {
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    private const val MIN_PASSWORD_LENGTH = 6
    private const val MAX_TITLE_LENGTH = 100
    private const val MAX_DESCRIPTION_LENGTH = 500

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && emailRegex.matches(email.trim())
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= MIN_PASSWORD_LENGTH
    }

    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }

    fun isValidTaskTitle(title: String): Boolean {
        return title.isNotBlank() && title.length <= MAX_TITLE_LENGTH
    }

    fun isValidTaskDescription(description: String): Boolean {
        return description.length <= MAX_DESCRIPTION_LENGTH
    }
}
