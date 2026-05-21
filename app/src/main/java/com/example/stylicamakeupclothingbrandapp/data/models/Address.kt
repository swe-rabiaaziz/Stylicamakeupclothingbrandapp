package com.example.stylicamakeupclothingbrandapp.data.models

data class Address(
    val id: String,
    val fullName: String,
    val phone: String,
    val addressLine1: String,
    val addressLine2: String? = null,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val type: String = "Home",
    val isDefault: Boolean = false,
    val deliveryInstructions: String? = null
)