package com.example.plusfair

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.plusfair.ui.theme.PlusFairTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.plusfair.data.Product


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlusFairTheme {
                ScreenInitial()
            }


        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenInitial() {
    var product by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var selectedUnit by remember { mutableStateOf("un") }
    var expanded by remember { mutableStateOf(false) }

    val products = remember { mutableStateListOf<Product>() }

    val units = listOf(
        "un", "kg", "g", "mg", "L", "mL",
        "dz", "pacote", "caixa", "saco",
        "fardo", "bandeja", "garrafa",
        "lata", "pote", "frasco",
        "maço", "rolo", "m"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Minha Feira")
        Text("O que está faltando em casa?")

        TextField(
            value = product,
            onValueChange = { newText ->
                product = newText
            },
            label = { Text("Nome do produto") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = quantity,
                onValueChange = { newQuantity ->
                    quantity = newQuantity
                },
                label = { Text("Quantidade") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.weight(1f)
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.weight(1f)
            ) {
                TextField(
                    value = selectedUnit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Unidade") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable
                        )
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    units.forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                selectedUnit = unit
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                val parsedQuantity = quantity
                    .replace(',', '.')
                    .toDoubleOrNull()

                if (product.isNotBlank() &&
                    parsedQuantity != null &&
                    parsedQuantity > 0
                ) {
                    products.add(
                        Product(
                            name = product.trim(),
                            quantity = parsedQuantity,
                            unit = selectedUnit
                        )
                    )

                    product = ""
                    quantity = "1"
                    selectedUnit = "un"
                }
            }
        ) {
            Text("Adicionar produto")
        }

        products.forEach { item ->
            Text(
                text = "${item.name} - ${item.quantity} ${item.unit}"
            )
        }
    }
}



@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Minha Feira",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PlusFairTheme {
        Greeting("Android")
    }
}