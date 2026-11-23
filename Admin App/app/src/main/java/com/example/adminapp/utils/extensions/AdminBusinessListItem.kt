package com.example.adminapp.utils.extensions

import com.example.adminapp.model.data.Admin
import com.example.adminapp.model.response.AdminBusinessListItem

fun AdminBusinessListItem.toAdmin(): Admin? {
    val id = this.id ?: return null
    val name = listOfNotNull(firstName, lastName).joinToString(" ").trim()
    return Admin(
        id = id,
        name = name,
        email = userName,
        mobileNumber = mobileNumber
    )
}