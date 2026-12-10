package tech.hookin.hookintech.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.Palette

/** Tells when it comes into view or leaves it. */
fun Modifier.watchVisibility(onChange: (Boolean) -> Unit): Modifier =
    onGloballyPositioned { onChange(!it.boundsInWindow().isEmpty) }

private const val SHIMMER_MILLIS = 7000

/** Share of the time in which the light moves. Then it rests. */
private const val SHIMMER_MOVES = 0.65f

/** A light that glides across and then rests: -1 is left of it all, 1 is right of it. */
@Composable
fun shimmer(): State<Float> {
    if (LocalStillness.current) return remember { mutableFloatStateOf(-1f) }
    val move = infiniteRepeatable<Float>(tween(SHIMMER_MILLIS, easing = LinearEasing))
    return rememberInfiniteTransition().animateFloat(-1f, -1 + 2 / SHIMMER_MOVES, move)
}

/** Where the light of the [shimmer] is, over something of that size. */
fun shimmerBrush(position: Float, width: Float): Brush {
    val left = position * width
    return Brush.linearGradient(
        0.15f to Color.Transparent,
        0.5f to Palette.shimmer,
        0.85f to Color.Transparent,
        start = Offset(left, 0f),
        end = Offset(left + width, 0f),
    )
}

/** The line above the footer. */
@Composable
fun ShimmeringLine() {
    val light = shimmer()
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawRect(Palette.edge)
        drawRect(shimmerBrush(light.value, size.width))
    }
}
