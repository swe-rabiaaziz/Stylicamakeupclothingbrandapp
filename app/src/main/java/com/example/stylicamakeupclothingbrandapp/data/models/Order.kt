package com.example.stylicamakeupclothingbrandapp.data.models

data class Order(
    val id: String,
    val userId: Int,
    val status: String,
    val total: Double,
    val date: String
)
