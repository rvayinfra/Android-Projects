package com.example.mapapplication.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mapapplication.databinding.PlaceholderItemRowBinding
import com.example.mapapplication.model.childitems.PlaceHolderData
import com.example.mapapplication.viewmodel.HomeViewModel


class PlaceHolderViewAdapter(private val viewModel: HomeViewModel): RecyclerView.Adapter<PlaceHolderViewAdapter.MyViewHolder>() {
    var items = ArrayList<PlaceHolderData>()

    fun setPlaceHolderDataList(data :  ArrayList<PlaceHolderData>) {
        this.items = data
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = PlaceholderItemRowBinding.inflate(layoutInflater, parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bind(items[position], viewModel)
        holder.binding.mainImage.setOnClickListener {
        }
    }
    override fun getItemCount(): Int {
        return items.size
    }
    class MyViewHolder(val binding: PlaceholderItemRowBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(data: PlaceHolderData, viewModel: HomeViewModel) {
            binding.placeholderData = data
            binding.viewModel = viewModel
            binding.executePendingBindings()
        }
    }
}