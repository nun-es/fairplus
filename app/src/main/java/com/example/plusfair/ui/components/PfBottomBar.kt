package com.example.plusfair.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.plusfair.ui.designsystem.PfIcons
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfGradients
import com.example.plusfair.ui.theme.pfSpec

enum class PfTab { Current, History }

/**
 * Barra inferior compacta (60dp): duas seções e o botão de adicionar ao centro,
 * que fica sempre à mão para o fluxo mais frequente do app.
 */
@Composable
fun PfBottomBar(
    selected: PfTab,
    onSelect: (PfTab) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PfColors.Background)
    ) {
        HorizontalDivider(color = PfColors.Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(60.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                label = "Feira",
                icon = PfIcons.Bag,
                selected = selected == PfTab.Current,
                onClick = { onSelect(PfTab.Current) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_current")
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PfGradients.Accent)
                    .clickable(role = Role.Button, onClick = onAdd)
                    .semantics { contentDescription = "Adicionar produto" }
                    .testTag("open_add_product"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PfIcons.Plus,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = PfColors.OnAccent
                )
            }
            NavItem(
                label = "Histórico",
                icon = PfIcons.History,
                selected = selected == PfTab.History,
                onClick = { onSelect(PfTab.History) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("open_history")
            )
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) PfColors.Accent else PfColors.TextTertiary,
        animationSpec = pfSpec(),
        label = "navTint"
    )
    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 20.dp else 0.dp,
        animationSpec = pfSpec(),
        label = "navIndicator"
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(indicatorWidth)
                .height(2.dp)
                .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                .background(PfColors.Accent)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint
            )
        }
    }
}
