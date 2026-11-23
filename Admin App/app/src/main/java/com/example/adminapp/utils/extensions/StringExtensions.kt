package com.example.adminapp.utils.extensions

fun String?.toggleYesNo(): String = if (this.equals("YES", ignoreCase = true)) "NO" else "YES"
