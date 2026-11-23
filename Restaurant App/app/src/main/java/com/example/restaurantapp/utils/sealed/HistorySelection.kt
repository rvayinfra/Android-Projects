package com.example.restaurantapp.utils.sealed

import java.time.LocalDate
import java.time.YearMonth

sealed class HistorySelection {
    data class Day(val date: LocalDate) : HistorySelection()
    data class Month(val yearMonth: YearMonth) : HistorySelection()
    data class Range(val start: LocalDate, val end: LocalDate) : HistorySelection()
}