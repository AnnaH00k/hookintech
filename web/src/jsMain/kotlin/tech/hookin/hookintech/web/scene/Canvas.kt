package tech.hookin.hookintech.web.scene

import kotlin.js.Promise
import kotlinx.browser.document
import kotlinx.browser.window
import org.khronos.webgl.Int8Array
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.Element
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.Image
import org.w3c.dom.events.Event
import org.w3c.dom.events.EventTarget
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.graphics.WebGl
import tech.hookin.hookintech.graphics.WebGl2Context
import tech.hookin.hookintech.web.asset

/** Fetches a picture of the site and reads its pixels. */
internal fun loadPixels(path: String): Promise<Pixels> {
    val image = Image()
    image.src = asset(path)
    return image.asDynamic().decode().unsafeCast<Promise<Unit>>().then {
        val canvas = document.createElement("canvas") as HTMLCanvasElement
        canvas.width = image.naturalWidth
        canvas.height = image.naturalHeight
        val context = canvas.getContext("2d") as CanvasRenderingContext2D
        context.drawImage(image, 0.0, 0.0)
        val data = context.getImageData(0.0, 0.0, canvas.width.toDouble(), canvas.height.toDouble()).data
        // The same bytes under another name, as Kotlin knows no unsigned ones here.
        Pixels(canvas.width, canvas.height, Int8Array(data.buffer).unsafeCast<ByteArray>())
    }
}

/** Where a scene is drawn, or null if this browser cannot do it. */
internal fun HTMLCanvasElement.openGl(isSmooth: Boolean): Gl? {
    val options = js("({ alpha: true })")
    options.antialias = isSmooth
    return getContext("webgl2", options)?.let { WebGl(it.unsafeCast<WebGl2Context>()) }
}

/** Removes it and frees its graphics memory at once, since browsers allow only a few of these. */
internal fun HTMLCanvasElement.discard() {
    getContext("webgl2")?.asDynamic()?.getExtension("WEBGL_lose_context")?.loseContext()
    remove()
}

internal fun HTMLCanvasElement.resize(width: Float, height: Float, pixelRatio: Float) {
    this.width = kotlin.math.round(width * pixelRatio).toInt()
    this.height = kotlin.math.round(height * pixelRatio).toInt()
    style.width = "${width}px"
    style.height = "${height}px"
}

/** Calls [draw] before every frame, with the seconds since the last one, while it runs. */
internal class FrameLoop(private val draw: (Float) -> Unit) {
    private var request = 0
    private var last = 0.0

    var isRunning = false
        set(value) {
            if (field == value) return
            field = value
            if (value) {
                last = window.performance.now()
                request = window.requestAnimationFrame(::next)
            } else {
                window.cancelAnimationFrame(request)
            }
        }

    private fun next(now: Double) {
        val seconds = (now - last) / 1000
        last = now
        draw(seconds.toFloat())
        if (isRunning) request = window.requestAnimationFrame(::next)
    }
}

/** Collects what has to be undone when something leaves the page. */
internal class Cleanup {
    private val tasks = mutableListOf<() -> Unit>()

    fun add(task: () -> Unit) {
        tasks += task
    }

    fun listen(target: EventTarget, type: String, handle: (Event) -> Unit) {
        val options = js("({ passive: true })")
        target.asDynamic().addEventListener(type, handle, options)
        add { target.removeEventListener(type, handle) }
    }

    /** Tells when the size of any of them changes. */
    fun watchSize(vararg elements: Element, handle: () -> Unit) {
        @Suppress("UNUSED_VARIABLE") val callback = handle
        val observer = js("new ResizeObserver(function () { callback(); })")
        elements.forEach { observer.observe(it) }
        add { observer.disconnect() }
    }

    /** Tells when the element comes into view or leaves it. [share] of it has to be seen. */
    fun watchVisibility(element: Element, share: Double = 0.0, handle: (Boolean) -> Unit) {
        val callback: (Array<dynamic>) -> Unit = { entries -> handle(entries.last().isIntersecting as Boolean) }
        val options = js("({})")
        options.threshold = share
        val observer = createIntersectionObserver(callback, options)
        observer.observe(element)
        add { observer.disconnect() }
    }

    fun run() {
        tasks.asReversed().forEach { it() }
        tasks.clear()
    }
}

private fun createIntersectionObserver(
    @Suppress("UNUSED_PARAMETER") callback: (Array<dynamic>) -> Unit,
    @Suppress("UNUSED_PARAMETER") options: dynamic,
): dynamic = js("new IntersectionObserver(callback, options)")
