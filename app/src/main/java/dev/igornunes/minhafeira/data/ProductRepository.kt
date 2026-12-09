package dev.igornunes.minhafeira.data

import kotlinx.coroutines.flow.Flow
import androidx.room3.withWriteTransaction

class ProductRepository(private val database: AppDatabase) {
    private val productDao = database.productDao()
    private val shoppingTripDao = database.shoppingTripDao()

    val products: Flow<List<Product>> = productDao.getAll()
    val shoppingHistory: Flow<List<ShoppingTripWithItems>> =
        shoppingTripDao.observeHistory()

    suspend fun insert(product: Product) {
        productDao.insert(product)
    }

    suspend fun update(product: Product) {
        productDao.update(product)
    }

    suspend fun delete(product: Product) {
        productDao.delete(product)
    }

    suspend fun insertAll(products: List<Product>) {
        productDao.insertAll(products)
    }

    suspend fun deleteAll() {
        productDao.deleteAll()
    }

    suspend fun completeCurrentTrip(
        completedAt: Long = System.currentTimeMillis()
    ): ShoppingTripWithItems? = database.withWriteTransaction {
        val currentProducts = productDao.getAllOnce()
        if (currentProducts.isEmpty()) return@withWriteTransaction null

        val tripId = shoppingTripDao.insertTrip(
            ShoppingTrip(completedAt = completedAt)
        )
        val itemsWithoutIds = currentProducts.mapIndexed { index, product ->
            ShoppingTripItem(
                tripId = tripId,
                name = product.name,
                purchased = product.purchased,
                unit = product.unit,
                quantity = product.quantity,
                position = index
            )
        }
        val itemIds = shoppingTripDao.insertItems(itemsWithoutIds)
        productDao.deleteAll()

        ShoppingTripWithItems(
            trip = ShoppingTrip(id = tripId, completedAt = completedAt),
            items = itemsWithoutIds.mapIndexed { index, item ->
                item.copy(id = itemIds[index])
            }
        )
    }

    suspend fun startNewTrip(templates: List<ProductTemplate>): Boolean =
        database.withWriteTransaction {
            if (productDao.getAllOnce().isNotEmpty()) {
                return@withWriteTransaction false
            }

            val uniqueProducts = templates
                .distinctBy { it.name.trim().lowercase() }
                .map { template ->
                    Product(
                        name = template.name.trim(),
                        quantity = template.quantity,
                        unit = template.unit,
                        purchased = false
                    )
                }
            if (uniqueProducts.isEmpty()) return@withWriteTransaction false

            productDao.insertAll(uniqueProducts)
            true
        }
}
