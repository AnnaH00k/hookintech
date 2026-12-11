package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.Image
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Design
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Visions
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.web.asset
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.scene.loadPixels
import tech.hookin.hookintech.web.scene.resize
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** A design concept in small. It plays by itself, until a pointer takes over from left to right. */
@Composable
fun DesignDemo(design: Design, classes: String, isSeen: () -> Boolean) = Div({
    css(classes)
    hideFromReaders()
    ref { container ->
        val cleanup = Cleanup()
        startDemo(container, drawingOf(design), isSeen, cleanup)
        onDispose { cleanup.run() }
    }
})

/** Draws a concept at a moment of its play, which goes from 0 to 1 and back. */
private fun interface Drawing {
    fun draw(pen: CanvasRenderingContext2D, width: Double, height: Double, play: Double, time: Double)
}

private const val MAX_PIXEL_RATIO = 2.0
private const val MAX_STEP = 0.05
private const val SPEED = 0.9

private const val NIGHT = "#0a1109"
private const val CREAM = "#d7e0c5"
private const val SPRING = "#a9c25f"
private const val GREENY = "#7c9838"
private const val FOREST = "#3f5220"

private fun startDemo(container: HTMLElement, drawing: Drawing, isSeen: () -> Boolean, cleanup: Cleanup) {
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    val pen = canvas.getContext("2d") as? CanvasRenderingContext2D ?: return
    container.appendChild(canvas)
    cleanup.add { canvas.remove() }
    val pixelRatio = window.devicePixelRatio.coerceAtMost(MAX_PIXEL_RATIO)
    var width = 1.0
    var height = 1.0
    cleanup.watchSize(container) {
        width = container.clientWidth.toDouble()
        height = container.clientHeight.toDouble()
        canvas.resize(width.toFloat(), height.toFloat(), pixelRatio.toFloat())
    }

    var pointer: Double? = null
    for (type in listOf("pointerdown", "pointermove")) cleanup.listen(container, type) {
        pointer = ((it as PointerEvent).clientX - container.getBoundingClientRect().left) / width
    }
    for (type in listOf("pointerleave", "pointercancel")) cleanup.listen(container, type) { pointer = null }

    var time = 0.0
    var play = 0.0
    val loop = FrameLoop { seconds ->
        if (!isSeen()) return@FrameLoop
        val delta = seconds.toDouble().coerceAtMost(MAX_STEP)
        time += delta
        val goal = pointer ?: (0.5 - cos(time * SPEED) / 2)
        play += (goal.coerceIn(0.0, 1.0) - play) * min(delta * 8, 1.0)
        pen.setTransform(pixelRatio, 0.0, 0.0, pixelRatio, 0.0, 0.0)
        pen.fillStyle = NIGHT
        pen.fillRect(0.0, 0.0, width, height)
        drawing.draw(pen, width, height, play, time)
    }
    cleanup.watchVisibility(container) { loop.isRunning = it }
    cleanup.add { loop.isRunning = false }
}

private fun drawingOf(design: Design): Drawing = when (design.page) {
    Page.Space -> dots()
    Page.Visions -> spiral()
    Page.HookedOnLife -> Drawing { pen, width, height, play, time -> pen.drawHouse(width, height, play, time) }
    Page.Politichiv -> letters(design)
    Page.Knowledge -> strips()
    Page.Nature -> layers(design)
    Page.Energy -> border(design)
    else -> water(design)
}

private fun photo(path: String) = Image().apply { src = asset(path) }

private fun photos(count: Int) = Visions.all.take(count).map { photo(it.picture.path) }

/** Fills the area with the picture, and cuts off what is too much. [shift] moves it, in shares of itself. */
private fun CanvasRenderingContext2D.cover(image: Image, x: Double, y: Double, width: Double, height: Double, shift: Double = 0.0) {
    if (!image.complete || image.naturalWidth == 0 || width <= 0 || height <= 0) return
    val scale = max(width / image.naturalWidth, height / image.naturalHeight)
    val cutWidth = width / scale
    val cutHeight = height / scale
    val left = ((image.naturalWidth - cutWidth) / 2 + shift * image.naturalWidth).coerceIn(0.0, image.naturalWidth - cutWidth)
    drawImage(image, left, (image.naturalHeight - cutHeight) / 2, cutWidth, cutHeight, x, y, width, height)
}

/** Runs [draw] once the picture is there. Before, it stays dark. */
private fun withPixels(path: String, draw: (Pixels) -> Drawing): Drawing {
    var drawing: Drawing? = null
    loadPixels(path).then { drawing = draw(it) }
    return Drawing { pen, width, height, play, time -> drawing?.draw(pen, width, height, play, time) }
}

private fun Pixels.light(x: Int, y: Int) = red(x, y) * 0.3f + green(x, y) * 0.59f + blue(x, y) * 0.11f

private class Dot(val x: Double, val y: Double, val wayX: Double, val wayY: Double)

private val bayer = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

/** How many dots the globe is wide. */
private const val DOTS = 72

private fun dots() = withPixels(EARTH) { picture ->
    val bright = ArrayList<Dot>()
    val dim = ArrayList<Dot>()
    for (row in 0 until DOTS) for (column in 0 until DOTS) {
        val x = (column + 0.5) * 2 / DOTS - 1
        val y = (row + 0.5) * 2 / DOTS - 1
        if (hypot(x, y) > 0.99) continue
        val light = picture.light(column * picture.width / DOTS, row * picture.height / DOTS)
        if (0.25 + light * 1.2 < (bayer[row % 4 * 4 + column % 4] + 0.5) / 16) continue
        val far = Random.nextDouble(0.3, 2.2)
        val dot = Dot(x, y, (x + Random.nextDouble(-0.5, 0.5)) * far, (y + Random.nextDouble(-0.5, 0.5)) * far)
        if (light > 0.5) bright += dot else dim += dot
    }
    Drawing { pen, width, height, play, _ ->
        val radius = min(width, height) * 0.4
        val size = radius * 2 / DOTS * 0.72
        val burst = play * play * play
        for ((color, group) in listOf(CREAM to bright, GREENY to dim)) {
            pen.fillStyle = color
            for (dot in group) pen.fillRect(
                width / 2 + (dot.x + dot.wayX * burst) * radius,
                height / 2 + (dot.y + dot.wayY * burst) * radius,
                size, size,
            )
        }
    }
}

private fun spiral(): Drawing {
    val pictures = photos(7)
    return Drawing { pen, width, height, play, _ ->
        val cardHeight = min(height * 0.42, width * 0.4)
        val cards = pictures.mapIndexed { index, picture -> (index - play * (pictures.size - 1)) to picture }
        for ((place, picture) in cards.sortedBy { cos(it.first * 1.0) }) {
            val angle = place * 1.0
            val near = 0.65 + 0.35 * cos(angle)
            val cardWidth = cardHeight * 0.8 * near * max(kotlin.math.abs(cos(angle * 0.5)), 0.2)
            val x = width / 2 + sin(angle) * min(width * 0.32, cardHeight * 1.2)
            val y = height / 2 + place * cardHeight * 0.3
            pen.globalAlpha = 0.25 + 0.75 * (near - 0.3) / 0.7
            pen.cover(picture, x - cardWidth / 2, y - cardHeight * near / 2, cardWidth, cardHeight * near)
        }
        pen.globalAlpha = 1.0
    }
}

private class Slab(val half: Double, val low: Double, val high: Double, val top: String, val left: String, val right: String, val tip: Double = 1.0)

private val house = listOf(
    Slab(1.0, 0.0, 0.1, "#55702a", FOREST, "#2c3a16"),
    Slab(0.8, 0.1, 0.18, "#b8a27a", "#8c7a58", "#6b5d43"),
    Slab(0.72, 0.18, 0.72, CREAM, "#b3bea0", "#8f9a7d"),
    Slab(0.84, 0.72, 0.78, SPRING, GREENY, "#5f762b"),
    Slab(0.84, 0.78, 1.15, SPRING, GREENY, "#5f762b", tip = 0.02),
)

/** A little house from above. Its floors rise. */
private fun CanvasRenderingContext2D.drawHouse(width: Double, height: Double, play: Double, time: Double) {
    val unit = min(width * 0.36, height * 0.27)
    val apart = play * play * (3 - 2 * play)
    house.forEachIndexed { index, slab ->
        val lift = index * apart * 0.36 + sin(time * 1.4 + index) * 0.02 * apart
        fun base(high: Double) = height * 0.63 + apart * unit * 0.42 - (high + lift) * unit
        val low = base(slab.low)
        val high = base(slab.high)
        val bottom = slab.half * unit
        val top = bottom * slab.tip
        fun face(color: String, vararg corners: Pair<Double, Double>) {
            fillStyle = color
            beginPath()
            for ((x, y) in corners) lineTo(width / 2 + x, y)
            closePath()
            fill()
        }
        face(slab.left, -bottom to low, 0.0 to low + bottom / 2, 0.0 to high + top / 2, -top to high)
        face(slab.right, bottom to low, 0.0 to low + bottom / 2, 0.0 to high + top / 2, top to high)
        face(slab.top, -top to high, 0.0 to high + top / 2, top to high, 0.0 to high - top / 2)
    }
}

private const val RAMP = " .':;-=+*oxO#%@"
private const val NOISE = "abcdefghijklmnopqrstuvwxyz?!&%0123456789+=/"

private fun letters(design: Design) = withPixels(design.picture.path) { picture ->
    val range = 0 until picture.width * picture.height step 97
    val darkest = range.minOf { picture.light(it % picture.width, it / picture.width) }
    val lightest = range.maxOf { picture.light(it % picture.width, it / picture.width) }
    var drawn = -1
    var random = Random(0)
    Drawing { pen, width, height, play, time ->
        val size = (width / 48).coerceIn(8.0, 12.0)
        pen.font = "700 ${size}px ui-monospace, Consolas, monospace"
        pen.fillStyle = SPRING
        // The same letters for a moment, as a flicker at full speed hurts the eyes.
        drawn = (time * 10).toInt()
        random = Random(drawn)
        val step = pen.measureText("MMMMMMMMMM").width / 10
        val columns = (width / step).toInt() + 1
        val rows = (height / size).toInt() + 1
        val scale = max(width / picture.width, height / picture.height)
        for (row in 0 until rows) {
            val line = StringBuilder()
            for (column in 0 until columns) {
                val far = hypot(column * 2.0 / columns - 1, row * 2.0 / rows - 1)
                val isSettled = far < play * 2 - (row * 31 + column * 17) % 10 * 0.04
                val x = ((column * step - width / 2) / scale + picture.width / 2).toInt().coerceIn(0, picture.width - 1)
                val y = ((row * size - height / 2) / scale + picture.height / 2).toInt().coerceIn(0, picture.height - 1)
                val light = (picture.light(x, y) - darkest) / (lightest - darkest)
                line.append(if (isSettled) RAMP[(light * RAMP.length).toInt().coerceIn(0, RAMP.lastIndex)] else NOISE[random.nextInt(NOISE.length)])
            }
            pen.fillText(line.toString(), 0.0, (row + 1) * size)
        }
    }
}

private fun strips(): Drawing {
    val pictures = photos(4)
    return Drawing { pen, width, height, play, _ ->
        val gap = 6.0
        val shares = pictures.indices.map { 1 + 4 * max(0.0, 1 - kotlin.math.abs(play * pictures.lastIndex - it)) }
        val room = width - gap * pictures.lastIndex
        var x = 0.0
        pictures.forEachIndexed { index, picture ->
            val strip = room * shares[index] / shares.sum()
            pen.cover(picture, x, 0.0, strip, height)
            x += strip + gap
        }
    }
}

private fun layers(design: Design): Drawing {
    val far = photo(design.picture.path)
    return Drawing { pen, width, height, play, _ ->
        val way = play - 0.5
        pen.cover(far, 0.0, 0.0, width, height, shift = way * 0.08)
        for ((layer, color) in listOf("#33461c", "#1c2a10", NIGHT).withIndex()) {
            val firHeight = height * (0.34 + layer * 0.2)
            val step = firHeight * 0.62
            val shift = way * -width * (0.12 + layer * 0.28)
            val ground = height * 1.04
            pen.fillStyle = color
            for (index in -4..(width / step).toInt() + 4) {
                // The front ones leave a view between them.
                if (layer == 2 && index % 3 != 0) continue
                val x = index * step + shift + layer * 23
                val own = firHeight * (0.8 + (index * 7 + layer * 3).mod(5) * 0.07)
                for (tier in 0..2) {
                    val tip = ground - own + tier * own * 0.22
                    val half = own * (0.15 + tier * 0.07)
                    pen.beginPath()
                    pen.moveTo(x, tip)
                    pen.lineTo(x + half, tip + own * 0.42)
                    pen.lineTo(x - half, tip + own * 0.42)
                    pen.fill()
                }
                pen.fillRect(x - own * 0.03, ground - own * 0.2, own * 0.06, own * 0.2)
            }
        }
    }
}

private fun border(design: Design): Drawing {
    val picture = photo(design.picture.path)
    return Drawing { pen, width, height, play, _ ->
        val x = width * (0.06 + play * 0.88)
        pen.cover(picture, 0.0, 0.0, width, height)
        pen.save()
        pen.beginPath()
        pen.rect(0.0, 0.0, x, height)
        pen.clip()
        // Takes the color out of what is there already. Not every browser knows filters.
        pen.asDynamic().globalCompositeOperation = "saturation"
        pen.fillStyle = "#777777"
        pen.fillRect(0.0, 0.0, x, height)
        pen.asDynamic().globalCompositeOperation = "multiply"
        pen.fillRect(0.0, 0.0, x, height)
        pen.restore()
        pen.fillStyle = CREAM
        pen.fillRect(x - 1.5, 0.0, 3.0, height)
        pen.beginPath()
        pen.arc(x, height / 2, 18.0, 0.0, 2 * PI)
        pen.fill()
    }
}

/** Rows this high sway together. */
private const val ROW = 3.0

private fun water(design: Design): Drawing {
    val picture = photo(design.picture.path)
    return Drawing { pen, width, height, play, time ->
        if (picture.complete && picture.naturalWidth > 0) {
            val strength = 2 + play * 16
            val edge = 24.0
            val scale = max((width + edge * 2) / picture.naturalWidth, (height + edge * 2) / picture.naturalHeight)
            val left = (picture.naturalWidth - (width + edge * 2) / scale) / 2
            val top = (picture.naturalHeight - height / scale) / 2
            for (row in 0 until (height / ROW).toInt() + 1) {
                val y = row * ROW
                val push = (sin(y * 0.035 + time * 2.2) + sin(y * 0.013 - time * 1.4)) * strength / 2
                val swell = sin(y * 0.025 + time * 1.7) * strength / 2
                pen.drawImage(
                    picture,
                    left, (top + (y + swell) / scale).coerceIn(0.0, picture.naturalHeight - ROW / scale),
                    (width + edge * 2) / scale, ROW / scale,
                    push - edge, y, width + edge * 2, ROW + 0.5,
                )
            }
        }
    }
}
