package com.example.mapapplication.adapters

import android.os.Bundle
import androidx.recyclerview.widget.DiffUtil
import com.example.mapapplication.model.childitems.RecyclerData

class RecyclerDataDiffCallback : DiffUtil.ItemCallback<RecyclerData>() {
    override fun areItemsTheSame(oldItem: RecyclerData, newItem: RecyclerData): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: RecyclerData, newItem: RecyclerData): Boolean {
        return oldItem == newItem
    }

    override fun getChangePayload(oldItem: RecyclerData, newItem: RecyclerData): Any? {
        return if (oldItem.estimatedTime != newItem.estimatedTime) {
            Bundle().apply { putString("estimatedTime", newItem.estimatedTime) }
        } else {
            null
        }
    }
}