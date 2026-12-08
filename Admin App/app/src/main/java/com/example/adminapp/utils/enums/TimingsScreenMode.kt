package com.example.adminapp.utils.enums

enum class TimingsScreenMode {
    /** Step in the create-restaurant flow: saves everything, then goes to Overview. */
    ONBOARDING,

    /** Opened from an existing restaurant's Profile tab: saves only what changed, then goes back. */
    EDIT
}
