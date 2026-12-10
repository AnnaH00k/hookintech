package tech.hookin.hookintech.roster

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Matrix
import tech.hookin.hookintech.graphics.ease

/**
 * A turntable of portraits. Each one is a 3D cloud of small balls; the front one drifts in the
 * wind of the pointer. Lengths are CSS pixels or dp; places are counted from the surface's upper
 * left corner.
 */
class RosterScene(private val gl: Gl, private val size: Int, selected: Int) {
    private val program = Cloud.createProgram(gl)
    private val clouds = arrayOfNulls<Cloud>(size)

    // Orthographic: no perspective, so the proportions of the pictures stay exact.
    private val camera = Matrix.create()
    private var width = 1f
    private var height = 1f
    private var pixelRatio = 1f
    private var stageWidth = 1f
    private var centerX = 0f
    private var centerY = 0f

    private var front = selected

    /** Where the table stands and where it turns to, in portraits. Not wrapped, so it takes the short way. */
    private var position = selected.toFloat()
    private var target = selected

    fun add(index: Int, portrait: Portrait) {
        clouds[index]?.dispose()
        clouds[index] = Cloud(gl, program, portrait).apply { resizeAir(width, height, stageWidth) }
    }

    /** The surface's size, and the square on it in which the front portrait stands. */
    fun layOut(width: Float, height: Float, pixelRatio: Float, stageLeft: Float, stageTop: Float, stageWidth: Float) {
        this.width = width.coerceAtLeast(1f)
        this.height = height.coerceAtLeast(1f)
        this.pixelRatio = pixelRatio
        this.stageWidth = stageWidth.coerceAtLeast(1f)
        centerX = stageLeft + stageWidth / 2 - width / 2
        centerY = height / 2 - stageTop - stageWidth / 2
        Matrix.orthographic(camera, this.width, this.height, this.stageWidth * 4)
        clouds.forEach { it?.resizeAir(width, height, stageWidth) }
    }

    fun select(index: Int) {
        if (index == front) return
        clouds[front]?.run {
            losePointer()
            settle()
        }
        var distance = (index - target).mod(size)
        if (distance > size / 2) distance -= size
        target += distance
        front = index
    }

    fun movePointer(x: Float, y: Float) {
        clouds[front]?.movePointer(x - width / 2, y - height / 2)
    }

    fun losePointer() {
        clouds[front]?.losePointer()
    }

    /** Puts the portraits together again, for the next time they are seen. */
    fun restart() = clouds.forEach { it?.restart() }

    /** Moves everything on by that much time, and draws it. */
    fun frame(seconds: Float) {
        val delta = seconds.coerceIn(0f, MAX_STEP)
        position += (target - position) * ease(TABLE_SPEED, delta)
        placeClouds()
        for (cloud in clouds) cloud?.age(delta)
        if (abs(target - position) < SETTLED) clouds[front]?.blow(delta)

        gl.beginFrame((width * pixelRatio).roundToInt(), (height * pixelRatio).roundToInt())
        program.use()
        for (cloud in clouds) cloud?.draw(camera)
    }

    private fun placeClouds() {
        val radius = min(stageWidth * TABLE_RADIUS, width * 0.4f)
        for (index in clouds.indices) {
            val cloud = clouds[index] ?: continue
            val angle = (index - position) / size * 2 * PI.toFloat()
            val nearness = cos(angle)
            // Cubed, so portraits shrink quickly once they leave the front.
            val half = (nearness + 1) / 2
            val share = half * half * half
            cloud.isVisible = nearness > HIDDEN_BEHIND
            cloud.place(
                x = centerX + sin(angle) * radius,
                y = centerY + (1 - share) * stageWidth * BACK_RISE,
                z = nearness * stageWidth,
                size = stageWidth * (BACK_SCALE + (1 - BACK_SCALE) * share),
                brightness = BACK_BRIGHTNESS + (1 - BACK_BRIGHTNESS) * share,
                pixelRatio = pixelRatio,
            )
        }
    }

    fun dispose() {
        clouds.forEach { it?.dispose() }
        program.dispose()
    }

    companion object {
        /** Always drawn at double size at least, because the tiny balls would flicker and turn to noise otherwise. */
        const val PIXEL_RATIO = 2f

        private const val MAX_STEP = 0.1f
        private const val SETTLED = 0.02f

        /** The turntable. Positions and sizes are shares of the front portrait's width. */
        private const val TABLE_RADIUS = 0.72f
        private const val BACK_SCALE = 0.36f
        private const val BACK_BRIGHTNESS = 0.5f
        private const val BACK_RISE = 0.1f

        /** Portraits farther back than this are hidden behind the front one. */
        private const val HIDDEN_BEHIND = -0.6f
        private const val TABLE_SPEED = 5f
    }
}
