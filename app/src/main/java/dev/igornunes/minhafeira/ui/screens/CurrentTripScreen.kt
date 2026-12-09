package dev.igornunes.minhafeira.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.ui.components.ProductCard
import dev.igornunes.minhafeira.ui.designsystem.PfButton
import dev.igornunes.minhafeira.ui.designsystem.PfButtonStyle
import dev.igornunes.minhafeira.ui.designsystem.PfEmptyState
import dev.igornunes.minhafeira.ui.designsystem.PfIconButton
import dev.igornunes.minhafeira.ui.designsystem.PfIcons
import dev.igornunes.minhafeira.ui.designsystem.PfProgressBar
import dev.igornunes.minhafeira.ui.designsystem.PfSectionHeader
import dev.igornunes.minhafeira.ui.formatToday
import dev.igornunes.minhafeira.ui.theme.LocalReduceMotion
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.ui.theme.PfRadius
import dev.igornunes.minhafeira.ui.theme.PfSpace
import dev.igornunes.minhafeira.ui.theme.MinhaFeiraTheme
import dev.igornunes.minhafeira.ui.theme.pfSpec
import dev.igornunes.minhafeira.viewmodel.ProductUiState

/** Aba "Feira": título com progresso discreto e a lista de produtos. */
@Composable
fun CurrentTripScreen(
    uiState: ProductUiState,
    onPurchasedChange: (Product, Boolean) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit,
    onDeleteAll: () -> Unit,
    onCompleteTrip: () -> Unit,
    onPrepareNextTrip: () -> Unit,
    onAddProduct: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val pending = uiState.products.filterNot(Product::purchased)
    val purchased = uiState.products.filter(Product::purchased)
    var purchasedExpanded by rememberSaveable { mutableStateOf(true) }
    val hasHistory = uiState.history.isNotEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("shopping_list"),
        contentPadding = PaddingValues(
            start = PfSpace.Screen,
            top = contentPadding.calculateTopPadding() + PfSpace.M,
            end = PfSpace.XS,
            // espaço extra para o botão flutuante não cobrir o último item
            bottom = contentPadding.calculateBottomPadding() + 88.dp
        )
    ) {
        item(key = "header") {
            TripHeader(
                total = uiState.products.size,
                purchased = purchased.size,
                showMenu = uiState.products.isNotEmpty(),
                onDeleteAll = onDeleteAll
            )
        }

        when {
            uiState.isLoading -> item(key = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(PfSpace.XXL),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = PfColors.Accent
                    )
                }
            }

            uiState.loadError != null -> item(key = "error") {
                Text(
                    text = "Não conseguimos abrir sua lista. ${uiState.loadError}",
                    modifier = Modifier.padding(vertical = PfSpace.L),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PfColors.Danger
                )
            }

            uiState.products.isEmpty() -> item(key = "empty") {
                PfEmptyState(
                    title = "Sua lista está vazia",
                    message = "Adicione o primeiro item da feira.",
                    modifier = Modifier.padding(top = PfSpace.XXL),
                    actions = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PfButton(
                                text = "Adicionar produto",
                                onClick = onAddProduct,
                                modifier = Modifier.testTag("empty_add_product")
                            )
                            if (hasHistory) {
                                PfButton(
                                    text = "Reusar feira anterior",
                                    onClick = onPrepareNextTrip,
                                    style = PfButtonStyle.Text,
                                    modifier = Modifier.testTag("prepare_next_trip")
                                )
                            }
                        }
                    }
                )
            }

            else -> {
                if (pending.isNotEmpty()) {
                    item(key = "pending_title") {
                        PfSectionHeader(
                            title = "Falta comprar",
                            count = pending.size,
                            modifier = Modifier
                                .padding(top = PfSpace.M, end = PfSpace.M)
                                .then(rowAnimationModifier())
                        )
                    }
                    productItems("pending", pending, onPurchasedChange, onEdit, onDelete)
                }

                if (purchased.isNotEmpty()) {
                    item(key = "purchased_title") {
                        PurchasedHeader(
                            count = purchased.size,
                            expanded = purchasedExpanded,
                            onToggle = { purchasedExpanded = !purchasedExpanded },
                            modifier = rowAnimationModifier()
                        )
                    }
                    if (purchasedExpanded) {
                        productItems("purchased", purchased, onPurchasedChange, onEdit, onDelete)
                    }
                }

                item(key = "footer") {
                    TripFooter(
                        allBought = pending.isEmpty(),
                        hasHistory = hasHistory,
                        onCompleteTrip = onCompleteTrip,
                        onPrepareNextTrip = onPrepareNextTrip
                    )
                }
            }
        }
    }
}

@Composable
private fun LazyItemScope.rowAnimationModifier(): Modifier =
    if (LocalReduceMotion.current) Modifier else Modifier.animateItem()

private fun LazyListScope.productItems(
    key: String,
    products: List<Product>,
    onPurchasedChange: (Product, Boolean) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit
) {
    items(
        items = products,
        key = Product::id,
        contentType = { "${key}_product" }
    ) { product ->
        ProductCard(
            product = product,
            onPurchasedChange = { onPurchasedChange(product, it) },
            onEdit = { onEdit(product) },
            onDelete = { onDelete(product) },
            modifier = rowAnimationModifier()
        )
    }
}

@Composable
private fun TripHeader(
    total: Int,
    purchased: Int,
    showMenu: Boolean,
    onDeleteAll: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(end = PfSpace.M)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Minha feira",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PfColors.TextPrimary
                )
                Text(
                    text = if (total == 0) {
                        formatToday()
                    } else {
                        "${formatToday()} · $purchased de $total comprados"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = PfColors.TextSecondary
                )
            }
            if (showMenu) {
                Box {
                    PfIconButton(
                        icon = PfIcons.More,
                        contentDescription = "Mais opções da feira",
                        onClick = { menuOpen = true },
                        modifier = Modifier.testTag("trip_menu")
                    )
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        shape = RoundedCornerShape(PfRadius.Medium),
                        containerColor = PfColors.Surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Excluir todos", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = {
                                Icon(PfIcons.Trash, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                menuOpen = false
                                onDeleteAll()
                            },
                            colors = MenuDefaults.itemColors(
                                textColor = PfColors.Danger,
                                leadingIconColor = PfColors.Danger
                            ),
                            modifier = Modifier.testTag("delete_all_products")
                        )
                    }
                }
            }
        }
        if (total > 0) {
            PfProgressBar(
                progress = purchased.toFloat() / total,
                modifier = Modifier.padding(top = PfSpace.M, bottom = PfSpace.XS)
            )
        }
    }
}

@Composable
private fun TripFooter(
    allBought: Boolean,
    hasHistory: Boolean,
    onCompleteTrip: () -> Unit,
    onPrepareNextTrip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = PfSpace.XL, end = PfSpace.M),
        verticalArrangement = Arrangement.spacedBy(PfSpace.XS)
    ) {
        PfButton(
            text = "Concluir feira",
            onClick = onCompleteTrip,
            style = if (allBought) PfButtonStyle.Primary else PfButtonStyle.Secondary,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("complete_trip")
        )
        if (hasHistory) {
            PfButton(
                text = "Reusar feira anterior",
                onClick = onPrepareNextTrip,
                style = PfButtonStyle.Text,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prepare_next_trip")
            )
        }
    }
}

@Composable
private fun PurchasedHeader(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = pfSpec(),
        label = "chevron"
    )
    PfSectionHeader(
        title = "Comprados",
        count = count,
        modifier = modifier.padding(top = PfSpace.L),
        trailing = {
            PfIconButton(
                icon = PfIcons.ChevronDown,
                contentDescription = if (expanded) "Recolher comprados" else "Expandir comprados",
                onClick = onToggle,
                modifier = Modifier
                    .rotate(rotation)
                    .testTag("toggle_purchased")
            )
        }
    )
}

@Preview(name = "Feira · tela pequena", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun CurrentTripSmallPreview() {
    MinhaFeiraTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            CurrentTripScreen(
                uiState = ProductUiState(
                    products = listOf(
                        Product(id = 1, name = "Arroz", quantity = 2.0, unit = "kg"),
                        Product(id = 2, name = "Leite integral", quantity = 3.0, unit = "L"),
                        Product(id = 3, name = "Ovos", purchased = true, quantity = 2.0, unit = "dz")
                    ),
                    isLoading = false
                ),
                onPurchasedChange = { _, _ -> },
                onEdit = {},
                onDelete = {},
                onDeleteAll = {},
                onCompleteTrip = {},
                onPrepareNextTrip = {},
                onAddProduct = {},
                contentPadding = PaddingValues(0.dp)
            )
        }
    }
}
