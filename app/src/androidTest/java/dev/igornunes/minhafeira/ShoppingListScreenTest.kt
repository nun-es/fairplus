package dev.igornunes.minhafeira

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.sqlite.driver.AndroidSQLiteDriver
import dev.igornunes.minhafeira.data.AppDatabase
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.data.ProductRepository
import dev.igornunes.minhafeira.ui.ShoppingListScreen
import dev.igornunes.minhafeira.ui.theme.MinhaFeiraTheme
import dev.igornunes.minhafeira.viewmodel.ProductViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ShoppingListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder<AppDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        val viewModel = ProductViewModel(ProductRepository(database))

        composeRule.setContent {
            MinhaFeiraTheme {
                ShoppingListScreen(viewModel)
            }
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addPurchaseEditAndDeleteProduct() {
        composeRule.onNodeWithTag("open_add_product").performClick()
        composeRule.onNodeWithTag("add_product_name").performTextReplacement("Arroz")
        composeRule.onNodeWithTag("add_product_quantity").performTextReplacement("2,5")
        composeRule.onNodeWithTag("add_unit_selector").performClick()
        composeRule.onNodeWithText("Quilograma (kg)").performClick()
        composeRule.onNodeWithTag("add_product").performClick()

        waitForText("Arroz")
        val productId = runBlocking { database.productDao().getAll().first().single().id }

        scrollToTag("purchased_$productId")
        composeRule.onNodeWithTag("purchased_$productId").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { database.productDao().getAll().first().single().purchased }
        }

        openRowMenu(productId)
        composeRule.onNodeWithTag("edit_$productId").performClick()
        composeRule.onNodeWithTag("edit_product_name")
            .performTextReplacement("Arroz integral")
        composeRule.onNodeWithTag("edit_product_quantity").performTextReplacement("3")
        composeRule.onNodeWithTag("save_product").performClick()
        waitForText("Arroz integral")

        val edited = runBlocking { database.productDao().getAll().first().single() }
        check(edited.quantity == 3.0 && edited.unit == "kg" && edited.purchased)

        openRowMenu(productId)
        composeRule.onNodeWithTag("delete_$productId").performClick()
        composeRule.onNodeWithTag("confirm_delete").performClick()
        composeRule.onNodeWithText("Sua lista está vazia").assertIsDisplayed()
        check(runBlocking { database.productDao().getAll().first().isEmpty() })
    }

    @Test
    fun deleteAllProductsAfterConfirmation() {
        runBlocking {
            database.productDao().insert(
                Product(name = "Arroz", quantity = 2.0, unit = "kg")
            )
            database.productDao().insert(
                Product(name = "Leite", quantity = 3.0, unit = "L")
            )
        }
        waitForText("Arroz")
        waitForText("Leite")

        composeRule.onNodeWithTag("trip_menu").performClick()
        composeRule.onNodeWithTag("delete_all_products").performClick()
        composeRule.onNodeWithTag("confirm_delete_all").performClick()

        composeRule.onNodeWithText("Sua lista está vazia").assertIsDisplayed()
        check(runBlocking { database.productDao().getAll().first().isEmpty() })
    }

    @Test
    fun completeHistoryAndReuseSelectedProducts() {
        runBlocking {
            database.productDao().insert(
                Product(
                    name = "Arroz",
                    purchased = true,
                    quantity = 2.0,
                    unit = "kg"
                )
            )
            database.productDao().insert(
                Product(name = "Leite", quantity = 3.0, unit = "L")
            )
        }
        waitForText("Arroz")
        scrollToTag("complete_trip")
        composeRule.onNodeWithTag("complete_trip").performClick()
        composeRule.onNodeWithTag("confirm_complete_trip").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { database.shoppingTripDao().observeHistory().first().size == 1 }
        }
        val savedTrip = runBlocking {
            database.shoppingTripDao().observeHistory().first().single()
        }
        val savedArroz = savedTrip.items.single { it.name == "Arroz" }
        val savedLeite = savedTrip.items.single { it.name == "Leite" }

        composeRule.onNodeWithTag("open_history").performClick()
        composeRule.onNodeWithTag("history_trip_${savedTrip.trip.id}").performClick()
        composeRule.onNodeWithTag("reuse_item_${savedLeite.id}").performClick()
        composeRule.onNodeWithTag("reuse_quantity_${savedArroz.id}")
            .performTextReplacement("1,5")
        composeRule.onNodeWithTag("start_next_trip").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { database.productDao().getAllOnce().size == 1 }
        }
        val reusedProduct = runBlocking { database.productDao().getAllOnce().single() }
        check(reusedProduct.name == "Arroz")
        check(reusedProduct.quantity == 1.5)
        check(reusedProduct.unit == "kg")
        check(!reusedProduct.purchased)

        val unchangedHistory = runBlocking {
            database.shoppingTripDao().observeHistory().first().single()
        }
        check(unchangedHistory.items.single { it.name == "Arroz" }.quantity == 2.0)
        check(unchangedHistory.items.single { it.name == "Arroz" }.purchased)

        composeRule.onNodeWithTag("tab_current").performClick()
        scrollToTag("prepare_next_trip")
        composeRule.onNodeWithTag("prepare_next_trip").performClick()
        composeRule.onNodeWithText("Continuar minha feira").assertIsDisplayed().performClick()
        check(runBlocking { database.productDao().getAllOnce().single().name == "Arroz" })
    }

    @Test
    fun largeShoppingListScrollsToEveryItemAndActions() {
        val manyProducts = (1..120).map { index ->
            Product(
                name = "Produto $index com nome grande para validar o cartão",
                quantity = index.toDouble(),
                unit = "un"
            )
        }
        runBlocking { database.productDao().insertAll(manyProducts) }

        val firstInsertedId = runBlocking {
            database.productDao().getAllOnce().minBy(Product::id).id
        }
        scrollToTag("purchased_$firstInsertedId")
        composeRule.onNodeWithTag("purchased_$firstInsertedId").assertIsDisplayed()

        scrollToTag("complete_trip")
        composeRule.onNodeWithTag("complete_trip").assertIsDisplayed()
    }

    private fun waitForText(text: String) {
        composeRule.onNodeWithTag("shopping_list").performScrollToNode(hasText(text))
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun openRowMenu(productId: Int) {
        scrollToTag("more_$productId")
        composeRule.onNodeWithTag("more_$productId").performClick()
    }

    private fun scrollToTag(tag: String) {
        composeRule.onNodeWithTag("shopping_list").performScrollToNode(hasTestTag(tag))
    }
}
