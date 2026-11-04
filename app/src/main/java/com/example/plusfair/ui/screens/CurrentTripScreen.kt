package com.example.plusfair.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plusfair.data.Product
import com.example.plusfair.ui.components.ProductCard
import com.example.plusfair.ui.designsystem.PfButton
import com.example.plusfair.ui.designsystem.PfButtonStyle
import com.example.plusfair.ui.designsystem.PfCard
import com.example.plusfair.ui.designsystem.PfEmptyState
import com.example.plusfair.ui.designsystem.PfIconButton
import com.example.plusfair.ui.designsystem.PfIcons
import com.example.plusfair.ui.designsystem.PfLogoMark
import com.example.plusfair.ui.designsystem.PfProgressRing
import com.example.plusfair.ui.designsystem.PfSectionHeader
import com.example.plusfair.ui.formatToday
import com.example.plusfair.ui.theme.LocalReduceMotion
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfGradients
import com.example.plusfair.ui.theme.PfNumeric
import com.example.plusfair.ui.theme.PfRadius
import com.example.plusfair.ui.theme.PfSpace
import com.example.plusfair.ui.theme.PlusFairTheme
import com.example.plusfair.ui.theme.pfSpec
import com.example.plusfair.viewmodel.ProductUiState
import androidx.compose.foundation.lazy.LazyItemScope

/** Aba "Feira": dashboard de progresso + lista de produtos. */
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
            top = contentPadding.calculateTopPadding() + PfSpace.S,
            end = PfSpace.Screen,
            bottom = contentPadding.calculateBottomPadding() + PfSpace.L
        ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item(key = "header") {
            TripHeader(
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
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp,
                        color = PfColors.Accent
                    )
                }
            }

            uiState.loadError != null -> item(key = "error") {
                ErrorCard(
                    title = "Não conseguimos abrir sua lista",
                    message = uiState.loadError
                )
            }

            uiState.products.isEmpty() -> item(key = "empty") {
                PfEmptyState(
                    icon = PfIcons.Bag,
                    title = "Sua lista está vazia",
                    message = "Adicione o primeiro item da feira — leva poucos toques.",
                    modifier = Modifier.padding(top = PfSpace.XL),
                    actions = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(PfSpace.S)
                        ) {
                            PfButton(
                                text = "Adicionar produto",
                                onClick = onAddProduct,
                                icon = PfIcons.Plus,
                                modifier = Modifier.testTag("empty_add_product")
                            )
                            if (hasHistory) {
                                PfButton(
                                    text = "Reusar feira anterior",
                                    onClick = onPrepareNextTrip,
                                    style = PfButtonStyle.Secondary,
                                    icon = PfIcons.ArrowRight,
                                    modifier = Modifier.testTag("prepare_next_trip")
                                )
                            }
                        }
                    }
                )
            }

            else -> {
                item(key = "hero") {
                    ProgressHero(
                        total = uiState.products.size,
                        purchased = purchased.size,
                        hasHistory = hasHistory,
                        onCompleteTrip = onCompleteTrip,
                        onPrepareNextTrip = onPrepareNextTrip
                    )
                }

                if (pending.isNotEmpty()) {
                    item(key = "pending_title") {
                        PfSectionHeader(
                            title = "Falta comprar",
                            count = pending.size,
                            modifier = Modifier
                                .padding(top = PfSpace.S)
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
                            onToggle = { purchasedExpanded = !purchasedExpanded }
                        )
                    }
                    if (purchasedExpanded) {
                        productItems("purchased", purchased, onPurchasedChange, onEdit, onDelete)
                    }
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
    showMenu: Boolean,
    onDeleteAll: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = PfSpace.XS),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PfLogoMark(size = 32.dp)
        Spacer(Modifier.width(PfSpace.M))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Minha feira",
                style = MaterialTheme.typography.headlineMedium,
                color = PfColors.TextPrimary
            )
            Text(
                text = formatToday(),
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
                    containerColor = PfColors.SurfaceHigh,
                    border = BorderStroke(1.dp, PfColors.HairlineStrong)
                ) {
                    DropdownMenuItem(
                        text = { Text("Excluir todos", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = {
                            Icon(
                                PfIcons.Trash,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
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
}

@Composable
private fun ProgressHero(
    total: Int,
    purchased: Int,
    hasHistory: Boolean,
    onCompleteTrip: () -> Unit,
    onPrepareNextTrip: () -> Unit
) {
    val remaining = total - purchased
    val progress = if (total == 0) 0f else purchased.toFloat() / total
    val done = remaining == 0

    PfCard(
        modifier = Modifier.fillMaxWidth(),
        brush = PfGradients.HeroSurface,
        color = PfColors.SurfaceRaised,
        shape = RoundedCornerShape(PfRadius.Large)
    ) {
        Column(
            modifier = Modifier.padding(PfSpace.L),
            verticalArrangement = Arrangement.spacedBy(PfSpace.L)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PfProgressRing(progress = progress, size = 64.dp, strokeWidth = 6.dp) {
                    if (done) {
                        Icon(
                            imageVector = PfIcons.Check,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = PfColors.Accent
                        )
                    } else {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = PfNumeric.copy(fontSize = 13.sp),
                            color = PfColors.TextPrimary
                        )
                    }
                }
                Spacer(Modifier.width(PfSpace.L))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (done) "Tudo comprado" else "$purchased de $total no carrinho",
                        style = MaterialTheme.typography.titleMedium,
                        color = PfColors.TextPrimary
                    )
                    Text(
                        text = when {
                            done -> "Pronto para concluir a feira."
                            remaining == 1 -> "Falta 1 produto."
                            else -> "Faltam $remaining produtos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = PfColors.TextSecondary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(PfSpace.S)) {
                PfButton(
                    text = "Concluir feira",
                    onClick = onCompleteTrip,
                    style = if (done) PfButtonStyle.Primary else PfButtonStyle.Secondary,
                    icon = PfIcons.Flag,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("complete_trip")
                )
                if (hasHistory) {
                    PfButton(
                        text = "Próxima feira",
                        onClick = onPrepareNextTrip,
                        style = PfButtonStyle.Secondary,
                        icon = PfIcons.ArrowRight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prepare_next_trip")
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchasedHeader(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = pfSpec(),
        label = "chevron"
    )
    PfSectionHeader(
        title = "Comprados",
        count = count,
        modifier = Modifier.padding(top = PfSpace.M),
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

@Composable
private fun ErrorCard(title: String, message: String) {
    PfCard(
        modifier = Modifier.fillMaxWidth(),
        color = PfColors.DangerContainer,
        borderColor = PfColors.Danger.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(PfSpace.L),
            verticalArrangement = Arrangement.spacedBy(PfSpace.XS)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PfColors.Danger,
                textAlign = TextAlign.Start
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = PfColors.TextSecondary
            )
        }
    }
}

@Preview(name = "Feira · tela pequena", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun CurrentTripSmallPreview() {
    PlusFairTheme {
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
