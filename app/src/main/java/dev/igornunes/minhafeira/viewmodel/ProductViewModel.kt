package dev.igornunes.minhafeira.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.data.ProductTemplate
import dev.igornunes.minhafeira.data.ProductRepository
import dev.igornunes.minhafeira.data.ShoppingTripItem
import dev.igornunes.minhafeira.data.ShoppingTripWithItems
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val history: List<ShoppingTripWithItems> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null
)

enum class ProductInputError {
    EMPTY_NAME,
    INVALID_QUANTITY
}

sealed interface ProductUiEvent {
    data object ProductAdded : ProductUiEvent
    data object ProductUpdated : ProductUiEvent
    data class ProductDeleted(val product: Product) : ProductUiEvent
    data class AllProductsDeleted(val products: List<Product>) : ProductUiEvent
    data class TripCompleted(
        val tripToPrepare: ShoppingTripWithItems?
    ) : ProductUiEvent
    data class NewTripStarted(val productCount: Int) : ProductUiEvent
    data class Error(val message: String) : ProductUiEvent
}

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    val uiState: StateFlow<ProductUiState> = combine(
        repository.products,
        repository.shoppingHistory
    ) { products, history ->
        ProductUiState(
            products = products,
            history = history,
            isLoading = false
        )
    }
        .catch {
            emit(
                ProductUiState(
                    isLoading = false,
                    loadError = "Não foi possível carregar a lista."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProductUiState()
        )

    private val eventChannel = Channel<ProductUiEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    fun addProduct(
        name: String,
        quantityText: String,
        unit: String
    ): ProductInputError? {
        validateProductInput(name, quantityText)?.let { return it }
        val product = validatedProduct(name, quantityText, unit)
            ?: return ProductInputError.INVALID_QUANTITY

        viewModelScope.launch {
            runCatching { repository.insert(product) }
                .onSuccess { eventChannel.send(ProductUiEvent.ProductAdded) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível adicionar o produto.")
                    )
                }
        }
        return null
    }

    fun updateProduct(
        product: Product,
        name: String,
        quantityText: String,
        unit: String
    ): ProductInputError? {
        validateProductInput(name, quantityText)?.let { return it }
        val updatedProduct = validatedProduct(
            name = name,
            quantityText = quantityText,
            unit = unit,
            id = product.id,
            purchased = product.purchased
        ) ?: return ProductInputError.INVALID_QUANTITY

        viewModelScope.launch {
            runCatching { repository.update(updatedProduct) }
                .onSuccess { eventChannel.send(ProductUiEvent.ProductUpdated) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível salvar as alterações.")
                    )
                }
        }
        return null
    }

    fun setPurchased(product: Product, purchased: Boolean) {
        viewModelScope.launch {
            runCatching { repository.update(product.copy(purchased = purchased)) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível atualizar o produto.")
                    )
                }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            runCatching { repository.delete(product) }
                .onSuccess { eventChannel.send(ProductUiEvent.ProductDeleted(product)) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível excluir o produto.")
                    )
                }
        }
    }

    fun restoreProducts(products: List<Product>) {
        viewModelScope.launch {
            runCatching { repository.insertAll(products) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível desfazer a exclusão.")
                    )
                }
        }
    }

    fun deleteAllProducts() {
        val deleted = uiState.value.products
        viewModelScope.launch {
            runCatching { repository.deleteAll() }
                .onSuccess { eventChannel.send(ProductUiEvent.AllProductsDeleted(deleted)) }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível excluir todos os produtos.")
                    )
                }
        }
    }

    fun completeCurrentTrip(
        prepareAfterCompletion: Boolean,
        tripRequestedForReuse: ShoppingTripWithItems? = null
    ) {
        viewModelScope.launch {
            runCatching { repository.completeCurrentTrip() }
                .onSuccess { completedTrip ->
                    if (completedTrip == null) {
                        eventChannel.send(
                            ProductUiEvent.Error("Sua feira atual está vazia.")
                        )
                    } else {
                        val tripToPrepare = if (prepareAfterCompletion) {
                            tripRequestedForReuse ?: completedTrip
                        } else {
                            null
                        }
                        eventChannel.send(ProductUiEvent.TripCompleted(tripToPrepare))
                    }
                }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível concluir a feira.")
                    )
                }
        }
    }

    fun startNextTrip(
        selectedItems: List<ShoppingTripItem>,
        quantities: Map<Long, String>
    ): Set<Long> {
        val invalidItemIds = selectedItems
            .filter { item -> parseQuantity(quantities[item.id].orEmpty()) == null }
            .mapTo(mutableSetOf(), ShoppingTripItem::id)
        if (invalidItemIds.isNotEmpty()) return invalidItemIds

        val templates = selectedItems
            .map { item ->
                ProductTemplate(
                    name = item.name,
                    quantity = parseQuantity(quantities.getValue(item.id))!!,
                    unit = item.unit
                )
            }
            .distinctBy { it.name.trim().lowercase() }

        viewModelScope.launch {
            runCatching { repository.startNewTrip(templates) }
                .onSuccess { started ->
                    if (started) {
                        eventChannel.send(
                            ProductUiEvent.NewTripStarted(templates.size)
                        )
                    } else {
                        eventChannel.send(
                            ProductUiEvent.Error(
                                "Já existe uma feira em andamento. Ela foi preservada."
                            )
                        )
                    }
                }
                .onFailure {
                    eventChannel.send(
                        ProductUiEvent.Error("Não foi possível preparar a próxima feira.")
                    )
                }
        }
        return emptySet()
    }

    private fun validatedProduct(
        name: String,
        quantityText: String,
        unit: String,
        id: Int = 0,
        purchased: Boolean = false
    ): Product? {
        val quantity = parseQuantity(quantityText) ?: return null
        if (name.isBlank()) return null

        return Product(
            id = id,
            name = name.trim(),
            purchased = purchased,
            unit = unit.ifBlank { "un" },
            quantity = quantity
        )
    }

    class Factory(
        private val repository: ProductRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProductViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel desconhecido: ${modelClass.name}")
        }
    }
}

internal fun validateProductInput(
    name: String,
    quantityText: String
): ProductInputError? = when {
    name.isBlank() -> ProductInputError.EMPTY_NAME
    parseQuantity(quantityText) == null -> ProductInputError.INVALID_QUANTITY
    else -> null
}

internal fun parseQuantity(value: String): Double? {
    val quantity = value.trim().replace(',', '.').toDoubleOrNull()
    return quantity?.takeIf { it.isFinite() && it > 0 }
}

/** Produtos já usados em feiras anteriores, do mais recente para o mais antigo, sem repetir nomes. */
internal fun buildSuggestions(history: List<ShoppingTripWithItems>): List<ProductTemplate> =
    history
        .sortedByDescending { it.trip.completedAt }
        .flatMap { it.orderedItems }
        .distinctBy { it.name.trim().lowercase() }
        .map { ProductTemplate(it.name.trim(), it.quantity, it.unit) }
