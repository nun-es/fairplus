package dev.igornunes.minhafeira.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val purchased: Boolean = false,
    val unit: String = "un",
    val quantity: Double = 1.0,
)
