package dev.igornunes.minhafeira.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.igornunes.minhafeira.ui.designsystem.PfDivider
import dev.igornunes.minhafeira.ui.designsystem.PfIcons
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.ui.theme.pfSpec

enum class PfTab { Current, History }

/** Barra inferior plana de duas seções; o "adicionar" fica no botão flutuante. */
@Composable
fun PfBottomBar(
    selected: PfTab,
    onSelect: (PfTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PfColors.Background)
    ) {
        PfDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(56.dp)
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
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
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
