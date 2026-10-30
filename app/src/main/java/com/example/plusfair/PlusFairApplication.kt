package com.example.plusfair

import android.app.Application
import com.example.plusfair.data.AppDatabase
import com.example.plusfair.data.ProductRepository

class PlusFairApplication : Application() {
    private val database by lazy { AppDatabase.getInstance(this) }

    val productRepository by lazy { ProductRepository(database) }
}
