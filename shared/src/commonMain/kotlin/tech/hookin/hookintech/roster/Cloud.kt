package tech.hookin.hookintech.roster

import kotlin.math.cos
import kotlin.math.sin
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Matrix
import tech.hookin.hookintech.graphics.Program

/** One portrait of the turntable: a cloud of points with its own air. */
internal class Cloud(private val gl: Gl, private val program: Program, private val portrait: Portrait) {
    private val count = portrait.count
    private val wind = Wind(count)
    private val homeX = FloatArray(count)
    private val homeY = FloatArray(count)
    private val model = Matrix.create()

    private var x = 0f
    private var y = 0f
    private var z = 0f
    private var scale = 1f
    private var pixelsPerUnit = 1f
    private var brightness = 1f
    private var time = 0f
    private var turn = 0f
    var isVisible = true

    /** Whether the points on the graphics card are where the wind has blown them. */
    private var isUpToDate = true

    private val pointBuffer = gl.createBuffer().also { gl.fill(it, portrait.points) }
    private val blownBuffer = gl.createBuffer().also { gl.fill(it, wind.offsets) }
    private val vertexArray = gl.createVertexArray().also {
        gl.bindVertexArray(it)
        gl.attribute(0, pointBuffer, size = 3, Portrait.FLOATS, offset = 0)
        gl.attribute(1, pointBuffer, size = 3, Portrait.FLOATS, offset = 3)
        gl.attribute(2, pointBuffer, size = 4, Portrait.FLOATS, offset = 6)
        gl.attribute(3, blownBuffer, size = 2, stride = 2, offset = 0)
    }

    /** Puts the cloud at its place. [size] is the portrait's width. */
    fun place(x: Float, y: Float, z: Float, size: Float, brightness: Float, pixelRatio: Float) {
        this.x = x
        this.y = y
        this.z = z
        this.brightness = brightness
        scale = size / (portrait.width * MARGIN)
        pixelsPerUnit = scale * pixelRatio
    }

    fun resizeAir(width: Float, height: Float, size: Float) = wind.resize(width, height, size * GUST_RADIUS)

    fun age(delta: Float) {
        time += delta
        turn = sin(time * TURN_SPEED) * TURN
    }

    fun blow(delta: Float) {
        if (wind.isAtRest) return
        val acrossX = cos(turn) * scale
        val acrossZ = sin(turn) * scale
        for (index in 0 until count) {
            val o = index * Portrait.FLOATS
            homeX[index] = x + portrait.points[o] * acrossX + portrait.points[o + 2] * acrossZ
            homeY[index] = -y - portrait.points[o + 1] * scale
        }
        wind.advance(delta, homeX, homeY)
        isUpToDate = false
    }

    fun movePointer(x: Float, y: Float) = wind.movePointer(x, y)
    fun losePointer() = wind.losePointer()

    /** Puts every point back in its place at once. */
    fun settle() {
        wind.reset()
        isUpToDate = false
    }

    /** Lets the points gather again from a loose cloud. */
    fun restart() {
        settle()
        time = 0f
    }

    fun draw(camera: FloatArray) {
        if (!isVisible) return
        if (!isUpToDate) {
            gl.update(blownBuffer, wind.offsets, wind.offsets.size)
            isUpToDate = true
        }
        Matrix.model(model, x, y, z, scale, turnY = turn)
        program["camera"] = camera
        program["model"] = model
        program["time"] = time
        program["pixelsPerUnit"] = pixelsPerUnit
        program["size"] = portrait.width.toFloat()
        program["gap"] = portrait.width * portrait.style.spacing
        program["brightness"] = brightness
        program["contrast"] = portrait.style.contrast
        program["gain"] = portrait.style.gain
        gl.bindVertexArray(vertexArray)
        gl.drawPoints(count)
    }

    fun dispose() {
        gl.deleteVertexArray(vertexArray)
        gl.deleteBuffer(pointBuffer)
        gl.deleteBuffer(blownBuffer)
    }

    companion object {
        /** Space around the picture, so drifting and turned points are not cut off. */
        private const val MARGIN = 1.12f
        private const val TURN = 0.12f
        private const val TURN_SPEED = 0.5f

        /** Radius of the gust around the pointer, as a share of the picture's width. */
        private const val GUST_RADIUS = 0.05f

        fun createProgram(gl: Gl) = Program(gl, VERTEX_SHADER, FRAGMENT_SHADER, listOf("place", "tint", "seed", "blown"))

        private const val VERTEX_SHADER = """#version 300 es
const vec3 BACKGROUND = vec3(0.039, 0.067, 0.035);
in vec3 place;
in vec3 tint;
in vec4 seed;
in vec2 blown;
uniform mat4 camera;
uniform mat4 model;
uniform float time;
uniform float pixelsPerUnit;
uniform float size;
uniform float gap;
uniform float brightness;
uniform float contrast;
uniform float gain;
out vec3 vTint;

void main() {
  // Gather: every point starts in a loose cloud and settles into the portrait.
  float gathered = clamp((time - seed.w * 0.9) / 1.8, 0.0, 1.0);
  gathered = 1.0 - pow(1.0 - gathered, 3.0);

  // Nearly still in the middle, so the face keeps its shape; looser towards the hair.
  float looseness = smoothstep(0.28, 0.5, length(place.xy) / size);
  float drift = size * (0.0004 + 0.022 * looseness * looseness * seed.z * seed.z);
  vec3 home = place + sin(time * (0.4 + seed.xyz * 0.5) + seed.yzx * 6.28) * drift;
  vec3 cloud = home * 1.1 + (seed.xyz - 0.5) * size * 0.3;

  vec3 clear = mix(tint, tint * tint * (3.0 - 2.0 * tint), contrast);
  vTint = mix(BACKGROUND, min(clear * gain, 1.0), brightness);
  vec4 spot = model * vec4(mix(cloud, home, gathered), 1.0);
  spot.xy += vec2(blown.x, -blown.y);
  gl_Position = camera * spot;
  gl_PointSize = (0.86 + seed.x * 0.14) * gap * pixelsPerUnit;
}
"""

        /** Each point is drawn as a tiny ball, lit from the upper left. */
        private const val FRAGMENT_SHADER = """#version 300 es
precision highp float;
in vec3 vTint;
out vec4 result;

void main() {
  vec2 p = gl_PointCoord * 2.0 - 1.0;
  float r2 = dot(p, p);
  if (r2 > 1.0) discard;
  float light = dot(vec3(p, sqrt(1.0 - r2)), normalize(vec3(-0.5, -0.6, 0.8)));
  result = vec4(vTint * (0.62 + 0.5 * max(light, 0.0)), 1.0);
}
"""
    }
}
