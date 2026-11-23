package com.example.mapapplication.adapters

import android.graphics.Bitmap
import android.view.View
import androidx.databinding.BindingAdapter
import com.example.mapapplication.model.childitems.RecyclerData
import com.google.android.material.imageview.ShapeableImageView

@BindingAdapter("bitmapSrc")
fun setBitmapSrc(imageView: ShapeableImageView, bitmap: Bitmap?) {
    bitmap?.let {
        imageView.setImageBitmap(it)
    }
}

@BindingAdapter("isVisibleIfEmpty")
fun View.setVisibleIfEmpty(list: List<RecyclerData>?) {
    visibility = if (list.isNullOrEmpty()) View.VISIBLE else View.GONE
}