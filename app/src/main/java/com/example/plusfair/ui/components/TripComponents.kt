package com.example.plusfair.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.plusfair.data.ShoppingTripItem
import com.example.plusfair.data.ShoppingTripWithItems
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TripActionsCard(
    activeProductCount: Int,
    historyCount: Int,
    onCompleteTrip: () -> Unit,
    onPrepareNextTrip: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeProductCount == 0 && historyCount == 0) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Suas feiras",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (activeProductCount > 0) {
                    "Quando terminar as compras, salve esta lista para usar novamente."
                } else {
                    "Reaproveite uma lista anterior sem digitar tudo de novo."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (activeProductCount > 0) {
                FilledTonalButton(
                    onClick = onCompleteTrip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("complete_trip")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Concluir feira")
                }
            }

            if (historyCount > 0) {
                OutlinedButton(
                    onClick = onPrepareNextTrip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("prepare_next_trip")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Preparar próxima feira")
                }
                TextButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("open_history")
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Minhas feiras ($historyCount)")
                }
            }
        }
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (prepareNext) "Concluir e preparar outra?" else "Concluir esta feira?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("A lista atual será salva em Minhas feiras.")
                if (pendingCount > 0) {
                    Text(
                        text = "$pendingCount produto(s) ainda não foram marcados como comprados. Eles também serão preservados no histórico.",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isCompleting,
                modifier = Modifier.testTag("confirm_complete_trip")
            ) {
                if (isCompleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (prepareNext) "Concluir e continuar" else "Concluir")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isCompleting) {
                Text("Continuar minha feira")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun ShoppingHistoryDialog(
    history: List<ShoppingTripWithItems>,
    onTripSelected: (ShoppingTripWithItems) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Minhas feiras",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Abra uma lista para ver e reutilizar seus produtos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(history, key = { it.trip.id }) { trip ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTripSelected(trip) }
                                .testTag("history_trip_${trip.trip.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = 0.55f
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formatTripDate(trip.trip.completedAt),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${trip.items.size} produto(s)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Ver",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Fechar")
                }
            }
        }
    }
}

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
        mutableStateListOf<Long>().apply { addAll(tripItems.map(ShoppingTripItem::id)) }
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
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .padding(horizontal = 12.dp, vertical = 18.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp)) {
                    Text(
                        text = "Preparar próxima feira",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Escolha os produtos que você precisa comprar novamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTripDate(trip.trip.completedAt),
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            selectedIds.clear()
                            selectedIds.addAll(tripItems.map(ShoppingTripItem::id))
                            showSelectionError = false
                        },
                        enabled = !isStarting
                    ) {
                        Text("Selecionar todos")
                    }
                    TextButton(
                        onClick = {
                            selectedIds.clear()
                            showSelectionError = false
                        },
                        enabled = !isStarting
                    ) {
                        Text("Desmarcar todos")
                    }
                }
                HorizontalDivider()

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tripItems, key = ShoppingTripItem::id) { item ->
                        ReusableProductRow(
                            item = item,
                            selected = item.id in selectedIds,
                            quantity = quantities[item.id].orEmpty(),
                            hasError = item.id in invalidIds,
                            enabled = !isStarting,
                            onSelectedChange = { selected ->
                                if (selected && item.id !in selectedIds) selectedIds.add(item.id)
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

                if (showSelectionError) {
                    Text(
                        text = "Escolha pelo menos um produto.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Depois você poderá adicionar produtos diferentes na tela principal.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !isStarting) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            val selectedItems = tripItems.filter { it.id in selectedIds }
                            if (selectedItems.isEmpty()) {
                                showSelectionError = true
                            } else {
                                invalidIds = onStart(selectedItems, quantities.toMap())
                            }
                        },
                        enabled = !isStarting,
                        modifier = Modifier.testTag("start_next_trip")
                    ) {
                        if (isStarting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Iniciar com ${selectedIds.size}")
                        }
                    }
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 4.dp, top = 8.dp, end = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = onSelectedChange,
                enabled = enabled,
                modifier = Modifier.testTag("reuse_item_${item.id}")
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = onQuantityChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reuse_quantity_${item.id}"),
                        enabled = enabled && selected,
                        singleLine = true,
                        isError = hasError,
                        label = { Text("Quantidade") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = item.unit,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (hasError) {
                    Text(
                        text = "Use uma quantidade maior que zero.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

private fun formatTripDate(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"))
        .format(Date(timestamp))

private fun editableQuantity(quantity: Double): String =
    BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString().replace('.', ',')
