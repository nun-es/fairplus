package com.example.plusfair.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.plusfair.data.ShoppingTripWithItems
import com.example.plusfair.ui.components.TripHistoryRow
import com.example.plusfair.ui.designsystem.PfButton
import com.example.plusfair.ui.designsystem.PfButtonStyle
import com.example.plusfair.ui.designsystem.PfDivider
import com.example.plusfair.ui.designsystem.PfEmptyState
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfSpace

/** Aba "Histórico": feiras concluídas em lista simples, prontas para reaproveitar. */
@Composable
fun HistoryScreen(
    history: List<ShoppingTripWithItems>,
    onTripSelected: (ShoppingTripWithItems) -> Unit,
    onPrepareNextTrip: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("shopping_history_list"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + PfSpace.M,
            bottom = contentPadding.calculateBottomPadding() + PfSpace.L
        )
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = PfSpace.Screen)) {
                Text(
                    text = "Histórico",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PfColors.TextPrimary
                )
                Text(
                    text = when (history.size) {
                        0 -> "Suas feiras concluídas aparecem aqui."
                        1 -> "1 feira concluída"
                        else -> "${history.size} feiras concluídas"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = PfColors.TextSecondary
                )
            }
        }

        if (history.isEmpty()) {
            item(key = "empty") {
                PfEmptyState(
                    title = "Nada por aqui ainda",
                    message = "Ao concluir uma feira, ela fica salva para você reaproveitar.",
                    modifier = Modifier.padding(top = PfSpace.XXL)
                )
            }
        } else {
            item(key = "reuse_last") {
                PfButton(
                    text = "Repetir a última feira",
                    onClick = onPrepareNextTrip,
                    style = PfButtonStyle.Text,
                    modifier = Modifier
                        .padding(start = PfSpace.S, top = PfSpace.S)
                        .testTag("prepare_next_trip")
                )
            }
            item(key = "top_divider") {
                PfDivider(modifier = Modifier.fillMaxWidth())
            }
            items(
                items = history,
                key = { it.trip.id },
                contentType = { "shopping_trip" }
            ) { trip ->
                TripHistoryRow(trip = trip, onClick = { onTripSelected(trip) })
            }
        }
    }
}
