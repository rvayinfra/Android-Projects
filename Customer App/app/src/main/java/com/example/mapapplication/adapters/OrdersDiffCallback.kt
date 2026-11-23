package com.example.mapapplication.adapters

import androidx.recyclerview.widget.DiffUtil
import com.example.mapapplication.model.responses.OrdersListItem

class OrdersDiffCallback : DiffUtil.ItemCallback<OrdersListItem>() {

    override fun areItemsTheSame(
        oldItem: OrdersListItem,
        newItem: OrdersListItem
    ): Boolean {
        return oldItem.orderId == newItem.orderId
    }

    override fun areContentsTheSame(
        oldItem: OrdersListItem,
        newItem: OrdersListItem
    ): Boolean {
        return oldItem == newItem
    }
}