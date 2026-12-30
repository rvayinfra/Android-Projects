package com.example.adminapp.utils

import android.util.Patterns

object Validation {
    const val PIN_CODE_LENGTH = 6
    const val MOBILE_LENGTH = 10

    fun isEmail(value: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()

    fun isMobile(value: String): Boolean =
        value.length == MOBILE_LENGTH && value.all { it.isDigit() }

    /** A 10 digit mobile or landline number, or 11 digits when it starts with 0 (0 + area code). */
    fun isPhone(value: String): Boolean =
        value.all { it.isDigit() } && value.length == phoneLength(value)

    fun isPinCode(value: String): Boolean =
        value.length == PIN_CODE_LENGTH && value.all { it.isDigit() }

    /** Keeps the digits of a mobile or landline number, up to its full length. */
    fun phoneDigits(input: String): String {
        val digits = input.filter { it.isDigit() }
        return digits.take(phoneLength(digits))
    }

    private fun phoneLength(digits: String) =
        if (digits.startsWith("0")) MOBILE_LENGTH + 1 else MOBILE_LENGTH
}
