package dev.igornunes.minhafeira.ui.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Conjunto de ícones de traço fino (1.75) desenhados na grade de 24dp.
 * São monocromáticos: a cor vem do `tint` do Icon.
 */
object PfIcons {
    val Bag: ImageVector by lazy {
        icon("Bag") {
            moveTo(5.5f, 8.5f); lineTo(18.5f, 8.5f); lineTo(17.7f, 19.5f)
            lineTo(6.3f, 19.5f); close()
            moveTo(9f, 8.5f); lineTo(9f, 7.5f)
            arcTo(3f, 3f, 0f, false, true, 15f, 7.5f); lineTo(15f, 8.5f)
        }
    }

    val History: ImageVector by lazy {
        icon("History") {
            moveTo(3.5f, 12f)
            arcTo(8.5f, 8.5f, 0f, true, true, 20.5f, 12f)
            arcTo(8.5f, 8.5f, 0f, true, true, 3.5f, 12f)
            moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15f, 13.8f)
        }
    }

    val Plus: ImageVector by lazy {
        icon("Plus", width = 2f) {
            moveTo(12f, 5.5f); lineTo(12f, 18.5f)
            moveTo(5.5f, 12f); lineTo(18.5f, 12f)
        }
    }

    val Minus: ImageVector by lazy {
        icon("Minus", width = 2f) {
            moveTo(5.5f, 12f); lineTo(18.5f, 12f)
        }
    }

    val Check: ImageVector by lazy {
        icon("Check", width = 2f) {
            moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
        }
    }

    val More: ImageVector by lazy {
        icon("More", width = 2.6f) {
            moveTo(12f, 5.5f); lineTo(12f, 5.51f)
            moveTo(12f, 12f); lineTo(12f, 12.01f)
            moveTo(12f, 18.5f); lineTo(12f, 18.51f)
        }
    }

    val Edit: ImageVector by lazy {
        icon("Edit") {
            moveTo(4.5f, 19.5f); lineTo(4.5f, 16f); lineTo(15.7f, 4.8f)
            lineTo(19.2f, 8.3f); lineTo(8f, 19.5f); close()
            moveTo(13.2f, 7.3f); lineTo(16.7f, 10.8f)
        }
    }

    val Trash: ImageVector by lazy {
        icon("Trash") {
            moveTo(4.5f, 7f); lineTo(19.5f, 7f)
            moveTo(9.5f, 7f); lineTo(9.5f, 4.8f); lineTo(14.5f, 4.8f); lineTo(14.5f, 7f)
            moveTo(6.5f, 7f); lineTo(7.3f, 19f); lineTo(16.7f, 19f); lineTo(17.5f, 7f)
            moveTo(10f, 10.8f); lineTo(10f, 15.5f)
            moveTo(14f, 10.8f); lineTo(14f, 15.5f)
        }
    }

    val ArrowRight: ImageVector by lazy {
        icon("ArrowRight") {
            moveTo(5f, 12f); lineTo(19f, 12f)
            moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f)
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            moveTo(6f, 6f); lineTo(18f, 18f)
            moveTo(18f, 6f); lineTo(6f, 18f)
        }
    }

    val Flag: ImageVector by lazy {
        icon("Flag") {
            moveTo(6f, 20f); lineTo(6f, 4.5f)
            moveTo(6f, 5f); lineTo(18f, 5f); lineTo(15.5f, 9f); lineTo(18f, 13f); lineTo(6f, 13f)
        }
    }

    val Alert: ImageVector by lazy {
        icon("Alert") {
            moveTo(12f, 4.5f); lineTo(21f, 19.5f); lineTo(3f, 19.5f); close()
            moveTo(12f, 10f); lineTo(12f, 14f)
            moveTo(12f, 16.8f); lineTo(12f, 16.81f)
        }
    }
}

private fun icon(
    name: String,
    width: Float = 1.75f,
    block: PathBuilder.() -> Unit
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    )
}.build()
