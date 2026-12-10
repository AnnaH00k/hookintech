package tech.hookin.hookintech.app.scene

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/** A place on a surface, in dp from its upper left corner. */
data class Point(val x: Float, val y: Float)

/** Tells where a finger or a mouse is, and null when it is gone. Others still get the touches. */
@Composable
fun Modifier.followPointer(onMove: (Point?) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.first()
            onMove(if (change.pressed) Point(change.position.x / density, change.position.y / density) else null)
        }
    }
}
