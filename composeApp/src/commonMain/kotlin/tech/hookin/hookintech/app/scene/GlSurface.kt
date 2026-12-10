package tech.hookin.hookintech.app.scene

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.hookin.hookintech.graphics.Gl

/** Something that the graphics card draws. All of it runs on one thread, which may not be the main one. */
interface GlScene {
    /** The surface's size in dp, and how many pixels are drawn per dp. */
    fun resize(width: Float, height: Float, pixelRatio: Float)

    /** Moves everything on by that much time, and draws it. */
    fun frame(seconds: Float)
    fun dispose()
}

/**
 * A surface for a scene. It lies behind what is drawn later, and takes no touches. The lowest one
 * is the [isGround]: it has smooth edges and the background's color, while others are see-through.
 * The system may take the surface away at times; then the scene is created anew. At most
 * [pixelRatio] pixels are drawn per dp.
 */
@Composable
expect fun GlSurface(
    modifier: Modifier,
    pixelRatio: Float,
    isGround: Boolean,
    isRunning: Boolean,
    create: (Gl) -> GlScene,
)
