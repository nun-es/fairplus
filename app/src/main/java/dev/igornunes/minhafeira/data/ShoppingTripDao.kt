package dev.igornunes.minhafeira.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingTripDao {
    @Insert
    suspend fun insertTrip(trip: ShoppingTrip): Long

    @Insert
    suspend fun insertItems(items: List<ShoppingTripItem>): List<Long>

    @Transaction
    @Query("SELECT * FROM shopping_trips ORDER BY completedAt DESC, id DESC")
    fun observeHistory(): Flow<List<ShoppingTripWithItems>>

    @Transaction
    @Query("SELECT * FROM shopping_trips WHERE id = :tripId LIMIT 1")
    suspend fun getTrip(tripId: Long): ShoppingTripWithItems?
}
