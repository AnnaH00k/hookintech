package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import kotlin.math.min
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.visions.DitherGlobe
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.scene.discard
import tech.hookin.hookintech.web.scene.loadPixels
import tech.hookin.hookintech.web.scene.openGl
import tech.hookin.hookintech.web.scene.resize
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

const val EARTH = "images/visions/earth.webp"

/** Windows at least this wide have room for the globe beside the words. */
private const val WIDE = 1024

/** How far the window has come when the globe is all dust. */
private const val BURST_END = 0.75f

/** How far the dots are apart before they gather. */
private const val DUST = 0.62f

/**
 * The Earth in dots. It bursts while the window moves through the section around it, whose style
 * learns about that as --progress. Or, if it [isGathering], it comes together from dust.
 */
@Composable
fun BurstingGlobe(classes: String, isGathering: Boolean = false) = Div({
    css(classes)
    hideFromReaders()
    ref { container ->
        val cleanup = Cleanup()
        var isGone = false
        val section = container.section()
        section.styleByScroll(cleanup)
        loadPixels(EARTH).then { if (!isGone) startGlobe(container, section, isGathering, it, cleanup) }
        onDispose {
            isGone = true
            cleanup.run()
        }
    }
})

private fun startGlobe(
    container: HTMLElement,
    section: HTMLElement,
    isGathering: Boolean,
    picture: Pixels,
    cleanup: Cleanup,
) {
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    val gl = canvas.openGl(isSmooth = false) ?: return
    val globe = DitherGlobe(gl, picture)
    container.appendChild(canvas)
    cleanup.add {
        globe.dispose()
        canvas.discard()
    }

    fun layOut() {
        val pixelRatio = window.devicePixelRatio.toFloat().coerceAtMost(DitherGlobe.MAX_PIXEL_RATIO)
        val width = container.clientWidth.toFloat()
        val height = container.clientHeight.toFloat()
        canvas.resize(width, height, pixelRatio)
        globe.resize(width, height, pixelRatio)
        if (width >= WIDE) globe.place(width * 0.72f, height * 0.53f, min(width * 0.2f, height * 0.31f))
        else globe.place(width * 0.5f, height * 0.3f, min(width * 0.31f, height * 0.165f))
    }
    layOut()
    cleanup.watchSize(container) { layOut() }
    cleanup.listen(window, "pointermove") {
        it as PointerEvent
        globe.leanX = it.clientX.toFloat() / window.innerWidth * 2 - 1
        globe.leanY = it.clientY.toFloat() / window.innerHeight * 2 - 1
    }

    val loop = FrameLoop { seconds ->
        val way = (section.scrollProgress().toFloat() / BURST_END).coerceAtMost(1f)
        globe.burst = if (isGathering) (1 - way) * DUST else way
        globe.frame(seconds)
    }
    cleanup.watchVisibility(section) { loop.isRunning = it }
    cleanup.add { loop.isRunning = false }
}
