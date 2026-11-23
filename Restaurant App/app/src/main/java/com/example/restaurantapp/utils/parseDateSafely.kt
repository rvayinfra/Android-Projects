package com.example.restaurantapp.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
fun parseDateSafely(value: String): LocalDate {
    val formatters = listOf(
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd")
    )

    for (formatter in formatters) {
        try {
            return LocalDate.parse(value, formatter)
        } catch (_: Exception) { }
    }

    throw IllegalArgumentException("Unsupported date format: $value")
}