package com.example.stylicamakeupclothingbrandapp.data.models

data class CartItem(
    val product: Product,
    var quantity: Int = 1
)