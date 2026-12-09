package dev.igornunes.minhafeira.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

@Entity(tableName = "shopping_trips")
data class ShoppingTrip(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val completedAt: Long
)

@Entity(
    tableName = "shopping_trip_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingTrip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tripId")]
)
data class ShoppingTripItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tripId: Long,
    val name: String,
    val purchased: Boolean,
    val unit: String,
    val quantity: Double,
    val position: Int
)

data class ShoppingTripWithItems(
    @Embedded
    val trip: ShoppingTrip,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["tripId"]
    )
    val items: List<ShoppingTripItem>
) {
    val orderedItems: List<ShoppingTripItem>
        get() = items.sortedBy(ShoppingTripItem::position)
}

data class ProductTemplate(
    val name: String,
    val quantity: Double,
    val unit: String
)
