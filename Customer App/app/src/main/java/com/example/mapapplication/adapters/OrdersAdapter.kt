package com.example.mapapplication.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mapapplication.model.responses.OrdersListItem
import com.example.mapapplication.R
import com.example.mapapplication.databinding.ItemOrderHistoryBinding

class OrdersAdapter :
    ListAdapter<OrdersListItem, OrdersAdapter.OrdersViewHolder>(OrdersDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdersViewHolder {
        val binding = ItemOrderHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrdersViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrdersViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OrdersViewHolder(private val binding: ItemOrderHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var isExpanded = false

        fun bind(order: OrdersListItem) {

            when (order.orderStatus?.lowercase()) {

                "completed" -> {
                    binding.tvStatus.text = "COMPLETED"
                    binding.tvStatus.setTextColor(Color.parseColor("#1B5E20"))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_delivered)
                }

                "cancelled" -> {
                    binding.tvStatus.text = "CANCELLED"
                    binding.tvStatus.setTextColor(Color.parseColor("#B71C1C"))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                }

                "accepted" -> {
                    binding.tvStatus.text = "ACCEPTED"
                    binding.tvStatus.setTextColor(Color.parseColor("#E65100"))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_accepted)
                }

                else -> {
                    binding.tvStatus.text = order.orderStatus
                    binding.tvStatus.setBackgroundColor(Color.BLACK)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                }
            }

            binding.tvRestaurant.text = order.businessName
            //binding.tvOrderId.text = order.createdDateTime
            //binding.tvStatus.text = order.orderStatus
            binding.tvPrice.text = "₹${String.format("%.1f", order.finalPrice)}"

            val items = order.items?.filterNotNull() ?: emptyList()

            if (items.size > 2) {

                if (isExpanded) {


                    binding.tvItems.maxLines = Int.MAX_VALUE
                    binding.tvItems.ellipsize = null


                    // Show all items vertically
                    binding.tvItems.text = items.joinToString("\n") {
                        "${it.quantity ?: 0} x ${it.name ?: ""}"
                    }
                    binding.tvMore.text = "Show less"
                } else {
                    // Show only first 2
                    val firstTwo = items.take(2)
                    binding.tvItems.text = firstTwo.joinToString("\n") {
                        "${it.quantity ?: 0} x ${it.name ?: ""}"
                    }

                    val remaining = items.size - 2
                    binding.tvMore.text = "+$remaining more"
                }

                binding.tvMore.visibility = View.VISIBLE

            } else {
                // Less than 2 items → no "more"
                binding.tvItems.text = items.joinToString("\n") {
                    "${it.quantity ?: 0} x ${it.name ?: ""}"
                }
                binding.tvMore.visibility = View.GONE
            }

            binding.tvMore.setOnClickListener {
                isExpanded = !isExpanded
                bind(order)   // rebind to refresh UI
            }
        }
    }
}