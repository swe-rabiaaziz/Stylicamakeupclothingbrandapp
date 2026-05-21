package com.example.stylicamakeupclothingbrandapp.data.models

data class Announcement(
    val id: Int? = null,
    val title: String,
    val description: String,
    val date: String,
    val type: String
)

data class ServiceCompany(
    val id: Int? = null,
    val name: String,
    val type: String,
    val address: String = "",
    val phone: String = ""
)

data class Employee(
    val id: Int? = null,
    val firstName: String,
    val lastName: String,
    val role: String,
    val dateJoined: String
)

data class PaymentRecord(
    val id: Int? = null,
    val orderId: String,
    val userId: String,
    val amount: Double,
    val date: String,
    val method: String,
    val status: String
)
