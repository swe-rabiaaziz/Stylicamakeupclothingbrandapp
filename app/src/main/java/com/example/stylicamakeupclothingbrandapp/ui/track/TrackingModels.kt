package com.example.stylicamakeupclothingbrandapp.ui.track

import androidx.compose.ui.graphics.vector.ImageVector

data class OrderTrackingData(
    val orderId: String,
    val orderDate: java.util.Date,
    val estimatedDelivery: java.util.Date,
    val totalAmount: Double,
    val itemCount: Int,
    val shippingAddress: String,
    val trackingNumber: String
)

data class TrackingStep(
    val title: String,
    val subtitle: String,
    val time: String,
    val icon: ImageVector,
    val isCompleted: Boolean,
    val isActive: Boolean
)