package tech.hookin.hookintech.app.scene

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.SurfaceTexture
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import tech.hookin.hookintech.graphics.Gl

@Composable
actual fun GlSurface(
    modifier: Modifier,
    pixelRatio: Float,
    isGround: Boolean,
    isRunning: Boolean,
    create: (Gl) -> GlScene,
) = AndroidView(
    factory = { GlTextureView(it, pixelRatio, isGround, create) },
    modifier = modifier,
    update = { it.isWanted = isRunning },
)

/** Draws while it is wanted and its window is on the screen. */
@SuppressLint("ViewConstructor")
private class GlTextureView(
    context: Context,
    pixelRatio: Float,
    private val isGround: Boolean,
    private val create: (Gl) -> GlScene,
) : TextureView(context), TextureView.SurfaceTextureListener {
    private val density = resources.displayMetrics.density
    private val pixelRatio = pixelRatio.coerceAtMost(density)
    private var loop: GlLoop? = null
    private var isOnScreen = false

    var isWanted = true
        set(value) {
            field = value
            run()
        }

    init {
        isOpaque = isGround
        surfaceTextureListener = this
    }

    private fun run() {
        loop?.isRunning = isWanted && isOnScreen
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        isOnScreen = visibility == VISIBLE
        run()
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        loop = GlLoop(surface, isGround, create)
        resize(surface, width, height)
        run()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) =
        resize(surface, width, height)

    /** The surface may have fewer pixels than the screen has there. */
    private fun resize(surface: SurfaceTexture, width: Int, height: Int) {
        val share = pixelRatio / density
        surface.setDefaultBufferSize(
            (width * share).toInt().coerceAtLeast(1),
            (height * share).toInt().coerceAtLeast(1),
        )
        loop?.resize(width / density, height / density, pixelRatio)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        loop?.stop()
        loop = null
        // The loop releases the surface once it no longer draws on it.
        return false
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
}
