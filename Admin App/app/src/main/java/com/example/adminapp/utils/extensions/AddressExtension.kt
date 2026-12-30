package com.example.adminapp.utils.extensions

import com.example.adminapp.model.response.Address

/** One-line address. Parts the first line already contains are not repeated. */
fun Address.fullAddress(): String {
    var text = listOfNotNull(line1, line2?.toString())
        .filter { it.isNotBlank() }
        .joinToString(", ") { it.trim().trimEnd(',') }

    fun append(part: String?, separator: String) {
        val value = part?.trim().orEmpty()
        if (value.isEmpty() || text.contains(value, ignoreCase = true)) return
        text = if (text.isEmpty()) value else text + separator + value
    }
    append(district, ", ")
    append(state, ", ")
    append(pincode, " ")
    append(country, ", ")
    return text
}
