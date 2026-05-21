package com.example.stylicamakeupclothingbrandapp.data.models

data class Product(
    val id: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val price: Double,
    val category: String = "Uncategorized",
    val subCategory: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val dateOfRegistration: String = "",
    var isFavorite: Boolean = false,
    var isApproved: Boolean = false
)