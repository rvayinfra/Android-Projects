package com.example.mapapplication.adapters

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mapapplication.databinding.RecyclerviewRowBinding
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.viewmodel.HomeViewModel
import com.example.mapapplication.R

class RecyclerViewAdapter(private val viewModel: HomeViewModel) :
    ListAdapter<RecyclerData, RecyclerViewAdapter.MyViewHolder>(RecyclerDataDiffCallback()) {

     var selectedItemId: String? = null

    /*fun setDataList(data: List<RecyclerData>, selectedId: String? = null) {
        this.selectedItemId = selectedId
        submitList(data) // ✅ Only changed items will be redrawn
    }*/

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = RecyclerviewRowBinding.inflate(layoutInflater, parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, viewModel)

        // Highlight selected item
        val isSelected = item.id == selectedItemId
        holder.binding.root.setBackgroundColor(
            ContextCompat.getColor(
                holder.itemView.context,
                if (isSelected) R.color.yellow else R.color.white
            )
        )
        /*holder.binding.root.setBackgroundColor(
            ContextCompat.getColor(
                holder.itemView.context,
                if (item.id == selectedItemId) R.color.yellow else R.color.white
            )
        )*/

        holder.binding.parentLayout.setOnClickListener {
            viewModel.onRestaurantClicked(item)
        }
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            val item = getItem(position)
            val bundle = payloads[0] as? Bundle
            val eta = bundle?.getString("estimatedTime")
            if (eta != null) {
                // 👇 Replace with your actual view ID for ETA TextView
                holder.binding.timeDuration.text = eta
            }
        } else {
            // Fallback to full bind
            onBindViewHolder(holder, position)
        }
    }

    class MyViewHolder(val binding: RecyclerviewRowBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(data: RecyclerData, viewModel: HomeViewModel) {
           /* binding.recyclerData = data
            binding.viewModel = viewModel
            binding.timeDuration.text = data.estimatedTime
            binding.executePendingBindings()
            Log.d("RecyclerView", "Binding view for item: ${data.name}")*/

            val binding = this.binding

            // Manually set all fields
            binding.blueFoxText.text = data.name
            binding.restaurantAddress.text = data.address
            binding.offers.text = data.description
            binding.timeDuration.text = data.estimatedTime

            data.image?.let {
                binding.mainImage.setImageBitmap(it)
            }

            // Set heart icon
            val heartIcon = if (data.isFavorite) R.drawable.red_heart else R.drawable.white_border_heart
            binding.heartIcon.setImageResource(heartIcon)

            // Handle heart click
            binding.heartIcon.setOnClickListener {
                viewModel.onHeartClick(data)
            }

        }
    }
}

/*
class RecyclerViewAdapter(private val viewModel: HomeViewModel): RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder>() {
    var items = ArrayList<RecyclerData>()
    private var selectedItemId: String? = null

    fun setDataList(data :  ArrayList<RecyclerData>, selectedId: String? = null) {
        //this.items = data
        this.items.clear()
        this.items.addAll(data)
        this.selectedItemId = selectedId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = RecyclerviewRowBinding.inflate(layoutInflater, parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = items[position]
        holder.bind(items[position], viewModel)

        // Highlight selected item
        if (item.id == selectedItemId) {
            holder.binding.root.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.yellow)
            )
        } else {
            holder.binding.root.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, R.color.white)
            )
        }

        holder.binding.mainImage.setOnClickListener {
            viewModel.onRestaurantClicked(items[position])
        }
    }
    override fun getItemCount(): Int {
        return items.size
    }
    class MyViewHolder(val binding: RecyclerviewRowBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(data: RecyclerData, viewModel: HomeViewModel) {
            binding.recyclerData = data
            binding.viewModel = viewModel
            binding.executePendingBindings()
        }
    }
}*/
