package com.example.adminapp.utils.enums

/** Tabs on Home, in the order shown. */
enum class HomeTab(val title: String) {
    PENDING("Pending"),
    APPROVED("Approved"),

    /** Menu submitted, waiting to be proofread. See ReviewStore. */
    REVIEW("Review"),
    ONBOARDED("Onboarded")
}
