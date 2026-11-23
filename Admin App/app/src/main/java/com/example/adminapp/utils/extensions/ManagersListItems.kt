package com.example.adminapp.utils.extensions

import com.example.adminapp.model.data.Admin
import com.example.adminapp.model.data.Manager
import com.example.adminapp.model.response.AdminBusinessListItem
import com.example.adminapp.model.response.ManagerListItem

fun ManagerListItem.toManager(): Manager? {
    val id = this.id ?: return null
    val name = listOfNotNull(firstName, lastName).joinToString(" ").trim()
    return Manager(
        id = id,
        name = name,
        email = userName,
        mobileNumber = mobileNumber,
        role = roles?.get(0)
    )
}