package dev.igornunes.minhafeira.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.igornunes.minhafeira.data.ShoppingTripItem
import dev.igornunes.minhafeira.data.ShoppingTripWithItems
import dev.igornunes.minhafeira.ui.designsystem.PfAlertDialog
import dev.igornunes.minhafeira.ui.designsystem.PfButton
import dev.igornunes.minhafeira.ui.designsystem.PfButtonStyle
import dev.igornunes.minhafeira.ui.designsystem.PfDivider
import dev.igornunes.minhafeira.ui.designsystem.PfCheck
import dev.igornunes.minhafeira.ui.designsystem.PfIconButton
import dev.igornunes.minhafeira.ui.designsystem.PfIcons
import dev.igornunes.minhafeira.ui.editableQuantity
import dev.igornunes.minhafeira.ui.formatTripDate
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.ui.theme.PfNumeric
import dev.igornunes.minhafeira.ui.theme.PfRadius
import dev.igornunes.minhafeira.ui.theme.PfSpace

/** Linha de uma feira concluída, na aba Histórico. */
@Composable
fun TripHistoryRow(
    trip: ShoppingTripWithItems,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = trip.items.size
    val bought = trip.items.count { it.purchased }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .testTag("history_trip_${trip.trip.id}")
                .padding(horizontal = PfSpace.Screen, vertical = PfSpace.M),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatTripDate(trip.trip.completedAt),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PfColors.TextPrimary
                )
                Text(
                    text = "$total ${if (total == 1) "produto" else "produtos"} · $bought comprados",
                    style = MaterialTheme.typography.bodySmall,
                    color = PfColors.TextSecondary
                )
                val preview = trip.orderedItems.take(3).joinToString(", ") { it.name }
                if (preview.isNotEmpty()) {
                    Text(
                        text = preview + if (total > 3) " e mais ${total - 3}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = PfColors.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = PfIcons.ArrowRight,
                contentDescription = "Reutilizar esta feira",
                modifier = Modifier.size(18.dp),
                tint = PfColors.TextTertiary
            )
        }
        PfDivider(modifier = Modifier.padding(start = PfSpace.Screen))
    }
}

@Composable
fun CompleteTripDialog(
    pendingCount: Int,
    prepareNext: Boolean,
    isCompleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    PfAlertDialog(
        onDismissRequest = onDismiss,
        title = if (prepareNext) "Concluir e preparar outra?" else "Concluir esta feira?",
        confirmButton = {
            PfButton(
                text = if (prepareNext) "Concluir e continuar" else "Concluir",
                onClick = onConfirm,
                loading = isCompleting,
                modifier = Modifier.testTag("confirm_complete_trip")
            )
        },
        dismissButton = {
            PfButton(
                text = "Continuar minha feira",
                onClick = onDismiss,
                style = PfButtonStyle.Text,
                enabled = !isCompleting
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PfSpace.S)) {
            Text("A lista atual será salva no histórico.")
            if (pendingCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PfColors.DangerContainer, RoundedCornerShape(PfRadius.Small))
                        .padding(PfSpace.M),
                    horizontalArrangement = Arrangement.spacedBy(PfSpace.S),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = PfIcons.Alert,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = PfColors.Danger
                    )
                    Text(
                        text = if (pendingCount == 1) {
                            "1 produto ainda não foi marcado como comprado. Ele também será preservado no histórico."
                        } else {
                            "$pendingCount produtos ainda não foram marcados como comprados. Eles também serão preservados no histórico."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = PfColors.Danger
                    )
                }
            }
        }
    }
}

/** Tela cheia para escolher o que reaproveitar de uma feira anterior. */
@Composable
fun PrepareNextTripDialog(
    trip: ShoppingTripWithItems,
    isStarting: Boolean,
    onStart: (
        selectedItems: List<ShoppingTripItem>,
        quantities: Map<Long, String>
    ) -> Set<Long>,
    onDismiss: () -> Unit
) {
    val tripItems = remember(trip.trip.id) {
        trip.orderedItems.distinctBy { it.name.trim().lowercase() }
    }
    val selectedIds = remember(trip.trip.id) {
        mutableStateMapOf<Long, Boolean>().apply {
            tripItems.forEach { item -> put(item.id, true) }
        }
    }
    val quantities = remember(trip.trip.id) {
        mutableStateMapOf<Long, String>().apply {
            tripItems.forEach { item -> put(item.id, editableQuantity(item.quantity)) }
        }
    }
    var invalidIds by remember(trip.trip.id) { mutableStateOf(emptySet<Long>()) }
    var showSelectionError by remember(trip.trip.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isStarting) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        // Tela cheia de verdade: sem escurecer as barras do sistema e com ícones escuros.
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            window.setDimAmount(0f)
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PfColors.Background
        ) {
            Column(modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = PfSpace.Screen, end = PfSpace.S, top = PfSpace.S),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reusar feira",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PfColors.TextPrimary
                        )
                        Text(
                            text = "Baseada em ${formatTripDate(trip.trip.completedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PfColors.TextSecondary
                        )
                    }
                    PfIconButton(
                        icon = PfIcons.Close,
                        contentDescription = "Fechar",
                        onClick = { if (!isStarting) onDismiss() },
                        tint = PfColors.TextPrimary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PfSpace.S, vertical = PfSpace.XS),
                    horizontalArrangement = Arrangement.spacedBy(PfSpace.XS)
                ) {
                    PfButton(
                        text = "Selecionar todos",
                        onClick = {
                            selectedIds.clear()
                            tripItems.forEach { item -> selectedIds[item.id] = true }
                            showSelectionError = false
                        },
                        style = PfButtonStyle.Text,
                        enabled = !isStarting,
                        minHeight = 40.dp
                    )
                    PfButton(
                        text = "Limpar",
                        onClick = {
                            selectedIds.clear()
                            showSelectionError = false
                        },
                        style = PfButtonStyle.Text,
                        enabled = !isStarting,
                        minHeight = 40.dp
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reuse_products_list"),
                    contentPadding = PaddingValues(
                        horizontal = PfSpace.Screen,
                        vertical = PfSpace.XS
                    ),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(
                        items = tripItems,
                        key = ShoppingTripItem::id,
                        contentType = { "reusable_product" }
                    ) { item ->
                        ReusableProductRow(
                            item = item,
                            selected = selectedIds[item.id] == true,
                            quantity = quantities[item.id].orEmpty(),
                            hasError = item.id in invalidIds,
                            enabled = !isStarting,
                            onSelectedChange = { selected ->
                                if (selected) selectedIds[item.id] = true
                                if (!selected) selectedIds.remove(item.id)
                                showSelectionError = false
                            },
                            onQuantityChange = { value ->
                                quantities[item.id] = value
                                invalidIds = invalidIds - item.id
                            }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PfColors.Background)
                        .padding(PfSpace.Screen),
                    verticalArrangement = Arrangement.spacedBy(PfSpace.S)
                ) {
                    if (showSelectionError) {
                        Text(
                            text = "Escolha pelo menos um produto.",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = PfColors.Danger
                        )
                    }
                    PfButton(
                        text = "Iniciar feira com ${selectedIds.size}",
                        onClick = {
                            val selectedItems = tripItems.filter {
                                selectedIds[it.id] == true
                            }
                            if (selectedItems.isEmpty()) {
                                showSelectionError = true
                            } else {
                                invalidIds = onStart(selectedItems, quantities.toMap())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_next_trip"),
                        icon = PfIcons.ArrowRight,
                        loading = isStarting,
                        minHeight = 48.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun ReusableProductRow(
    item: ShoppingTripItem,
    selected: Boolean,
    quantity: String,
    hasError: Boolean,
    enabled: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onQuantityChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PfCheck(
                checked = selected,
                onCheckedChange = onSelectedChange,
                enabled = enabled,
                modifier = Modifier.testTag("reuse_item_${item.id}")
            )
            Text(
                text = item.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = PfSpace.S)
                    .alpha(if (selected) 1f else 0.5f),
                style = MaterialTheme.typography.bodyLarge,
                color = PfColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .heightIn(min = 36.dp)
                    .alpha(if (selected) 1f else 0.4f)
                    .background(
                        PfColors.SurfaceHigh,
                        RoundedCornerShape(PfRadius.Small)
                    )
                    .border(
                        1.5.dp,
                        if (hasError) PfColors.Danger else Color.Transparent,
                        RoundedCornerShape(PfRadius.Small)
                    )
                    .padding(horizontal = PfSpace.S),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = quantity,
                    onValueChange = onQuantityChange,
                    modifier = Modifier.testTag("reuse_quantity_${item.id}"),
                    enabled = enabled && selected,
                    singleLine = true,
                    textStyle = PfNumeric.copy(
                        color = PfColors.TextPrimary,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(PfColors.Accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
            Text(
                text = item.unit,
                modifier = Modifier
                    .width(56.dp)
                    .padding(start = PfSpace.S, end = PfSpace.XS),
                style = PfNumeric,
                color = PfColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (hasError) {
            Text(
                text = "Use uma quantidade maior que zero.",
                modifier = Modifier.padding(start = 48.dp, bottom = PfSpace.S),
                style = MaterialTheme.typography.labelMedium,
                color = PfColors.Danger
            )
        }
        PfDivider(modifier = Modifier.padding(start = 48.dp))
    }
}
