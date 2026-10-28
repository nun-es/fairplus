package com.example.plusfair.data

data class Product(
    val id: Int = 0,
    val name: String,
    val purchased: Boolean = false,
    val unit: String = "un",
    val quantity: Double = 1.0,
)
