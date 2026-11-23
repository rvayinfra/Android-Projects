package com.example.restaurantapp.utils.sealed

/*
sealed class SummaryTab(val route: String, val title: String) {
    data object Today : SummaryTab("today", "Today")
    data object Report : SummaryTab("report", "Report")
    data object History : SummaryTab("history", "History")
}*/


enum class SummaryTab(val route: String) {
    Today("today"),
    Report("report"),
    History("history")
}