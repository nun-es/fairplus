package dev.igornunes.minhafeira.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.igornunes.minhafeira.ui.theme.LocalPfPalette
import dev.igornunes.minhafeira.ui.theme.PfColors
import dev.igornunes.minhafeira.ui.theme.PfMotion
import dev.igornunes.minhafeira.ui.theme.PfRadius
import dev.igornunes.minhafeira.ui.theme.PfSpace
import dev.igornunes.minhafeira.ui.theme.pfSpec

// ───────────────────────── Estrutura ─────────────────────────

@Composable
fun PfDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = PfColors.Divider)
}

// ───────────────────────── Botões ─────────────────────────

enum class PfButtonStyle { Primary, Secondary, Text, Danger }

/**
 * Botão plano. Primary (acento sólido) só para a ação principal da tela;
 * Text para o resto.
 */
@Composable
fun PfButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PfButtonStyle = PfButtonStyle.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    minHeight: Dp = 44.dp
) {
    val container = when (style) {
        PfButtonStyle.Primary -> PfColors.Accent
        PfButtonStyle.Secondary -> PfColors.SurfaceHigh
        PfButtonStyle.Text -> Color.Transparent
        PfButtonStyle.Danger -> PfColors.Danger
    }
    val content = when (style) {
        PfButtonStyle.Primary -> PfColors.OnAccent
        PfButtonStyle.Secondary -> PfColors.TextPrimary
        PfButtonStyle.Text -> PfColors.Accent
        PfButtonStyle.Danger -> PfColors.OnAccent
    }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(PfRadius.Small),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.4f),
            disabledContentColor = content.copy(alpha = 0.6f)
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = content
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Botão de ícone com alvo de toque de 44dp e glifo de 20dp. */
@Composable
fun PfIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PfColors.TextSecondary,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        enabled = enabled
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = tint
        )
    }
}

// ───────────────────────── Seleção ─────────────────────────

/** Chip simples; alvo de toque de 48dp com visual de 32dp. */
@Composable
fun PfChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val container by animateColorAsState(
        if (selected) PfColors.AccentContainer else Color.Transparent,
        pfSpec(PfMotion.Fast), label = "chipContainer"
    )
    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(PfRadius.Small),
            color = container,
            border = BorderStroke(1.dp, if (selected) PfColors.Accent else PfColors.Outline)
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) PfColors.Accent else PfColors.TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

/** Marcador circular (estilo lista de tarefas). Alvo de toque de 48dp. */
@Composable
fun PfCheck(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val fill by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = pfSpec(PfMotion.Base),
        label = "checkFill"
    )
    val ring = PfColors.Outline
    val accent = PfColors.Accent
    val onAccent = PfColors.OnAccent
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            onValueChange = onCheckedChange
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(toggle)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val strokeWidth = 1.5.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            drawCircle(color = ring, radius = radius, style = Stroke(width = strokeWidth))
            if (fill > 0f) {
                drawCircle(color = accent, radius = radius * fill)
                val s = size.minDimension
                val path = Path().apply {
                    moveTo(s * 0.29f, s * 0.52f)
                    lineTo(s * 0.44f, s * 0.67f)
                    lineTo(s * 0.72f, s * 0.36f)
                }
                val measure = PathMeasure().apply { setPath(path, false) }
                val segment = Path()
                measure.getSegment(0f, measure.length * fill, segment, true)
                drawPath(
                    path = segment,
                    color = onAccent,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

// ───────────────────────── Progresso ─────────────────────────

@Composable
fun PfProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 3.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = pfSpec(400),
        label = "bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(PfColors.SurfaceHigh)
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(height)
                    .clip(CircleShape)
                    .background(PfColors.Accent)
            )
        }
    }
}

// ───────────────────────── Campos ─────────────────────────

/** Campo preenchido de 48dp; só ganha contorno no foco ou em erro. */
@Composable
fun PfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    fieldModifier: Modifier = Modifier,
    height: Dp = 48.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val isError = errorText != null
    val borderColor by animateColorAsState(
        when {
            isError -> PfColors.Danger
            focused -> PfColors.Accent
            else -> Color.Transparent
        },
        pfSpec(PfMotion.Fast), label = "fieldBorder"
    )
    val shape = RoundedCornerShape(PfRadius.Small)

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PfColors.TextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            textStyle = textStyle.copy(color = PfColors.TextPrimary, textAlign = textAlign),
            cursorBrush = SolidColor(PfColors.Accent),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interaction,
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height)
                        .clip(shape)
                        .background(PfColors.SurfaceHigh)
                        .border(1.5.dp, borderColor, shape)
                        .padding(horizontal = 14.dp),
                    contentAlignment = if (textAlign == TextAlign.Center) {
                        Alignment.Center
                    } else {
                        Alignment.CenterStart
                    }
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = PfColors.TextTertiary,
                            textAlign = textAlign
                        )
                    }
                    inner()
                }
            }
        )
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelMedium,
                color = PfColors.Danger,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

// ───────────────────────── Texto estrutural ─────────────────────────

/** Cabeçalho de seção: texto discreto em caixa normal, sem decoração. */
@Composable
fun PfSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (count != null) "$title · $count" else title,
            style = MaterialTheme.typography.labelLarge,
            color = PfColors.TextSecondary
        )
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

/** Estado vazio: só texto e, se houver, ações. Sem ilustração decorativa. */
@Composable
fun PfEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PfSpace.XL, vertical = PfSpace.XL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PfSpace.XS)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = PfColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = PfColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(PfSpace.M))
        actions()
    }
}

// ───────────────────────── Feedback ─────────────────────────

/** Diálogo de confirmação, plano e sem contorno. */
@Composable
fun PfAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PfRadius.Large),
            color = PfColors.Surface
        ) {
            Column(
                modifier = Modifier.padding(start = PfSpace.XL, end = PfSpace.L, top = PfSpace.XL, bottom = PfSpace.M),
                verticalArrangement = Arrangement.spacedBy(PfSpace.M)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PfColors.TextPrimary
                )
                CompositionLocalProvider(
                    LocalTextStyle provides
                        MaterialTheme.typography.bodyMedium.copy(color = PfColors.TextSecondary)
                ) {
                    content()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PfSpace.XS, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dismissButton()
                    confirmButton()
                }
            }
        }
    }
}

@Composable
fun PfSnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(hostState = state, modifier = modifier) { data: SnackbarData ->
        Snackbar(
            snackbarData = data,
            shape = RoundedCornerShape(PfRadius.Small),
            containerColor = PfColors.TextPrimary,
            contentColor = PfColors.Background,
            actionColor = if (LocalPfPalette.current.isDark) PfColors.OnAccent else PfColors.AccentContainer,
            modifier = Modifier.padding(horizontal = PfSpace.M, vertical = PfSpace.XS)
        )
    }
}
