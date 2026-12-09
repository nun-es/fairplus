package dev.igornunes.minhafeira.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.data.ShoppingTripWithItems
import dev.igornunes.minhafeira.ui.components.CompleteTripDialog
import dev.igornunes.minhafeira.ui.components.PfBottomBar
import dev.igornunes.minhafeira.ui.components.PfTab
import dev.igornunes.minhafeira.ui.components.PrepareNextTripDialog
import dev.igornunes.minhafeira.ui.components.ProductEditorFields
import dev.igornunes.minhafeira.ui.components.ProductSheet
import dev.igornunes.minhafeira.ui.components.UnitPickerDialog
import dev.igornunes.minhafeira.ui.components.unitOptionFor
import dev.igornunes.minhafeira.ui.designsystem.PfAlertDialog
import dev.igornunes.minhafeira.ui.designsystem.PfButton
import dev.igornunes.minhafeira.ui.designsystem.PfButtonStyle
import dev.igornunes.minhafeira.ui.designsystem.PfIcons
import dev.igornunes.minhafeira.ui.designsystem.PfSnackbarHost
import dev.igornunes.minhafeira.ui.screens.CurrentTripScreen
import dev.igornunes.minhafeira.ui.screens.HistoryScreen
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.viewmodel.ProductInputError
import dev.igornunes.minhafeira.viewmodel.ProductUiEvent
import dev.igornunes.minhafeira.viewmodel.ProductViewModel
import dev.igornunes.minhafeira.viewmodel.buildSuggestions
import kotlinx.coroutines.launch

private data class CompletionRequest(
    val prepareNext: Boolean,
    val tripRequestedForReuse: ShoppingTripWithItems? = null
)

@Composable
fun ShoppingListScreen(
    viewModel: ProductViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val suggestionPool = remember(uiState.history) { buildSuggestions(uiState.history) }

    var tab by rememberSaveable { mutableStateOf(PfTab.Current.name) }
    var productName by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unitValue by rememberSaveable { mutableStateOf("un") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var quantityError by rememberSaveable { mutableStateOf(false) }
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var showUnitPicker by rememberSaveable { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isDeletingAll by rememberSaveable { mutableStateOf(false) }
    var completionRequest by remember { mutableStateOf<CompletionRequest?>(null) }
    var tripToPrepare by remember { mutableStateOf<ShoppingTripWithItems?>(null) }
    var isCompleting by rememberSaveable { mutableStateOf(false) }
    var isStartingTrip by rememberSaveable { mutableStateOf(false) }

    val currentTab = PfTab.valueOf(tab)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ProductUiEvent.ProductAdded -> {
                    productName = ""
                    quantity = "1"
                    unitValue = "un"
                    nameError = false
                    quantityError = false
                    isAdding = false
                    showAddSheet = false
                    snackbarHostState.showSnackbar("Produto adicionado à lista.")
                }

                ProductUiEvent.ProductUpdated -> {
                    productToEdit = null
                    isEditing = false
                    snackbarHostState.showSnackbar("Produto atualizado.")
                }

                is ProductUiEvent.ProductDeleted -> {
                    productToDelete = null
                    scope.launch {
                        showUndoSnackbar(
                            snackbarHostState,
                            "Produto excluído.",
                            onUndo = { viewModel.restoreProducts(listOf(event.product)) }
                        )
                    }
                }

                is ProductUiEvent.AllProductsDeleted -> {
                    showDeleteAllDialog = false
                    isDeletingAll = false
                    scope.launch {
                        showUndoSnackbar(
                            snackbarHostState,
                            "Todos os produtos foram excluídos.",
                            onUndo = { viewModel.restoreProducts(event.products) }
                        )
                    }
                }

                is ProductUiEvent.TripCompleted -> {
                    isCompleting = false
                    completionRequest = null
                    tripToPrepare = event.tripToPrepare
                    snackbarHostState.showSnackbar("Feira concluída e salva no histórico.")
                }

                is ProductUiEvent.NewTripStarted -> {
                    isStartingTrip = false
                    tripToPrepare = null
                    tab = PfTab.Current.name
                    snackbarHostState.showSnackbar(
                        "Nova feira preparada com ${event.productCount} produto(s)."
                    )
                }

                is ProductUiEvent.Error -> {
                    isAdding = false
                    isEditing = false
                    isDeletingAll = false
                    isCompleting = false
                    isStartingTrip = false
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    // Reaproveitar uma feira: abre direto o seletor se a lista atual está vazia,
    // senão pede para concluir a atual antes (nada é perdido).
    // `explicit` = o usuário escolheu essa feira no histórico; senão, reaproveita a lista atual.
    fun reuseTrip(trip: ShoppingTripWithItems?, explicit: Boolean) {
        if (trip == null) return
        if (uiState.products.isEmpty()) {
            tripToPrepare = trip
        } else {
            completionRequest = CompletionRequest(
                prepareNext = true,
                tripRequestedForReuse = trip.takeIf { explicit }
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { PfSnackbarHost(snackbarHostState) },
        bottomBar = {
            PfBottomBar(
                selected = currentTab,
                onSelect = { tab = it.name }
            )
        },
        floatingActionButton = {
            if (currentTab == PfTab.Current) {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.testTag("open_add_product"),
                    shape = RoundedCornerShape(16.dp),
                    containerColor = PfColors.Accent,
                    contentColor = PfColors.OnAccent,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 4.dp
                    )
                ) {
                    Icon(
                        imageVector = PfIcons.Plus,
                        contentDescription = "Adicionar produto",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        containerColor = PfColors.Background
    ) { innerPadding ->
        when (currentTab) {
            PfTab.Current -> CurrentTripScreen(
                uiState = uiState,
                onPurchasedChange = viewModel::setPurchased,
                onEdit = { productToEdit = it },
                onDelete = { productToDelete = it },
                onDeleteAll = { showDeleteAllDialog = true },
                onCompleteTrip = {
                    completionRequest = CompletionRequest(prepareNext = false)
                },
                onPrepareNextTrip = { reuseTrip(uiState.history.firstOrNull(), explicit = false) },
                onAddProduct = { showAddSheet = true },
                contentPadding = innerPadding
            )

            PfTab.History -> HistoryScreen(
                history = uiState.history,
                onTripSelected = { reuseTrip(it, explicit = true) },
                onPrepareNextTrip = { reuseTrip(uiState.history.firstOrNull(), explicit = false) },
                contentPadding = innerPadding
            )
        }
    }

    if (showAddSheet) {
        val onAdd = {
            val error = viewModel.addProduct(productName, quantity, unitValue)
            nameError = error == ProductInputError.EMPTY_NAME
            quantityError = error == ProductInputError.INVALID_QUANTITY
            isAdding = error == null
        }
        ProductSheet(
            title = "Adicionar produto",
            submitLabel = "Adicionar",
            submitTag = "add_product",
            busy = isAdding,
            onSubmit = onAdd,
            onDismiss = { if (!isAdding) showAddSheet = false }
        ) {
            ProductEditorFields(
                name = productName,
                onNameChange = {
                    productName = it
                    nameError = false
                },
                quantity = quantity,
                onQuantityChange = {
                    quantity = it
                    quantityError = false
                },
                unit = unitOptionFor(unitValue),
                onChooseUnit = { showUnitPicker = true },
                onUnitSelected = { unitValue = it.value },
                nameError = nameError,
                quantityError = quantityError,
                enabled = !isAdding,
                testTagPrefix = "add",
                onDone = onAdd,
                suggestions = remember(productName, suggestionPool, uiState.products) {
                    val typed = productName.trim().lowercase()
                    val onList = uiState.products.map { it.name.trim().lowercase() }.toSet()
                    if (typed.isEmpty()) {
                        emptyList()
                    } else {
                        suggestionPool
                            .filter {
                                val name = it.name.lowercase()
                                name.contains(typed) && name != typed && name !in onList
                            }
                            .take(5)
                    }
                },
                onSuggestionClick = {
                    productName = it.name
                    quantity = editableQuantity(it.quantity)
                    unitValue = it.unit
                    nameError = false
                    quantityError = false
                },
                autoFocus = true
            )
        }
    }

    if (showUnitPicker) {
        UnitPickerDialog(
            selectedValue = unitValue,
            onUnitSelected = {
                unitValue = it.value
                showUnitPicker = false
            },
            onDismiss = { showUnitPicker = false }
        )
    }

    productToEdit?.let { product ->
        EditProductSheet(
            product = product,
            isSaving = isEditing,
            onSave = { name, editedQuantity, unit ->
                val error = viewModel.updateProduct(product, name, editedQuantity, unit)
                isEditing = error == null
                error
            },
            onDismiss = {
                if (!isEditing) productToEdit = null
            }
        )
    }

    productToDelete?.let { product ->
        PfAlertDialog(
            onDismissRequest = { productToDelete = null },
            title = "Excluir produto?",
            confirmButton = {
                PfButton(
                    text = "Excluir",
                    onClick = { viewModel.deleteProduct(product) },
                    style = PfButtonStyle.Danger,
                    modifier = Modifier.testTag("confirm_delete")
                )
            },
            dismissButton = {
                PfButton(
                    text = "Cancelar",
                    onClick = { productToDelete = null },
                    style = PfButtonStyle.Text
                )
            }
        ) {
            Text("Deseja remover “${product.name}” da sua lista?")
        }
    }

    if (showDeleteAllDialog) {
        PfAlertDialog(
            onDismissRequest = { if (!isDeletingAll) showDeleteAllDialog = false },
            title = "Excluir toda a lista?",
            confirmButton = {
                PfButton(
                    text = "Excluir todos",
                    onClick = {
                        isDeletingAll = true
                        viewModel.deleteAllProducts()
                    },
                    style = PfButtonStyle.Danger,
                    loading = isDeletingAll,
                    modifier = Modifier.testTag("confirm_delete_all")
                )
            },
            dismissButton = {
                PfButton(
                    text = "Cancelar",
                    onClick = { showDeleteAllDialog = false },
                    style = PfButtonStyle.Text,
                    enabled = !isDeletingAll
                )
            }
        ) {
            Text("Todos os produtos serão removidos. Você poderá desfazer logo depois.")
        }
    }

    completionRequest?.let { request ->
        CompleteTripDialog(
            pendingCount = uiState.products.count { !it.purchased },
            prepareNext = request.prepareNext,
            isCompleting = isCompleting,
            onConfirm = {
                isCompleting = true
                viewModel.completeCurrentTrip(
                    prepareAfterCompletion = request.prepareNext,
                    tripRequestedForReuse = request.tripRequestedForReuse
                )
            },
            onDismiss = {
                if (!isCompleting) completionRequest = null
            }
        )
    }

    tripToPrepare?.let { trip ->
        PrepareNextTripDialog(
            trip = trip,
            isStarting = isStartingTrip,
            onStart = { selectedItems, quantities ->
                val invalidIds = viewModel.startNextTrip(selectedItems, quantities)
                isStartingTrip = invalidIds.isEmpty()
                invalidIds
            },
            onDismiss = {
                if (!isStartingTrip) tripToPrepare = null
            }
        )
    }
}

private suspend fun showUndoSnackbar(
    host: SnackbarHostState,
    message: String,
    onUndo: () -> Unit
) {
    val result = host.showSnackbar(
        message = message,
        actionLabel = "Desfazer",
        duration = SnackbarDuration.Long
    )
    if (result == SnackbarResult.ActionPerformed) onUndo()
}

@Composable
private fun EditProductSheet(
    product: Product,
    isSaving: Boolean,
    onSave: (name: String, quantity: String, unit: String) -> ProductInputError?,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable(product.id) { mutableStateOf(product.name) }
    var quantity by rememberSaveable(product.id) {
        mutableStateOf(editableQuantity(product.quantity))
    }
    var unitValue by rememberSaveable(product.id) { mutableStateOf(product.unit) }
    var nameError by rememberSaveable(product.id) { mutableStateOf(false) }
    var quantityError by rememberSaveable(product.id) { mutableStateOf(false) }
    var showUnitPicker by rememberSaveable(product.id) { mutableStateOf(false) }

    val submit = {
        val error = onSave(name, quantity, unitValue)
        nameError = error == ProductInputError.EMPTY_NAME
        quantityError = error == ProductInputError.INVALID_QUANTITY
    }

    ProductSheet(
        title = "Editar produto",
        submitLabel = "Salvar",
        submitTag = "save_product",
        busy = isSaving,
        onSubmit = submit,
        onDismiss = onDismiss
    ) {
        ProductEditorFields(
            name = name,
            onNameChange = {
                name = it
                nameError = false
            },
            quantity = quantity,
            onQuantityChange = {
                quantity = it
                quantityError = false
            },
            unit = unitOptionFor(unitValue),
            onChooseUnit = { showUnitPicker = true },
            onUnitSelected = { unitValue = it.value },
            nameError = nameError,
            quantityError = quantityError,
            enabled = !isSaving,
            testTagPrefix = "edit",
            onDone = submit
        )
    }

    if (showUnitPicker) {
        UnitPickerDialog(
            selectedValue = unitValue,
            onUnitSelected = {
                unitValue = it.value
                showUnitPicker = false
            },
            onDismiss = { showUnitPicker = false }
        )
    }
}
