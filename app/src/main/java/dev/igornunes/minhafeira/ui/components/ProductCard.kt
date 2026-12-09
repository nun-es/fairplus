package dev.igornunes.minhafeira.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.igornunes.minhafeira.data.Product
import dev.igornunes.minhafeira.ui.designsystem.PfCheck
import dev.igornunes.minhafeira.ui.designsystem.PfDivider
import dev.igornunes.minhafeira.ui.designsystem.PfIconButton
import dev.igornunes.minhafeira.ui.designsystem.PfIcons
import dev.igornunes.minhafeira.ui.formatQuantity
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.ui.theme.PfNumeric
import dev.igornunes.minhafeira.ui.theme.PfRadius
import dev.igornunes.minhafeira.ui.theme.pfSpec

/**
 * Linha de produto direto sobre o fundo: marcador, nome, quantidade e menu ⋮.
 * O divisor começa depois do marcador. Tocar na linha alterna "comprado".
 */
@Composable
fun ProductCard(
    product: Product,
    onPurchasedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quantity = remember(product.quantity) { formatQuantity(product.quantity) }
    var menuOpen by remember { mutableStateOf(false) }

    val nameColor by animateColorAsState(
        targetValue = if (product.purchased) PfColors.TextTertiary else PfColors.TextPrimary,
        animationSpec = pfSpec(),
        label = "rowName"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(pfSpec<IntSize>())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPurchasedChange(!product.purchased) }
                .heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PfCheck(
                checked = product.purchased,
                onCheckedChange = onPurchasedChange,
                modifier = Modifier.testTag("purchased_${product.id}")
            )

            Text(
                text = product.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = nameColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (product.purchased) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )

            Text(
                text = "$quantity ${product.unit}",
                style = PfNumeric,
                color = PfColors.TextSecondary,
                maxLines = 1
            )

            Box(
                modifier = Modifier.width(44.dp),
                contentAlignment = Alignment.Center
            ) {
                PfIconButton(
                    icon = PfIcons.More,
                    contentDescription = "Ações de ${product.name}",
                    onClick = { menuOpen = true },
                    tint = PfColors.TextTertiary,
                    modifier = Modifier.testTag("more_${product.id}")
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    shape = RoundedCornerShape(PfRadius.Medium),
                    containerColor = PfColors.Surface
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = {
                            Icon(PfIcons.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = PfColors.TextPrimary,
                            leadingIconColor = PfColors.TextSecondary
                        ),
                        modifier = Modifier.testTag("edit_${product.id}")
                    )
                    DropdownMenuItem(
                        text = { Text("Excluir", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = {
                            Icon(PfIcons.Trash, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = PfColors.Danger,
                            leadingIconColor = PfColors.Danger
                        ),
                        modifier = Modifier.testTag("delete_${product.id}")
                    )
                }
            }
        }
        PfDivider(modifier = Modifier.padding(start = 48.dp))
    }
}
