package tech.hookin.hookintech.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The size of the app's window. */
data class Window(val width: Dp, val height: Dp) {
    /** At least a phone lying on its side. */
    val isWide get() = width >= 640.dp

    /** At least a tablet. */
    val isLarge get() = width >= 768.dp

    /** At least a tablet lying on its side. */
    val isHuge get() = width >= 1024.dp
}

val LocalWindow = compositionLocalOf { Window(360.dp, 640.dp) }

/** The visitor does not want things to move. */
val LocalStillness = compositionLocalOf { false }

@Composable
expect fun prefersStillness(): Boolean
