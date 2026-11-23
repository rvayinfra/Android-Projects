package com.example.mapapplication.model.menuList

import com.example.mapapplication.model.childitems.ItemList

data class GroupedCartItem(
    val item: ItemList?,
    val halfQuantity: Double = 0.0,
    val fullQuantity: Double = 0.0
){
    val totalQuantity get() = halfQuantity + fullQuantity

    fun totalPrice(): Double {
        val halfPrice = (item?.price ?: 0.0)as Double * halfQuantity
        val fullPrice = (item?.price ?: 0.0)as Double * fullQuantity
        return halfPrice + fullPrice
    }
    }