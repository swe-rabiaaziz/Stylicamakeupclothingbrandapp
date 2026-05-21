package com.example.stylicamakeupclothingbrandapp.data.models

data class User(
    val id: Int? = null,
    val username: String,
    val password: String,
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "",
    val phone: String = "",
    val address: String = "",
    val domain: String = "",
    val dateOfRegistration: String = "",
    val role: String = "user"
)