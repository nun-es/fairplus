package dev.igornunes.minhafeira.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert
    suspend fun insert(product: Product)

    @Insert
    suspend fun insertAll(products: List<Product>)

    @Query("SELECT * FROM products ORDER BY purchased ASC, id DESC")
    fun getAll(): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY purchased ASC, id DESC")
    suspend fun getAllOnce(): List<Product>

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("DELETE FROM products")
    suspend fun deleteAll()
}
