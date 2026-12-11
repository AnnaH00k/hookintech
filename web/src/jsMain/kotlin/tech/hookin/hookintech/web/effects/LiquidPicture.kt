package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import kotlin.math.hypot
import kotlin.random.Random
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.khronos.webgl.Float32Array
import org.khronos.webgl.get
import org.khronos.webgl.set
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.Image
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.web.asset
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.scene.discard
import tech.hookin.hookintech.web.scene.resize
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css

/** A picture that behaves like water: it sways, and ripples where the pointer moves over its section. */
@Composable
fun LiquidPicture(picture: Picture, classes: String) = Div({
    css(classes)
    ref { container ->
        val cleanup = Cleanup()
        var isGone = false
        val image = Image()
        image.src = asset(picture.path)
        image.asDynamic().decode().then { if (!isGone) startWater(container, image, cleanup) }
        onDispose {
            isGone = true
            cleanup.run()
        }
    }
}) {
    PictureView(picture, 1600, 900, "absolute inset-0 h-full w-full object-cover", isUrgent = true)
}

private const val MAX_PIXEL_RATIO = 1.5

/** Rings beyond this many replace the oldest one. */
private const val RINGS = 12

/** A new ring starts after the pointer moved this far, in pixels. */
private const val RING_WAY = 36.0

/** Without a pointer, a drop falls this often, in seconds. */
private const val DROP_EVERY = 2.2f
private const val MAX_STEP = 0.05f
private const val OLD = 100f

private fun startWater(container: HTMLElement, image: Image, cleanup: Cleanup) {
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    val gl = canvas.getContext("webgl2").asDynamic() ?: return
    val program = createProgram(gl)
    if (program == null) {
        canvas.discard()
        return
    }
    canvas.style.position = "absolute"
    canvas.setAttribute("aria-hidden", "true")
    container.appendChild(canvas)
    cleanup.add { canvas.discard() }

    gl.bindTexture(gl.TEXTURE_2D, gl.createTexture())
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, image)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.MIRRORED_REPEAT)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.MIRRORED_REPEAT)
    gl.useProgram(program)
    val sizePlace = gl.getUniformLocation(program, "size")
    val coverPlace = gl.getUniformLocation(program, "cover")
    val timePlace = gl.getUniformLocation(program, "time")
    val ringsPlace = gl.getUniformLocation(program, "rings")

    var width = 1f
    var height = 1f
    cleanup.watchSize(container) {
        width = container.clientWidth.toFloat()
        height = container.clientHeight.toFloat()
        canvas.resize(width, height, window.devicePixelRatio.coerceAtMost(MAX_PIXEL_RATIO).toFloat())
        gl.viewport(0, 0, canvas.width, canvas.height)
    }

    // Place and age of each ring
    val rings = Float32Array(RINGS * 3)
    for (index in 0 until RINGS) rings[index * 3 + 2] = OLD
    var next = 0
    var idle = DROP_EVERY
    fun drop(x: Float, y: Float) {
        rings[next * 3] = x
        rings[next * 3 + 1] = y
        rings[next * 3 + 2] = 0f
        next = (next + 1) % RINGS
        idle = 0f
    }

    var lastX = 0.0
    var lastY = 0.0
    for (type in listOf("pointermove", "pointerdown")) cleanup.listen(container.section(), type) {
        it as PointerEvent
        val box = container.getBoundingClientRect()
        val x = it.clientX - box.left
        val y = it.clientY - box.top
        if (type == "pointerdown" || hypot(x - lastX, y - lastY) > RING_WAY) {
            lastX = x
            lastY = y
            drop(x.toFloat(), y.toFloat())
        }
    }

    var time = 0f
    val loop = FrameLoop { seconds ->
        val delta = seconds.coerceAtMost(MAX_STEP)
        time += delta
        idle += delta
        for (index in 0 until RINGS) rings[index * 3 + 2] = rings[index * 3 + 2] + delta
        if (idle > DROP_EVERY) drop(Random.nextFloat() * width, Random.nextFloat() * height)
        // The picture covers the area, and what is too much is cut off on both sides.
        val scale = maxOf(width / image.naturalWidth, height / image.naturalHeight)
        gl.uniform2f(sizePlace, width, height)
        gl.uniform2f(coverPlace, width / (image.naturalWidth * scale), height / (image.naturalHeight * scale))
        gl.uniform1f(timePlace, time)
        gl.uniform3fv(ringsPlace, rings)
        gl.drawArrays(gl.TRIANGLES, 0, 3)
    }
    cleanup.watchVisibility(container) { loop.isRunning = it }
    cleanup.add { loop.isRunning = false }
}

private fun createProgram(gl: dynamic): dynamic {
    val program = gl.createProgram()
    fun add(type: dynamic, source: String) {
        val shader = gl.createShader(type)
        gl.shaderSource(shader, source)
        gl.compileShader(shader)
        gl.attachShader(program, shader)
    }
    add(gl.VERTEX_SHADER, VERTEX_SHADER)
    add(gl.FRAGMENT_SHADER, FRAGMENT_SHADER)
    gl.linkProgram(program)
    return if (gl.getProgramParameter(program, gl.LINK_STATUS) as Boolean) program else null
}

/** One triangle that covers everything. */
private const val VERTEX_SHADER = """#version 300 es
out vec2 place;
void main() {
  vec2 corner = vec2(gl_VertexID == 1 ? 3.0 : -1.0, gl_VertexID == 2 ? 3.0 : -1.0);
  place = vec2(corner.x * 0.5 + 0.5, 0.5 - corner.y * 0.5);
  gl_Position = vec4(corner, 0.0, 1.0);
}
"""

private const val FRAGMENT_SHADER = """#version 300 es
precision highp float;
in vec2 place;
uniform sampler2D picture;
uniform vec2 size;
uniform vec2 cover;
uniform float time;
uniform vec3 rings[$RINGS];
out vec4 result;

void main() {
  vec2 spot = place * size;
  // The swell
  vec2 push = vec2(
    sin(spot.y * 0.013 + time * 0.8) + sin(spot.y * 0.031 - time * 0.5 + spot.x * 0.008),
    cos(spot.x * 0.011 + time * 0.7) + sin(spot.x * 0.027 + time * 0.6 - spot.y * 0.009)
  ) * 2.6;
  for (int i = 0; i < $RINGS; i++) {
    float age = rings[i].z;
    if (age > 3.0) continue;
    vec2 off = spot - rings[i].xy;
    float far = length(off) + 0.001;
    float front = (far - age * 240.0) / (34.0 + age * 30.0);
    push += off / far * sin((far - age * 240.0) * 0.07) * exp(-front * front) * exp(-age * 1.5) * 20.0;
  }
  vec2 uv = (place - 0.5) * cover + 0.5 - push / size * cover;
  vec3 color = texture(picture, uv).rgb;
  color += dot(push, vec2(-0.6, -0.8)) * 0.006;
  result = vec4(color, 1.0);
}
"""
