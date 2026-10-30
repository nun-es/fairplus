package com.example.plusfair.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.plusfair.data.Product
import com.example.plusfair.data.ShoppingTripWithItems
import com.example.plusfair.ui.components.CompleteTripDialog
import com.example.plusfair.ui.components.PrepareNextTripDialog
import com.example.plusfair.ui.components.ProductCard
import com.example.plusfair.ui.components.ProductEditorFields
import com.example.plusfair.ui.components.ShoppingHistoryDialog
import com.example.plusfair.ui.components.TripActionsCard
import com.example.plusfair.ui.components.UnitOption
import com.example.plusfair.ui.components.UnitPickerDialog
import com.example.plusfair.ui.components.unitOptionFor
import com.example.plusfair.ui.theme.PlusFairTheme
import com.example.plusfair.viewmodel.ProductInputError
import com.example.plusfair.viewmodel.ProductUiEvent
import com.example.plusfair.viewmodel.ProductUiState
import com.example.plusfair.viewmodel.ProductViewModel
import java.math.BigDecimal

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

    var productName by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unitValue by rememberSaveable { mutableStateOf("un") }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var quantityError by rememberSaveable { mutableStateOf(false) }
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var showUnitPicker by rememberSaveable { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isDeletingAll by rememberSaveable { mutableStateOf(false) }
    var completionRequest by remember { mutableStateOf<CompletionRequest?>(null) }
    var tripToPrepare by remember { mutableStateOf<ShoppingTripWithItems?>(null) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var isCompleting by rememberSaveable { mutableStateOf(false) }
    var isStartingTrip by rememberSaveable { mutableStateOf(false) }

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
                    snackbarHostState.showSnackbar("Produto adicionado à lista.")
                }

                ProductUiEvent.ProductUpdated -> {
                    productToEdit = null
                    isEditing = false
                    snackbarHostState.showSnackbar("Produto atualizado.")
                }

                ProductUiEvent.ProductDeleted -> {
                    productToDelete = null
                    snackbarHostState.showSnackbar("Produto excluído.")
                }

                ProductUiEvent.AllProductsDeleted -> {
                    showDeleteAllDialog = false
                    isDeletingAll = false
                    snackbarHostState.showSnackbar("Todos os produtos foram excluídos.")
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
                    showHistory = false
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

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        ShoppingListContent(
            uiState = uiState,
            productName = productName,
            onProductNameChange = {
                productName = it
                nameError = false
            },
            quantity = quantity,
            onQuantityChange = {
                quantity = it
                quantityError = false
            },
            selectedUnit = unitOptionFor(unitValue),
            nameError = nameError,
            quantityError = quantityError,
            isAdding = isAdding,
            onChooseUnit = { showUnitPicker = true },
            onAdd = {
                val error = viewModel.addProduct(productName, quantity, unitValue)
                nameError = error == ProductInputError.EMPTY_NAME
                quantityError = error == ProductInputError.INVALID_QUANTITY
                isAdding = error == null
            },
            onPurchasedChange = viewModel::setPurchased,
            onEdit = { productToEdit = it },
            onDelete = { productToDelete = it },
            onDeleteAll = { showDeleteAllDialog = true },
            onCompleteTrip = {
                completionRequest = CompletionRequest(prepareNext = false)
            },
            onPrepareNextTrip = {
                val lastTrip = uiState.history.firstOrNull()
                if (lastTrip != null) {
                    if (uiState.products.isEmpty()) {
                        tripToPrepare = lastTrip
                    } else {
                        completionRequest = CompletionRequest(prepareNext = true)
                    }
                }
            },
            onOpenHistory = { showHistory = true },
            contentPadding = innerPadding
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

    productToEdit?.let { product ->
        EditProductDialog(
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
        DeleteProductDialog(
            product = product,
            onConfirm = { viewModel.deleteProduct(product) },
            onDismiss = { productToDelete = null }
        )
    }

    if (showDeleteAllDialog) {
        DeleteAllProductsDialog(
            isDeleting = isDeletingAll,
            onConfirm = {
                isDeletingAll = true
                viewModel.deleteAllProducts()
            },
            onDismiss = {
                if (!isDeletingAll) showDeleteAllDialog = false
            }
        )
    }

    if (showHistory) {
        ShoppingHistoryDialog(
            history = uiState.history,
            onTripSelected = { trip ->
                showHistory = false
                if (uiState.products.isEmpty()) {
                    tripToPrepare = trip
                } else {
                    completionRequest = CompletionRequest(
                        prepareNext = true,
                        tripRequestedForReuse = trip
                    )
                }
            },
            onDismiss = { showHistory = false }
        )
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

@Composable
private fun ShoppingListContent(
    uiState: ProductUiState,
    productName: String,
    onProductNameChange: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    selectedUnit: UnitOption,
    nameError: Boolean,
    quantityError: Boolean,
    isAdding: Boolean,
    onChooseUnit: () -> Unit,
    onAdd: () -> Unit,
    onPurchasedChange: (Product, Boolean) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit,
    onDeleteAll: () -> Unit,
    onCompleteTrip: () -> Unit,
    onPrepareNextTrip: () -> Unit,
    onOpenHistory: () -> Unit,
    contentPadding: PaddingValues
) {
    val pendingProducts = uiState.products.filterNot(Product::purchased)
    val purchasedProducts = uiState.products.filter(Product::purchased)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("shopping_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            AppHeader()
        }

        item(key = "form") {
            AddProductCard(
                productName = productName,
                onProductNameChange = onProductNameChange,
                quantity = quantity,
                onQuantityChange = onQuantityChange,
                selectedUnit = selectedUnit,
                nameError = nameError,
                quantityError = quantityError,
                isAdding = isAdding,
                onChooseUnit = onChooseUnit,
                onAdd = onAdd
            )
        }

        item(key = "summary") {
            ShoppingSummary(
                total = uiState.products.size,
                purchased = purchasedProducts.size,
                onDeleteAll = onDeleteAll
            )
        }


        if (uiState.products.isEmpty() && uiState.history.isNotEmpty()) {
            item(key = "trip_actions") {
                TripActionsCard(
                    activeProductCount = uiState.products.size,
                    historyCount = uiState.history.size,
                    onCompleteTrip = onCompleteTrip,
                    onPrepareNextTrip = onPrepareNextTrip,
                    onOpenHistory = onOpenHistory
                )
            }
        }

        when {
            uiState.isLoading -> item(key = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.loadError != null -> item(key = "error") {
                MessageCard(
                    title = "Não conseguimos abrir sua lista",
                    message = uiState.loadError
                )
            }

            uiState.products.isEmpty() -> item(key = "empty") {
                EmptyListCard()
            }

            else -> {
                if (pendingProducts.isNotEmpty()) {
                    item(key = "pending_title") {
                        SectionTitle(
                            title = "Falta comprar",
                            count = pendingProducts.size
                        )
                    }
                    items(
                        items = pendingProducts,
                        key = Product::id
                    ) { product ->
                        ProductCard(
                            product = product,
                            onPurchasedChange = { onPurchasedChange(product, it) },
                            onEdit = { onEdit(product) },
                            onDelete = { onDelete(product) }
                        )
                    }
                }

                if (purchasedProducts.isNotEmpty()) {
                    item(key = "purchased_title") {
                        SectionTitle(
                            title = "Já comprados",
                            count = purchasedProducts.size
                        )
                    }
                    items(
                        items = purchasedProducts,
                        key = Product::id
                    ) { product ->
                        ProductCard(
                            product = product,
                            onPurchasedChange = { onPurchasedChange(product, it) },
                            onEdit = { onEdit(product) },
                            onDelete = { onDelete(product) }
                        )
                    }
                }
            }
        }


        if (uiState.products.isNotEmpty()) {
            item(key = "trip_actions") {
                TripActionsCard(
                    activeProductCount = uiState.products.size,
                    historyCount = uiState.history.size,
                    onCompleteTrip = onCompleteTrip,
                    onPrepareNextTrip = onPrepareNextTrip,
                    onOpenHistory = onOpenHistory
                )
            }
        }
    }
}

@Composable
private fun AppHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = "Minha Feira",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Tudo o que você precisa comprar, em um só lugar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddProductCard(
    productName: String,
    onProductNameChange: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    selectedUnit: UnitOption,
    nameError: Boolean,
    quantityError: Boolean,
    isAdding: Boolean,
    onChooseUnit: () -> Unit,
    onAdd: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "O que está faltando?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            ProductEditorFields(
                name = productName,
                onNameChange = onProductNameChange,
                quantity = quantity,
                onQuantityChange = onQuantityChange,
                unit = selectedUnit,
                onChooseUnit = onChooseUnit,
                nameError = nameError,
                quantityError = quantityError,
                enabled = !isAdding,
                testTagPrefix = "add"
            )
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("add_product"),
                enabled = !isAdding,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isAdding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Adicionar produto")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingSummary(
    total: Int,
    purchased: Int,
    onDeleteAll: () -> Unit
) {
    val progress = if (total == 0) 0f else purchased.toFloat() / total

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$purchased de $total produtos comprados",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                strokeCap = StrokeCap.Round,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                drawStopIndicator = {}
            )
            if (total > 0) {
                TextButton(
                    onClick = onDeleteAll,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("delete_all_products"),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Excluir todos")
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = count.toString(),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptyListCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Sua lista está vazia",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Adicione acima o primeiro produto que está faltando em casa.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MessageCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun EditProductDialog(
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar produto", fontWeight = FontWeight.Bold) },
        text = {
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
                nameError = nameError,
                quantityError = quantityError,
                enabled = !isSaving,
                testTagPrefix = "edit"
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val error = onSave(name, quantity, unitValue)
                    nameError = error == ProductInputError.EMPTY_NAME
                    quantityError = error == ProductInputError.INVALID_QUANTITY
                },
                enabled = !isSaving,
                modifier = Modifier.testTag("save_product")
            ) {
                Text(if (isSaving) "Salvando…" else "Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancelar")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )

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

@Composable
private fun DeleteProductDialog(
    product: Product,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir produto?", fontWeight = FontWeight.Bold) },
        text = { Text("Deseja remover “${product.name}” da sua lista?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_delete"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Excluir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun DeleteAllProductsDialog(
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir toda a lista?", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Todos os produtos serão removidos. Esta ação não pode ser desfeita."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_delete_all"),
                enabled = !isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(if (isDeleting) "Excluindo…" else "Excluir todos")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text("Cancelar")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

private fun editableQuantity(quantity: Double): String =
    BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString().replace('.', ',')

@Preview(name = "Tela pequena", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun ShoppingListSmallPreview() {
    PlusFairTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ShoppingListContent(
                uiState = ProductUiState(
                    products = listOf(
                        Product(id = 1, name = "Arroz", quantity = 2.0, unit = "kg"),
                        Product(id = 2, name = "Leite", quantity = 3.0, unit = "L"),
                        Product(
                            id = 3,
                            name = "Ovos",
                            purchased = true,
                            quantity = 2.0,
                            unit = "dz"
                        )
                    ),
                    isLoading = false
                ),
                productName = "",
                onProductNameChange = {},
                quantity = "1",
                onQuantityChange = {},
                selectedUnit = unitOptionFor("un"),
                nameError = false,
                quantityError = false,
                isAdding = false,
                onChooseUnit = {},
                onAdd = {},
                onPurchasedChange = { _, _ -> },
                onEdit = {},
                onDelete = {},
                onDeleteAll = {},
                onCompleteTrip = {},
                onPrepareNextTrip = {},
                onOpenHistory = {},
                contentPadding = PaddingValues(0.dp)
            )
        }
    }
}
