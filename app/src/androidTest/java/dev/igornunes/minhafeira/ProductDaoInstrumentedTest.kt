package dev.igornunes.minhafeira

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.sqlite.driver.AndroidSQLiteDriver
import dev.igornunes.minhafeira.data.AppDatabase
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.data.ProductRepository
import dev.igornunes.minhafeira.data.ProductTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductDaoInstrumentedTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder<AppDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertUpdateAndDeleteProduct() = runBlocking {
        val dao = database.productDao()

        dao.insert(Product(name = "Arroz", quantity = 2.0, unit = "kg"))
        val inserted = dao.getAll().first().single()
        assertEquals("Arroz", inserted.name)
        assertFalse(inserted.purchased)

        dao.update(inserted.copy(purchased = true, quantity = 1.5))
        val updated = dao.getAll().first().single()
        assertTrue(updated.purchased)
        assertEquals(1.5, updated.quantity, 0.0)

        dao.delete(updated)
        assertTrue(dao.getAll().first().isEmpty())

        dao.insert(Product(name = "Leite"))
        dao.insert(Product(name = "Ovos", unit = "dz"))
        dao.deleteAll()
        assertTrue(dao.getAll().first().isEmpty())
    }

    @Test
    fun productPersistsAfterDatabaseIsClosedAndReopened() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val testDatabaseName = "minhafeira-persistence-test.db"
        context.deleteDatabase(testDatabaseName)

        val firstDatabase = persistentTestDatabase(context, testDatabaseName)
        firstDatabase.productDao().insert(
            Product(name = "Leite", quantity = 3.0, unit = "L")
        )
        firstDatabase.close()

        val reopenedDatabase = persistentTestDatabase(context, testDatabaseName)
        val savedProduct = reopenedDatabase.productDao().getAll().first().single()
        assertEquals("Leite", savedProduct.name)
        assertEquals(3.0, savedProduct.quantity, 0.0)
        reopenedDatabase.close()

        context.deleteDatabase(testDatabaseName)
        Unit
    }

    @Test
    fun completionAndReuseAreTransactionalAndHistoryIsImmutable() = runBlocking {
        val repository = ProductRepository(database)
        val dao = database.productDao()
        dao.insert(Product(name = "Arroz", purchased = true, quantity = 2.0, unit = "kg"))
        dao.insert(Product(name = "Leite", purchased = false, quantity = 3.0, unit = "L"))

        val completed = repository.completeCurrentTrip(completedAt = 1_000L)!!
        assertTrue(dao.getAllOnce().isEmpty())
        assertEquals(2, completed.items.size)
        assertTrue(completed.items.single { it.name == "Arroz" }.purchased)
        assertFalse(completed.items.single { it.name == "Leite" }.purchased)
        assertEquals(null, repository.completeCurrentTrip(completedAt = 2_000L))

        val started = repository.startNewTrip(
            listOf(
                ProductTemplate("Arroz", 1.5, "kg"),
                ProductTemplate("Arroz", 4.0, "kg"),
                ProductTemplate("Leite", 2.0, "L")
            )
        )
        assertTrue(started)
        val activeProducts = dao.getAllOnce()
        assertEquals(2, activeProducts.size)
        assertTrue(activeProducts.none(Product::purchased))
        assertEquals(1.5, activeProducts.single { it.name == "Arroz" }.quantity, 0.0)

        assertFalse(repository.startNewTrip(listOf(ProductTemplate("Café", 1.0, "pacote"))))
        assertEquals(2, dao.getAllOnce().size)

        dao.update(activeProducts.single { it.name == "Arroz" }.copy(quantity = 5.0))
        val history = database.shoppingTripDao().observeHistory().first().single()
        assertEquals(2.0, history.items.single { it.name == "Arroz" }.quantity, 0.0)
    }

    @Test
    fun migrationFromVersionOnePreservesExistingProducts() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "minhafeira-migration-test.db"
        context.deleteDatabase(databaseName)

        val legacyDatabase = context.openOrCreateDatabase(
            databaseName,
            Context.MODE_PRIVATE,
            null
        )
        createVersionOneSchema(legacyDatabase)
        legacyDatabase.execSQL(
            "INSERT INTO products (name, purchased, unit, quantity) " +
                "VALUES ('Feijão', 0, 'kg', 1.0)"
        )
        legacyDatabase.version = 1
        legacyDatabase.close()

        val migratedDatabase = persistentTestDatabase(context, databaseName)
        val preserved = migratedDatabase.productDao().getAllOnce().single()
        assertEquals("Feijão", preserved.name)
        assertEquals(1.0, preserved.quantity, 0.0)
        assertTrue(migratedDatabase.shoppingTripDao().observeHistory().first().isEmpty())
        migratedDatabase.close()

        context.deleteDatabase(databaseName)
        Unit
    }

    private fun persistentTestDatabase(
        context: Context,
        name: String
    ): AppDatabase = Room.databaseBuilder<AppDatabase>(context, name)
        .setDriver(AndroidSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    private fun createVersionOneSchema(database: SQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, purchased INTEGER NOT NULL, " +
                "unit TEXT NOT NULL, quantity REAL NOT NULL)"
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS room_master_table " +
                "(id INTEGER PRIMARY KEY, identity_hash TEXT)"
        )
        database.execSQL(
            "INSERT OR REPLACE INTO room_master_table (id, identity_hash) " +
                "VALUES (42, '30e25f9116674386fbdcb4d67c508a14')"
        )
    }
}
