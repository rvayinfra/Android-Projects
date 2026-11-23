package com.example.mapapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mapapplication.model.data.OrderedItem
import com.example.mapapplication.R

class OrderedItemsAdapter(
    private val items: List<OrderedItem>
) : RecyclerView.Adapter<OrderedItemsAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvItemName)
        val details: TextView = view.findViewById(R.id.tvItemDetails)
        val price: TextView = view.findViewById(R.id.tvItemPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ordered_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.name.text = item.itemName
        holder.details.text =
            "${item.plateType} × ${item.quantity}"
        holder.price.text =
            "₹${item.rowTotal}"
    }

    override fun getItemCount() = items.size
}