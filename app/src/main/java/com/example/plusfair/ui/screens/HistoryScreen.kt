package com.example.plusfair.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.plusfair.data.ShoppingTripWithItems
import com.example.plusfair.ui.components.TripHistoryCard
import com.example.plusfair.ui.designsystem.PfButton
import com.example.plusfair.ui.designsystem.PfButtonStyle
import com.example.plusfair.ui.designsystem.PfCard
import com.example.plusfair.ui.designsystem.PfEmptyState
import com.example.plusfair.ui.designsystem.PfIcons
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfSpace

/** Aba "Histórico": feiras concluídas, prontas para reaproveitar. */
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
            start = PfSpace.Screen,
            top = contentPadding.calculateTopPadding() + PfSpace.S,
            end = PfSpace.Screen,
            bottom = contentPadding.calculateBottomPadding() + PfSpace.L
        ),
        verticalArrangement = Arrangement.spacedBy(PfSpace.S)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(bottom = PfSpace.XS)) {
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
                    icon = PfIcons.History,
                    title = "Nada por aqui ainda",
                    message = "Ao concluir uma feira, ela fica salva para você reaproveitar na próxima.",
                    modifier = Modifier.padding(top = PfSpace.XL)
                )
            }
        } else {
            item(key = "reuse_last") {
                PfCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = PfColors.AccentContainer,
                    borderColor = PfColors.Accent.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.padding(start = PfSpace.L, end = PfSpace.M, top = PfSpace.M, bottom = PfSpace.M),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(PfSpace.M)
                    ) {
                        Text(
                            text = "Repetir a última feira",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                            color = PfColors.TextPrimary
                        )
                        PfButton(
                            text = "Preparar",
                            onClick = onPrepareNextTrip,
                            style = PfButtonStyle.Primary,
                            icon = PfIcons.ArrowRight,
                            modifier = Modifier.testTag("prepare_next_trip"),
                            minHeight = 40.dp
                        )
                    }
                }
            }
            items(
                items = history,
                key = { it.trip.id },
                contentType = { "shopping_trip" }
            ) { trip ->
                TripHistoryCard(trip = trip, onClick = { onTripSelected(trip) })
            }
        }
    }
}
