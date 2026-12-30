package app.onepods.companion.presentation.overlays

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// A single progress value drives the surface, its contents and the reverse gesture.
internal fun alertProgress(entry: Float, pull: Float) =
    (entry - .7f * pull.coerceIn(0f, 1f)).coerceIn(0f, 1f)

internal fun reveal(progress: Float, start: Float, end: Float): Float {
    val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun collapseMillis(progress: Float, upwardDpPerSecond: Float): Int {
    val speed = (upwardDpPerSecond / 1800f).coerceIn(0f, 1f)
    return (280 * progress * (1f - .38f * speed)).roundToInt().coerceIn(90, 280)
}

internal data class AlertShape(val progress: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val inset = (size.width - 102.dp.toPx()).coerceAtLeast(0f) * (1f - progress) / 2
            val height = 29.dp.toPx() + (size.height - 29.dp.toPx()) * progress
            val radius = minOf(height / 2, 31.dp.toPx())
            Outline.Rounded(RoundRect(inset, 0f, size.width - inset, height, CornerRadius(radius)))
        }
}
