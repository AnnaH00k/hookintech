package tech.hookin.hookintech.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import tech.hookin.hookintech.app.Palette

private const val LAYERS = 12
private const val STRENGTH = 0.2f

/** The glows of a page. The page itself draws them, so that they lie behind all of its content. */
class Orbs {
    var page: LayoutCoordinates? = null
    val places = mutableStateMapOf<Any, Rect>()
}

val LocalOrbs = staticCompositionLocalOf { Orbs() }

/** For the content of a page: draws the glows of everything in it. */
fun Modifier.drawOrbs(orbs: Orbs): Modifier =
    onPlaced { orbs.page = it }.drawBehind { orbs.places.values.forEach { drawOrb(it) } }

/** A glow in the background's color, in which the flying cubes vanish. */
@Composable
fun Modifier.orb(): Modifier {
    val orbs = LocalOrbs.current
    val key = remember { Any() }
    DisposableEffect(orbs) { onDispose { orbs.places.remove(key) } }
    return onGloballyPositioned { own ->
        orbs.page?.let { orbs.places[key] = it.localBoundingBoxOf(own, clipBounds = false) }
    }
}

/** The same for something that moves by itself. It lies behind its neighbors. */
fun Modifier.movingOrb(): Modifier = zIndex(-1f).drawBehind { drawOrb(Rect(Offset.Zero, size)) }

private fun DrawScope.drawOrb(place: Rect) {
    val reach = 44.dp.toPx()
    for (layer in LAYERS downTo 1) {
        val out = reach * layer / LAYERS
        drawRoundRect(
            Palette.background.copy(alpha = STRENGTH),
            topLeft = Offset(place.left - out, place.top - out),
            size = Size(place.width + out * 2, place.height + out * 2),
            cornerRadius = CornerRadius(out + 16.dp.toPx()),
        )
    }
}
