package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random
import kotlinx.browser.document
import org.jetbrains.compose.web.dom.Pre
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.scene.loadPixels
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** A picture made of letters. They are noise at first, and settle from the middle outwards. The pointer stirs them up. */
@Composable
fun AsciiPicture(picture: Picture, classes: String) = Pre({
    css("ascii-picture $classes")
    hideFromReaders()
    ref { element ->
        val cleanup = Cleanup()
        var isGone = false
        loadPixels(picture.path).then { if (!isGone) Letters(element, it, cleanup).start() }
        onDispose {
            isGone = true
            cleanup.run()
        }
    }
})

private class Letters(private val element: HTMLElement, private val picture: Pixels, private val cleanup: Cleanup) {
    private var columns = 0
    private var rows = 0
    private var cellWidth = 1.0
    private var cellHeight = 1.0

    /** What each place shows in the end, and when that is. */
    private var settled = CharArray(0)
    private var arrival = FloatArray(0)

    private var time = 0f
    private var sinceDrawn = 0f
    private var pointerX = OUTSIDE
    private var pointerY = OUTSIDE

    fun start() {
        layOut()
        cleanup.watchSize(element) { layOut() }
        val section = element.section()
        cleanup.listen(section, "pointermove") {
            it as PointerEvent
            val box = element.getBoundingClientRect()
            pointerX = it.clientX - box.left
            pointerY = it.clientY - box.top
        }
        cleanup.listen(section, "pointerleave") { pointerX = OUTSIDE }
        val loop = FrameLoop(::frame)
        cleanup.watchVisibility(element) { loop.isRunning = it }
        cleanup.add { loop.isRunning = false }
    }

    private fun layOut() {
        val width = element.clientWidth
        val height = element.clientHeight
        if (width == 0 || height == 0) return
        cellHeight = (width / 95.0).coerceIn(9.0, 15.0)
        element.style.fontSize = "${cellHeight}px"
        element.style.lineHeight = "${cellHeight}px"
        // Every letter of a monospaced font is this wide, whichever one it is.
        val probe = document.createElement("span") as HTMLElement
        probe.textContent = "M".repeat(PROBE)
        element.textContent = ""
        element.appendChild(probe)
        cellWidth = probe.getBoundingClientRect().width / PROBE
        element.textContent = ""

        columns = (width / cellWidth).toInt() + 1
        rows = (height / cellHeight).toInt() + 1
        val scale = maxOf(width.toDouble() / picture.width, height.toDouble() / picture.height)
        val left = (picture.width - width / scale) / 2
        val top = (picture.height - height / scale) / 2
        val light = FloatArray(columns * rows) { index ->
            val x = (left + (index % columns + 0.5) * cellWidth / scale).toInt().coerceIn(0, picture.width - 1)
            val y = (top + (index / columns + 0.5) * cellHeight / scale).toInt().coerceIn(0, picture.height - 1)
            picture.red(x, y) * 0.3f + picture.green(x, y) * 0.59f + picture.blue(x, y) * 0.11f
        }
        val sorted = light.sortedArray()
        val dark = sorted[sorted.size / 50]
        val range = (sorted[sorted.size * 49 / 50] - dark).coerceAtLeast(0.01f)
        settled = CharArray(light.size) { RAMP[((light[it] - dark) / range * RAMP.length).toInt().coerceIn(0, RAMP.lastIndex)] }
        arrival = FloatArray(light.size) {
            val x = it % columns * 2f / columns - 1
            val y = it / columns * 2f / rows - 1
            0.5f + hypot(x, y) * 1.5f + Random.nextFloat() * 1.3f
        }
        draw()
    }

    private fun frame(seconds: Float) {
        time += seconds.coerceAtMost(0.1f)
        sinceDrawn += seconds
        if (sinceDrawn < STEP) return
        sinceDrawn = 0f
        draw()
    }

    private fun draw() {
        if (settled.isEmpty()) return
        val text = StringBuilder()
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val index = row * columns + column
                val isStirred = abs(row * cellHeight - pointerY) < STIR &&
                    hypot(column * cellWidth - pointerX, row * cellHeight - pointerY) < STIR * Random.nextDouble(0.4, 1.0)
                val isNoise = time < arrival[index] || isStirred || Random.nextInt(FLICKER) == 0
                text.append(if (isNoise) NOISE[Random.nextInt(NOISE.length)] else settled[index])
            }
            text.append('\n')
        }
        element.textContent = text.toString()
    }

    private companion object {
        const val RAMP = " .':;-=+*oxO#%@"
        const val NOISE = "abcdefghijklmnopqrstuvwxyz?!&%0123456789+=/.   "
        const val PROBE = 100

        /** Seconds from one picture to the next. Letters need no more. */
        const val STEP = 0.075f

        /** One letter of this many is always restless. */
        const val FLICKER = 260
        const val STIR = 90.0
        const val OUTSIDE = -1000.0
    }
}
