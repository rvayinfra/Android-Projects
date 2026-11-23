package com.example.restaurantapp.utils.enums

enum class BillingFilter(val label: String) {
    Today("Today"),
    Yesterday("Yesterday"),
    ThisWeek("This Week"),
    ThisMonth("This Month"),
    LastMonth("Last Month"),
    ThisYear("This Year"),
    SelectDate("Select Date"),
    DateRange("Date Range")
}