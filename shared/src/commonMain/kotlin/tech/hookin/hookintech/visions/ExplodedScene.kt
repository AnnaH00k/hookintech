package tech.hookin.hookintech.visions

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import tech.hookin.hookintech.graphics.Cubes
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Matrix
import tech.hookin.hookintech.graphics.Program

/** A model that comes apart, and shows its parts one after the other. */
class ExplodedScene(private val gl: Gl, private val model: Model) {
    private val program = Program(
        gl, VERTEX_SHADER, Cubes.fragmentShader, listOf("corner", "normal", "place", "size", "color", "away", "part"),
    )
    private val corners = gl.createBuffer().also { gl.fill(it, Cubes.box) }
    private val blocks = gl.createBuffer().also { gl.fill(it, blockData(model)) }
    private val vertexArray = gl.createVertexArray().also {
        gl.bindVertexArray(it)
        gl.attribute(0, corners, size = 3, Cubes.FLOATS_PER_VERTEX, offset = 0)
        gl.attribute(1, corners, size = 3, Cubes.FLOATS_PER_VERTEX, offset = 3)
        for (index in 0..3) gl.attribute(2 + index, blocks, size = 3, FLOATS, offset = index * 3, divisor = 1)
        gl.attribute(6, blocks, size = 1, FLOATS, offset = 12, divisor = 1)
    }
    private val view = Matrix.create()
    private val turn = Matrix.create()

    private var width = 1f
    private var height = 1f
    private var pixelRatio = 1f
    private var left = 0f
    private var top = 0f
    private var areaWidth = 1f
    private var areaHeight = 1f
    private var time = 0f
    private var shownSpread = 0f
    private var shownPart = -1f
    private var focus = 0f
    private var tiltX = 0f
    private var tiltY = 0f

    /** Where the model leans to, between -1 and 1. */
    var leanX = 0f
    var leanY = 0f

    /** 0 is whole, 1 is taken apart. */
    var spread = 0f

    /** The part to look at, or none if it is less than 0. */
    var part = -1

    fun resize(width: Float, height: Float, pixelRatio: Float) {
        this.width = width.coerceAtLeast(1f)
        this.height = height.coerceAtLeast(1f)
        this.pixelRatio = pixelRatio
    }

    /** Shows the model in that part of the canvas, counted from the upper left corner. */
    fun place(left: Float, top: Float, width: Float, height: Float) {
        this.left = left
        this.top = top
        areaWidth = width.coerceAtLeast(1f)
        areaHeight = height.coerceAtLeast(1f)
    }

    /** Moves everything on by that much time, and draws it. */
    fun frame(seconds: Float) {
        val delta = seconds.coerceIn(0f, MAX_STEP)
        time += delta
        val step = 1 - exp(-SPEED * delta)
        shownSpread += (spread - shownSpread) * step
        focus += ((if (part < 0) 0f else 1f) - focus) * step
        if (part >= 0) shownPart += (part - shownPart) * step
        tiltX += (leanY * TILT - tiltX) * step
        tiltY += (leanX * TILT - tiltY) * step

        gl.beginFrame((width * pixelRatio).toInt(), (height * pixelRatio).toInt())
        // So much of the world is seen between the middle and the upper edge of the area.
        val share = model.whole.reach + (model.apart.reach - model.whole.reach) * shownSpread
        val reach = max(share, SIDE * areaHeight / areaWidth) * height / areaHeight
        Matrix.perspective(view, DISTANCE / reach, width / height, NEAR, FAR, DISTANCE)
        Matrix.model(turn, 0f, 0f, 0f, 1f, 0.42f + tiltX, -0.55f + sin(time * 0.25f) * 0.18f + tiltY)

        program.use()
        program["view"] = view
        program["turn"] = turn
        program["shiftX"] = (left + areaWidth / 2) / width * 2 - 1
        program["shiftY"] = 1 - (top + areaHeight / 2) / height * 2
        program["middle"] = model.whole.middle + (model.apart.middle - model.whole.middle) * shownSpread
        program["spread"] = shownSpread
        program["chosen"] = shownPart
        program["focus"] = focus
        gl.bindVertexArray(vertexArray)
        gl.drawTriangles(Cubes.VERTICES, model.blocks.size)
    }

    fun dispose() {
        gl.deleteVertexArray(vertexArray)
        gl.deleteBuffer(corners)
        gl.deleteBuffer(blocks)
        program.dispose()
    }

    companion object {
        const val MAX_PIXEL_RATIO = 2f
        internal const val FLOATS = 13
        private const val MAX_STEP = 0.05f
        private const val SPEED = 6f
        private const val TILT = 0.16f
        private const val DISTANCE = 16f
        private const val NEAR = 4f
        private const val FAR = 40f

        /** Half the width of any model. */
        private const val SIDE = 4.4f

        internal fun blockData(model: Model): FloatArray = model.blocks.flatMap { block ->
            val vectors = listOf(block.place, block.size, Triple3(block.color.red, block.color.green, block.color.blue), block.away)
            vectors.flatMap { listOf(it.x, it.y, it.z) } + block.part.toFloat()
        }.toFloatArray()

        private const val VERTEX_SHADER = """#version 300 es
in vec3 corner;
in vec3 normal;
in vec3 place;
in vec3 size;
in vec3 color;
in vec3 away;
in float part;
uniform mat4 view;
uniform mat4 turn;
uniform float shiftX;
uniform float shiftY;
uniform float middle;
uniform float spread;
uniform float chosen;
uniform float focus;
out vec3 vNormal;
out vec3 vColor;

void main() {
  vec3 p = corner * size + place + away * spread;
  p.y -= middle;
  gl_Position = view * turn * vec4(p, 1.0);
  gl_Position.xy += vec2(shiftX, shiftY) * gl_Position.w;
  vNormal = mat3(turn) * normal;
  float isChosen = 1.0 - smoothstep(0.3, 0.7, abs(part - chosen));
  vColor = color * mix(1.0, mix(0.16, 1.35, isChosen), focus);
}
"""
    }
}
