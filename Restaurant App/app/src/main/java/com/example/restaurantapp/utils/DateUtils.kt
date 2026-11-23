package com.example.restaurantapp.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.*
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
object DateUtils {

    private val formatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .withZone(ZoneOffset.UTC)

    /** Used by TodayViewModel */
    fun todayUtcRange(): Pair<String, String> {
        val today = LocalDate.now(ZoneOffset.UTC)
        return dateUtcRange(today, today)
    }

    /** Generic – used by ReportViewModel */
    fun dateUtcRange(
        start: LocalDate,
        end: LocalDate
    ): Pair<String, String> {

        val from = start
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()

        val to = end
            .atTime(23, 59, 59, 999_000_000)
            .atZone(ZoneOffset.UTC)
            .toInstant()

        return formatter.format(from) to formatter.format(to)
    }
}
/*
object DateUtils {

    private val formatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .withZone(ZoneOffset.UTC)

    fun todayUtcRange(): Pair<String, String> {
        val today = LocalDate.now(ZoneOffset.UTC)

        val from = today.atStartOfDay(ZoneOffset.UTC).toInstant()
        val to = today.atTime(23, 59, 59, 999_000_000)
            .atZone(ZoneOffset.UTC)
            .toInstant()

        return formatter.format(from) to formatter.format(to)
    }
}*/
