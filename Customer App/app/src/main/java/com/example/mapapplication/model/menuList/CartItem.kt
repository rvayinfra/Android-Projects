package com.example.mapapplication.model.menuList

import com.example.mapapplication.model.childitems.ItemList
import com.example.mapapplication.utility.PlateType

/*data class CartItem(
    val item: ItemList?,
    var quantity: Int,
    val plateType: PlateType = PlateType.FULL
)*/

data class CartItem(
    val item: ItemList?,
    var quantity: Int,
    val plateType: PlateType = PlateType.FULL
) {

    fun unitPrice(): Double {
        val food = item ?: return 0.0

        return when (plateType) {
            PlateType.FULL -> food.price ?: 0.0
            PlateType.HALF -> {
                if (food.isHalfPlateEnabled)
                    food.halfPlatePrice ?: 0.0
                else
                    food.price ?: 0.0
            }
        }
    }

    fun rowTotal(): Double {
        return unitPrice() * quantity
    }
}
