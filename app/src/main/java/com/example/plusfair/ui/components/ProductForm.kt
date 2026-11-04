package com.example.plusfair.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.plusfair.data.ProductTemplate
import com.example.plusfair.ui.designsystem.PfButton
import com.example.plusfair.ui.designsystem.PfChip
import com.example.plusfair.ui.designsystem.PfIconButton
import com.example.plusfair.ui.designsystem.PfIcons
import com.example.plusfair.ui.designsystem.PfSectionHeader
import com.example.plusfair.ui.designsystem.PfTextField
import com.example.plusfair.ui.editableQuantity
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfNumeric
import com.example.plusfair.ui.theme.PfRadius
import com.example.plusfair.ui.theme.PfSpace
import com.example.plusfair.viewmodel.parseQuantity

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

/**
 * Bottom sheet padrão para criar/editar produto. O botão de confirmação fica
 * fixo no rodapé e o conteúdo acompanha o teclado.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProductSheet(
    title: String,
    submitLabel: String,
    submitTag: String,
    busy: Boolean,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !busy }
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = PfRadius.Sheet, topEnd = PfRadius.Sheet),
        containerColor = PfColors.SurfaceRaised,
        contentColor = PfColors.TextPrimary,
        scrimColor = PfColors.Scrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 2.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PfColors.HairlineStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = PfSpace.Screen)
                .padding(bottom = PfSpace.L),
            verticalArrangement = Arrangement.spacedBy(PfSpace.M)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    color = PfColors.TextPrimary
                )
                PfIconButton(
                    icon = PfIcons.Close,
                    contentDescription = "Fechar",
                    onClick = { if (!busy) onDismiss() }
                )
            }
            content()
            PfButton(
                text = submitLabel,
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(submitTag),
                icon = PfIcons.Check,
                loading = busy,
                minHeight = 48.dp
            )
        }
    }
}

@Composable
fun ProductEditorFields(
    name: String,
    onNameChange: (String) -> Unit,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    unit: UnitOption,
    onChooseUnit: () -> Unit,
    onUnitSelected: (UnitOption) -> Unit,
    nameError: Boolean,
    quantityError: Boolean,
    enabled: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    onDone: (() -> Unit)? = null,
    suggestions: List<ProductTemplate> = emptyList(),
    onSuggestionClick: (ProductTemplate) -> Unit = {},
    autoFocus: Boolean = false
) {
    val focusRequester = remember { FocusRequester() }
    if (autoFocus) {
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PfSpace.M)
    ) {
        PfTextField(
            value = name,
            onValueChange = onNameChange,
            label = "Produto",
            placeholder = "Ex.: Arroz",
            enabled = enabled,
            errorText = if (nameError) "Escreva o nome do produto." else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            fieldModifier = Modifier
                .focusRequester(focusRequester)
                .testTag("${testTagPrefix}_product_name")
        )

        if (suggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(PfSpace.S)) {
                items(suggestions, key = { it.name }) { suggestion ->
                    PfChip(
                        label = suggestion.name,
                        selected = false,
                        onClick = { onSuggestionClick(suggestion) },
                        modifier = Modifier.testTag("${testTagPrefix}_suggestion")
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PfSpace.M)
        ) {
            Column(modifier = Modifier.weight(1.25f)) {
                FieldLabel("Quantidade")
                QuantityStepper(
                    quantity = quantity,
                    onQuantityChange = onQuantityChange,
                    enabled = enabled,
                    testTagPrefix = testTagPrefix,
                    isError = quantityError,
                    onDone = onDone
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel("Unidade")
                UnitSelector(
                    unit = unit,
                    enabled = enabled,
                    onClick = onChooseUnit,
                    modifier = Modifier.testTag("${testTagPrefix}_unit_selector")
                )
            }
        }

        if (quantityError) {
            Text(
                text = "Use uma quantidade maior que zero.",
                style = MaterialTheme.typography.labelMedium,
                color = PfColors.Danger,
                modifier = Modifier.padding(start = 2.dp)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(PfSpace.XS)) {
            items(commonUnitOptions, key = { it.value }) { option ->
                PfChip(
                    label = option.value,
                    selected = option.value == unit.value,
                    onClick = { onUnitSelected(option) },
                    enabled = enabled,
                    modifier = Modifier.testTag("${testTagPrefix}_unit_chip_${option.value}")
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = PfColors.TextSecondary,
        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
    )
}

@Composable
private fun UnitSelector(
    unit: UnitOption,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(PfRadius.Medium))
            .background(PfColors.SurfaceRaised)
            .border(1.dp, PfColors.Hairline, RoundedCornerShape(PfRadius.Medium))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(start = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = unit.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = PfColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = PfIcons.ChevronDown,
            contentDescription = "Escolher unidade",
            modifier = Modifier.size(18.dp),
            tint = PfColors.TextSecondary
        )
    }
}

@Composable
private fun QuantityStepper(
    quantity: String,
    onQuantityChange: (String) -> Unit,
    enabled: Boolean,
    testTagPrefix: String,
    isError: Boolean,
    onDone: (() -> Unit)?
) {
    fun change(delta: Double) {
        val next = (parseQuantity(quantity) ?: 0.0) + delta
        if (next > 0) onQuantityChange(editableQuantity(next))
    }

    val shape = RoundedCornerShape(PfRadius.Medium)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(PfColors.SurfaceRaised)
            .border(
                width = if (isError) 1.5.dp else 1.dp,
                color = if (isError) PfColors.Danger else PfColors.Hairline,
                shape = shape
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PfIconButton(
            icon = PfIcons.Minus,
            contentDescription = "Diminuir quantidade",
            onClick = { change(-1.0) },
            enabled = enabled,
            tint = PfColors.TextPrimary,
            modifier = Modifier.testTag("${testTagPrefix}_quantity_minus")
        )
        BasicTextField(
            value = quantity,
            onValueChange = onQuantityChange,
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_product_quantity"),
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                color = PfColors.TextPrimary,
                textAlign = TextAlign.Center,
                fontFamily = PfNumeric.fontFamily
            ),
            cursorBrush = SolidColor(PfColors.Accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() })
        )
        PfIconButton(
            icon = PfIcons.Plus,
            contentDescription = "Aumentar quantidade",
            onClick = { change(1.0) },
            enabled = enabled,
            tint = PfColors.TextPrimary,
            modifier = Modifier.testTag("${testTagPrefix}_quantity_plus")
        )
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
                .heightIn(max = 520.dp),
            shape = RoundedCornerShape(PfRadius.Large),
            color = PfColors.SurfaceRaised,
            border = BorderStroke(1.dp, PfColors.Hairline)
        ) {
            Column(modifier = Modifier.padding(top = PfSpace.L)) {
                Text(
                    text = "Escolha a unidade",
                    modifier = Modifier.padding(horizontal = PfSpace.L),
                    style = MaterialTheme.typography.titleLarge,
                    color = PfColors.TextPrimary
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = PfSpace.S,
                        vertical = PfSpace.S
                    )
                ) {
                    item {
                        PfSectionHeader(
                            title = "Mais usadas",
                            modifier = Modifier.padding(horizontal = PfSpace.S)
                        )
                    }
                    items(commonUnitOptions, key = { it.value }) { option ->
                        UnitRow(option, selectedValue, onUnitSelected)
                    }
                    item {
                        PfSectionHeader(
                            title = "Outras medidas",
                            modifier = Modifier.padding(horizontal = PfSpace.S, vertical = PfSpace.XS)
                        )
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
private fun UnitRow(
    option: UnitOption,
    selectedValue: String,
    onUnitSelected: (UnitOption) -> Unit
) {
    val selected = option.value == selectedValue
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(PfRadius.Small))
            .background(if (selected) PfColors.AccentContainer else PfColors.SurfaceRaised)
            .clickable { onUnitSelected(option) }
            .padding(horizontal = PfSpace.M),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${option.label} (${option.value})",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) PfColors.Accent else PfColors.TextPrimary
        )
        if (selected) {
            Icon(
                imageVector = PfIcons.Check,
                contentDescription = "Selecionada",
                modifier = Modifier.size(18.dp),
                tint = PfColors.Accent
            )
        }
    }
    Spacer(Modifier.height(2.dp))
}
