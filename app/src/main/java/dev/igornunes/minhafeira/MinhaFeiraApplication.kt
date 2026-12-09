package dev.igornunes.minhafeira

import android.app.Application
import dev.igornunes.minhafeira.data.AppDatabase
import dev.igornunes.minhafeira.data.ProductRepository

class MinhaFeiraApplication : Application() {
    private val database by lazy { AppDatabase.getInstance(this) }

    val productRepository by lazy { ProductRepository(database) }
}
