package com.example.plusfair.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

data class UnitOption(
    val label: String,
    val value: String
)

val commonUnitOptions = listOf(
    UnitOption("Unidade", "un"),
    UnitOption("Quilograma", "kg"),
    UnitOption("Litro", "L"),
    UnitOption("Dúzia", "dz"),
    UnitOption("Pacote", "pacote")
)

val otherUnitOptions = listOf(
    UnitOption("Grama", "g"),
    UnitOption("Miligrama", "mg"),
    UnitOption("Mililitro", "mL"),
    UnitOption("Caixa", "caixa"),
    UnitOption("Saco", "saco"),
    UnitOption("Fardo", "fardo"),
    UnitOption("Bandeja", "bandeja"),
    UnitOption("Garrafa", "garrafa"),
    UnitOption("Lata", "lata"),
    UnitOption("Pote", "pote"),
    UnitOption("Frasco", "frasco"),
    UnitOption("Maço", "maço"),
    UnitOption("Rolo", "rolo"),
    UnitOption("Metro", "m"),
    UnitOption("Outra", "outra")
)

val allUnitOptions = commonUnitOptions + otherUnitOptions

fun unitOptionFor(value: String): UnitOption =
    allUnitOptions.firstOrNull { it.value == value }
        ?: UnitOption(value.ifBlank { "Unidade" }, value.ifBlank { "un" })

@Composable
fun ProductEditorFields(
    name: String,
    onNameChange: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    unit: UnitOption,
    onChooseUnit: () -> Unit,
    nameError: Boolean,
    quantityError: Boolean,
    enabled: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_product_name"),
            enabled = enabled,
            singleLine = true,
            label = { Text("Nome do produto") },
            placeholder = { Text("Ex.: Arroz") },
            isError = nameError,
            supportingText = if (nameError) {
                { Text("Digite o nome do produto.") }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            OutlinedTextField(
                value = quantity,
                onValueChange = onQuantityChange,
                modifier = Modifier
                    .weight(0.43f)
                    .testTag("${testTagPrefix}_product_quantity"),
                enabled = enabled,
                singleLine = true,
                label = { Text("Quantidade") },
                isError = quantityError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp)
            )

            Box(modifier = Modifier.weight(0.57f)) {
                OutlinedTextField(
                    value = unit.label,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled,
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Unidade") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Escolher unidade"
                        )
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .testTag("${testTagPrefix}_unit_selector")
                        .clickable(enabled = enabled, onClick = onChooseUnit)
                )
            }
        }

        if (quantityError) {
            Text(
                text = "Use uma quantidade maior que zero.",
                modifier = Modifier.padding(start = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun UnitPickerDialog(
    selectedValue: String,
    onUnitSelected: (UnitOption) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(vertical = 20.dp)) {
                Text(
                    text = "Escolha a unidade",
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "As medidas mais usadas aparecem primeiro.",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    item {
                        UnitSectionTitle("Mais usadas")
                    }
                    items(commonUnitOptions, key = { it.value }) { option ->
                        UnitRow(option, selectedValue, onUnitSelected)
                    }
                    item {
                        UnitSectionTitle("Outras medidas")
                    }
                    items(otherUnitOptions, key = { it.value }) { option ->
                        UnitRow(option, selectedValue, onUnitSelected)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitSectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 24.dp, top = 14.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun UnitRow(
    option: UnitOption,
    selectedValue: String,
    onUnitSelected: (UnitOption) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onUnitSelected(option) }
            .padding(horizontal = 16.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = option.value == selectedValue,
            onClick = { onUnitSelected(option) }
        )
        Text(
            text = "${option.label} (${option.value})",
            modifier = Modifier.padding(start = 6.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
