package com.example.mapapplication.model.data

data class PaymentDetails(
    val subTotal: Double,
    val cgst: Double,
    val sgst: Double,
    val totalAmount: Double
)