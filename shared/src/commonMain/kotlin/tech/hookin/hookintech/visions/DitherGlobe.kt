package tech.hookin.hookintech.visions

import kotlin.math.exp
import kotlin.math.sqrt
import kotlin.random.Random
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.graphics.Program

/**
 * The Earth as dots, one for each pixel of a picture that the globe fills to the edges. Sunlight
 * wanders across it, and an ordered dither decides which dots it wakes. A burst scatters them all.
 */
class DitherGlobe(private val gl: Gl, picture: Pixels, random: Random = Random) {
    private val dots = createDots(picture, random)
    private val count = dots.size / FLOATS
    private val cell = 2f / picture.width
    private val program = Program(gl, VERTEX_SHADER, FRAGMENT_SHADER, listOf("place", "light", "tint", "seed"))
    private val buffer = gl.createBuffer().also { gl.fill(it, dots) }
    private val vertexArray = gl.createVertexArray().also {
        gl.bindVertexArray(it)
        gl.attribute(0, buffer, size = 3, FLOATS, offset = 0)
        gl.attribute(1, buffer, size = 2, FLOATS, offset = 3)
        gl.attribute(2, buffer, size = 3, FLOATS, offset = 5)
        gl.attribute(3, buffer, size = 3, FLOATS, offset = 8)
    }

    private var width = 1f
    private var height = 1f
    private var pixelRatio = 1f
    private var x = 0f
    private var y = 0f
    private var radius = 1f
    private var time = 0f
    private var tiltX = 0f
    private var tiltY = 0f
    private var shownBurst = 0f

    /** Where the globe leans to, between -1 and 1. */
    var leanX = 0f
    var leanY = 0f

    /** 0 is a whole globe, 1 is dust. */
    var burst = 0f

    fun resize(width: Float, height: Float, pixelRatio: Float) {
        this.width = width.coerceAtLeast(1f)
        this.height = height.coerceAtLeast(1f)
        this.pixelRatio = pixelRatio
    }

    /** Puts the globe's middle there, counted from the upper left corner. */
    fun place(x: Float, y: Float, radius: Float) {
        this.x = x
        this.y = y
        this.radius = radius
    }

    /** Moves everything on by that much time, and draws it. */
    fun frame(seconds: Float) {
        val delta = seconds.coerceIn(0f, MAX_STEP)
        time += delta
        val step = 1 - exp(-LEAN_SPEED * delta)
        tiltX += (leanY * TILT - tiltX) * step
        tiltY += (leanX * TILT - tiltY) * step
        // Scroll wheels jump. The dots should not.
        shownBurst += (burst - shownBurst) * (1 - exp(-BURST_SPEED * delta))

        gl.beginFrame((width * pixelRatio).toInt(), (height * pixelRatio).toInt())
        gl.setBlending(true)
        program.use()
        program["width"] = width
        program["height"] = height
        program["pixelRatio"] = pixelRatio
        program["middleX"] = x
        program["middleY"] = y
        program["radius"] = radius
        program["cell"] = cell
        program["time"] = time
        program["burst"] = shownBurst
        program["tiltX"] = tiltX
        program["tiltY"] = tiltY
        gl.bindVertexArray(vertexArray)
        gl.drawPoints(count)
        gl.setBlending(false)
    }

    fun dispose() {
        gl.deleteVertexArray(vertexArray)
        gl.deleteBuffer(buffer)
        program.dispose()
    }

    companion object {
        const val MAX_PIXEL_RATIO = 2f
        internal const val FLOATS = 11
        private const val MAX_STEP = 0.05f
        private const val LEAN_SPEED = 3f
        private const val BURST_SPEED = 7f
        private const val TILT = 0.22f

        private const val SPRING = 0xA9C25F
        private const val GREENY = 0x7C9838
        private const val CREAM = 0xD7E0C5

        /** The order in which the dots of every 4 by 4 square light up, after Bryce Bayer. */
        private val bayer = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

        internal fun createDots(picture: Pixels, random: Random): FloatArray {
            val out = ArrayList<Float>()
            val size = picture.width
            for (row in 0 until picture.height) for (column in 0 until size) {
                val x = (column + 0.5f) * 2 / size - 1
                val y = 1 - (row + 0.5f) * 2 / size
                val distance = x * x + y * y
                if (distance >= 0.995f) continue
                val red = picture.red(column, row)
                val green = picture.green(column, row)
                val blue = picture.blue(column, row)
                val light = red * 0.3f + green * 0.59f + blue * 0.11f
                val color = when {
                    light > 0.62f -> CREAM
                    blue > red * 1.15f -> GREENY
                    else -> SPRING
                }
                out += listOf(x, y, sqrt(1 - distance))
                out += listOf(light, (bayer[row % 4 * 4 + column % 4] + 0.5f) / bayer.size)
                out += listOf((color shr 16 and 0xFF) / 255f, (color shr 8 and 0xFF) / 255f, (color and 0xFF) / 255f)
                repeat(3) { out += random.nextFloat() }
            }
            return out.toFloatArray()
        }

        private const val VERTEX_SHADER = """#version 300 es
in vec3 place;
in vec2 light;
in vec3 tint;
in vec3 seed;
uniform float width;
uniform float height;
uniform float pixelRatio;
uniform float middleX;
uniform float middleY;
uniform float radius;
uniform float cell;
uniform float time;
uniform float burst;
uniform float tiltX;
uniform float tiltY;
out vec4 vColor;
out float vSize;
const float EYE = 5.0;

void main() {
  // The sun goes back and forth, so that a part of the globe always sleeps.
  vec3 sun = normalize(vec3(sin(time * 0.22) * 1.1 - 0.2, 0.35, 0.75));
  float day = max(dot(place, sun), 0.0);
  float glow = (0.22 + light.x * 1.15) * (0.12 + day * 1.05);
  // In the burst, sleeping dots wake up too.
  bool isLit = glow > light.y || seed.x < burst * 0.35;

  float start = seed.y * 0.3;
  float far = clamp((burst - start) / (1.0 - start), 0.0, 1.0);
  far = far * far * (3.0 - 2.0 * far);
  vec3 p = place;
  p += normalize(place + (seed - 0.5) * 1.6) * far * (1.2 + seed.z * 3.6);
  p += sin(time * 0.6 + seed * 6.28) * 0.05 * far;

  float sx = sin(tiltX), cx = cos(tiltX);
  float angle = tiltY + far * (0.5 + seed.x);
  float sy = sin(angle), cy = cos(angle);
  p = vec3(p.x * cy + p.z * sy, p.y, p.z * cy - p.x * sy);
  p = vec3(p.x, p.y * cx - p.z * sx, p.z * cx + p.y * sx);

  float toEye = EYE - p.z;
  float near = EYE / max(toEye, 0.1);
  if (!isLit || toEye < 0.4) {
    gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
    gl_PointSize = 1.0;
    vColor = vec4(0.0);
    vSize = 1.0;
    return;
  }
  vec2 spot = vec2(middleX + p.x * radius * near, middleY - p.y * radius * near);
  gl_Position = vec4(spot.x / width * 2.0 - 1.0, 1.0 - spot.y / height * 2.0, 0.0, 1.0);
  vSize = clamp(cell * radius * 0.72 * near * pixelRatio, 1.0, 14.0 * pixelRatio);
  // A pixel more, for soft edges. Hard ones would make stripes of dots in different sizes.
  gl_PointSize = vSize + 1.0;
  vColor = vec4(tint, 1.0 - smoothstep(0.45, 1.0, far) * 0.8);
}
"""

        /** Square dots, as on an old screen. */
        private const val FRAGMENT_SHADER = """#version 300 es
precision highp float;
in vec4 vColor;
in float vSize;
out vec4 result;

void main() {
  vec2 off = abs(gl_PointCoord - 0.5) * (vSize + 1.0);
  vec2 covered = clamp(vSize * 0.5 - off + 0.5, 0.0, 1.0);
  result = vec4(vColor.rgb, vColor.a * covered.x * covered.y);
}
"""
    }
}
