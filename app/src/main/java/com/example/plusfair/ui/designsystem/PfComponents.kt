package com.example.plusfair.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.window.Dialog
import com.example.plusfair.ui.theme.LocalReduceMotion
import com.example.plusfair.ui.theme.PfColors
import com.example.plusfair.ui.theme.PfGradients
import com.example.plusfair.ui.theme.PfMotion
import com.example.plusfair.ui.theme.PfNumeric
import com.example.plusfair.ui.theme.PfRadius
import com.example.plusfair.ui.theme.PfSpace
import com.example.plusfair.ui.theme.pfSpec

// ───────────────────────── Superfícies ─────────────────────────

/** Cartão base: superfície sólida com linha fina. Clicável quando recebe [onClick]. */
@Composable
fun PfCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = PfColors.Surface,
    brush: Brush? = null,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(PfRadius.Medium),
    borderColor: Color = PfColors.Hairline,
    content: @Composable () -> Unit
) {
    val inner: @Composable () -> Unit = {
        Box(
            modifier = if (brush != null) Modifier.background(brush) else Modifier
        ) { content() }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = color,
            border = BorderStroke(1.dp, borderColor),
            content = inner
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = color,
            border = BorderStroke(1.dp, borderColor),
            content = inner
        )
    }
}

// ───────────────────────── Botões ─────────────────────────

enum class PfButtonStyle { Primary, Secondary, Ghost, Danger }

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
    val colors = when (style) {
        PfButtonStyle.Primary -> ButtonDefaults.buttonColors(
            containerColor = PfColors.Accent,
            contentColor = PfColors.OnAccent,
            disabledContainerColor = PfColors.Accent.copy(alpha = 0.4f),
            disabledContentColor = PfColors.OnAccent.copy(alpha = 0.7f)
        )

        PfButtonStyle.Secondary -> ButtonDefaults.buttonColors(
            containerColor = PfColors.SurfaceHigh,
            contentColor = PfColors.TextPrimary,
            disabledContainerColor = PfColors.SurfaceHigh.copy(alpha = 0.5f),
            disabledContentColor = PfColors.TextTertiary
        )

        PfButtonStyle.Ghost -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = PfColors.TextSecondary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = PfColors.TextTertiary
        )

        PfButtonStyle.Danger -> ButtonDefaults.buttonColors(
            containerColor = PfColors.Danger,
            contentColor = PfColors.OnAccent,
            disabledContainerColor = PfColors.Danger.copy(alpha = 0.4f),
            disabledContentColor = PfColors.OnAccent.copy(alpha = 0.7f)
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(PfRadius.Medium),
        colors = colors,
        elevation = null,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = spinnerColor(style)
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

private fun spinnerColor(style: PfButtonStyle): Color = when (style) {
    PfButtonStyle.Secondary -> PfColors.TextPrimary
    PfButtonStyle.Ghost -> PfColors.TextSecondary
    else -> PfColors.OnAccent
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

// ───────────────────────── Chips e etiquetas ─────────────────────────

/** Chip em pílula. O alvo de toque é 48dp; o visual tem 34dp. */
@Composable
fun PfChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val container by animateColorAsState(
        if (selected) PfColors.AccentContainer else PfColors.SurfaceRaised,
        pfSpec(), label = "chipContainer"
    )
    val border by animateColorAsState(
        if (selected) PfColors.Accent.copy(alpha = 0.6f) else PfColors.Hairline,
        pfSpec(), label = "chipBorder"
    )
    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = container,
            border = BorderStroke(1.dp, border)
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .padding(horizontal = 14.dp),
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

/** Etiqueta compacta em fonte tabular, p. ex. "2,5 kg". */
@Composable
fun PfTag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = PfColors.TextSecondary,
    container: Color = PfColors.SurfaceHigh
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(container)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = PfNumeric,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ───────────────────────── Seleção ─────────────────────────

/** Marcador circular com traço animado. Alvo de toque de 48dp. */
@Composable
fun PfCheck(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val fill by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = pfSpec(),
        label = "checkFill"
    )
    val pop by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = if (LocalReduceMotion.current) {
            pfSpec()
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "checkPop"
    )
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
        Canvas(modifier = Modifier.size(22.dp).scale(pop)) {
            val strokeWidth = 1.75.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            // anel
            drawCircle(
                color = PfColors.HairlineStrong,
                radius = diameter / 2,
                style = Stroke(width = strokeWidth)
            )
            // preenchimento
            drawCircle(
                brush = PfGradients.Accent,
                radius = (diameter / 2) * fill,
                alpha = fill
            )
            // traço do check
            if (fill > 0.01f) {
                val s = size.minDimension
                val path = Path().apply {
                    moveTo(s * 0.28f, s * 0.52f)
                    lineTo(s * 0.43f, s * 0.67f)
                    lineTo(s * 0.73f, s * 0.35f)
                }
                val measure = PathMeasure().apply { setPath(path, false) }
                val segment = Path()
                measure.getSegment(0f, measure.length * fill, segment, true)
                drawPath(
                    path = segment,
                    color = PfColors.OnAccent,
                    style = Stroke(
                        width = 2.dp.toPx(),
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
fun PfProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    strokeWidth: Dp = 6.dp,
    content: @Composable () -> Unit = {}
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = pfSpec(500),
        label = "ring"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            drawArc(
                color = PfColors.SurfaceHigh,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
            if (animated > 0.001f) {
                rotate(-90f) {
                    drawArc(
                        brush = PfGradients.AccentSweep,
                        startAngle = 0f,
                        sweepAngle = 360f * animated,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = stroke
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun PfProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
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
                    .background(PfGradients.Accent)
            )
        }
    }
}

// ───────────────────────── Campos ─────────────────────────

/**
 * Campo de texto compacto (48dp) com rótulo acima. Borda acende no foco e
 * fica vermelha em erro.
 */
@Composable
fun PfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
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
            else -> PfColors.Hairline
        },
        pfSpec(PfMotion.Fast), label = "fieldBorder"
    )

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PfColors.TextSecondary,
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier.fillMaxWidth(),
            enabled = enabled,
            readOnly = readOnly,
            singleLine = true,
            textStyle = textStyle.copy(color = PfColors.TextPrimary, textAlign = textAlign),
            cursorBrush = SolidColor(PfColors.Accent),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interaction,
            visualTransformation = VisualTransformation.None,
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height)
                        .clip(RoundedCornerShape(PfRadius.Medium))
                        .background(PfColors.SurfaceRaised)
                        .border(
                            width = if (focused || isError) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(PfRadius.Medium)
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = when (textAlign) {
                        TextAlign.Center -> Alignment.Center
                        else -> Alignment.CenterStart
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
                modifier = Modifier.padding(start = 2.dp, top = 6.dp)
            )
        }
    }
}

// ───────────────────────── Estrutura de tela ─────────────────────────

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
            .heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = PfColors.TextSecondary,
            letterSpacing = 0.08.em
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = count.toString(),
                style = PfNumeric,
                color = PfColors.TextTertiary
            )
        }
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun PfEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PfSpace.XL, vertical = PfSpace.XXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PfSpace.S)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(PfRadius.Large))
                .background(PfColors.AccentContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = PfColors.Accent
            )
        }
        Spacer(Modifier.height(PfSpace.XS))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = PfColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = PfColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(PfSpace.S))
        actions()
    }
}

// ───────────────────────── Feedback ─────────────────────────

/** Diálogo de confirmação no padrão visual do app. */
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
            color = PfColors.SurfaceRaised,
            border = BorderStroke(1.dp, PfColors.Hairline)
        ) {
            Column(
                modifier = Modifier.padding(PfSpace.L),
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
                    horizontalArrangement = Arrangement.spacedBy(PfSpace.S, Alignment.End),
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
            shape = RoundedCornerShape(PfRadius.Medium),
            containerColor = PfColors.SurfaceHigh,
            contentColor = PfColors.TextPrimary,
            actionColor = PfColors.Accent,
            modifier = Modifier.padding(horizontal = PfSpace.M, vertical = PfSpace.XS)
        )
    }
}

/** Logotipo: quadrado arredondado com gradiente e um "+". */
@Composable
fun PfLogoMark(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(PfGradients.Accent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = PfIcons.Plus,
            contentDescription = null,
            modifier = Modifier.size(size * 0.64f),
            tint = PfColors.OnAccent
        )
    }
}
