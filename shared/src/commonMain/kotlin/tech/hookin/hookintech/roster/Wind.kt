package tech.hookin.hookintech.roster

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import tech.hookin.hookintech.graphics.between

/**
 * Air that the pointer stirs. A gust also moves the air around it, travels on and fades, and all
 * points drift in it together. Coordinates are CSS pixels or dp, to the right and down from the middle.
 */
class Wind(private val count: Int, random: Random = Random) {
    /** x and y per point: how far it was blown from home. */
    val offsets = FloatArray(count * 2)

    private var x = FloatArray(CELLS * CELLS)
    private var y = FloatArray(CELLS * CELLS)
    private var nextX = FloatArray(CELLS * CELLS)
    private var nextY = FloatArray(CELLS * CELLS)
    private val velocities = FloatArray(count * 2)
    private val weights = FloatArray(count) { random.between(0.75f, 1.25f) }

    /** Seconds since a point was last pushed. */
    private val rested = FloatArray(count)

    private var hasPointer = false
    private var pointerX = 0f
    private var pointerY = 0f
    private var width = 1f
    private var height = 1f
    private var side = 1f
    private var gustRadius = 1f
    private var leftover = 0f
    private var time = 0f

    /** The air stands still. */
    private var isCalm = true

    /** All points are at home, too. */
    var isAtRest = true
        private set

    /** The size of the room the points can fly in. */
    fun resize(width: Float, height: Float, gustRadius: Float) {
        this.width = width
        this.height = height
        this.gustRadius = gustRadius.coerceAtLeast(1f)
        side = max(1f, max(width, height))
    }

    /** Stops the wind and puts every point back home. */
    fun reset() {
        for (values in listOf(x, y, velocities, offsets)) values.fill(0f)
        isCalm = true
        isAtRest = true
        hasPointer = false
    }

    fun movePointer(toX: Float, toY: Float) {
        val fromX = pointerX
        val fromY = pointerY
        val hadPointer = hasPointer
        pointerX = toX
        pointerY = toY
        hasPointer = true
        if (!hadPointer) return

        val dx = toX - fromX
        val dy = toY - fromY
        val distance = hypot(dx, dy)
        if (distance == 0f) return
        val gusts = ceil(distance / (gustRadius * SWIPE_SPACING)).toInt()
        for (i in 1..gusts) blow(fromX + dx * i / gusts, fromY + dy * i / gusts, dx * GUST, dy * GUST)
    }

    fun losePointer() {
        hasPointer = false
    }

    /** [homeX] and [homeY] say where the points belong. */
    fun advance(seconds: Float, homeX: FloatArray, homeY: FloatArray) {
        leftover = min(leftover + seconds, STEP * MAX_STEPS)
        while (leftover >= STEP) {
            leftover -= STEP
            time += STEP
            if (!isCalm) moveAir()
            movePoints(homeX, homeY)
        }
    }

    private fun toCell(position: Float) = (position / side + 0.5f) * CELLS - 0.5f

    private fun blow(atX: Float, atY: Float, speedX: Float, speedY: Float) {
        val centerX = toCell(atX)
        val centerY = toCell(atY)
        val radius = gustRadius / side * CELLS
        val speed = hypot(speedX, speedY)
        val limit = min(1f, MAX_SPEED / speed)
        val reach = radius * 2.5f

        val rows = max(1, floor(centerY - reach).toInt())..min(CELLS - 2, ceil(centerY + reach).toInt())
        val columns = max(1, floor(centerX - reach).toInt())..min(CELLS - 2, ceil(centerX + reach).toInt())
        for (row in rows) for (column in columns) {
            val acrossX = column - centerX
            val acrossY = row - centerY
            val squared = acrossX * acrossX + acrossY * acrossY
            val strength = exp(-squared / (2 * radius * radius)) * 0.5f
            val outwards = OUTWARDS * speed / (sqrt(squared) + 0.5f)
            val cell = row * CELLS + column
            x[cell] += ((speedX + acrossX * outwards) * limit - x[cell]) * strength
            y[cell] += ((speedY + acrossY * outwards) * limit - y[cell]) * strength
        }
        isCalm = false
        isAtRest = false
    }

    private fun sample(field: FloatArray, column: Float, row: Float): Float {
        val c = column.coerceIn(0f, LAST_CELL)
        val r = row.coerceIn(0f, LAST_CELL)
        val left = c.toInt()
        val top = r.toInt()
        val u = c - left
        val v = r - top
        val i = top * CELLS + left
        return (field[i] * (1 - u) + field[i + 1] * u) * (1 - v) +
            (field[i + CELLS] * (1 - u) + field[i + CELLS + 1] * u) * v
    }

    /** The air carries itself along, drags its neighbours with it and slowly comes to rest. */
    private fun moveAir() {
        val x = x
        val y = y
        val cellsPerPixel = CELLS / side
        var fastest = 0f
        for (row in 1 until CELLS - 1) for (column in 1 until CELLS - 1) {
            val i = row * CELLS + column
            val fromColumn = column - x[i] * cellsPerPixel
            val fromRow = row - y[i] * cellsPerPixel
            val aroundX = (x[i - 1] + x[i + 1] + x[i - CELLS] + x[i + CELLS]) / 4
            val aroundY = (y[i - 1] + y[i + 1] + y[i - CELLS] + y[i + CELLS]) / 4
            val carriedX = sample(x, fromColumn, fromRow)
            val carriedY = sample(y, fromColumn, fromRow)
            val newX = (carriedX + (aroundX - carriedX) * SPREADING) * FADING
            val newY = (carriedY + (aroundY - carriedY) * SPREADING) * FADING
            nextX[i] = newX
            nextY[i] = newY
            fastest = max(fastest, max(abs(newX), abs(newY)))
        }
        this.x = nextX
        this.y = nextY
        nextX = x
        nextY = y
        if (fastest < CALM) {
            this.x.fill(0f)
            this.y.fill(0f)
            isCalm = true
        }
    }

    private fun movePoints(homeX: FloatArray, homeY: FloatArray) {
        var farthest = 0f
        for (index in 0 until count) {
            val i = index * 2
            val j = i + 1
            var airX = 0f
            var airY = 0f
            if (!isCalm) {
                val atX = homeX[index] + offsets[i]
                val atY = homeY[index] + offsets[j]
                val column = toCell(atX)
                val row = toCell(atY)
                val straightX = sample(x, column, row)
                val straightY = sample(y, column, row)
                // Eddies: wavy side winds, the stronger the faster the air.
                val eddy = sin(atX * 0.021f + time * 2.3f) * cos(atY * 0.027f - time * 1.9f) * TURBULENCE
                airX = straightX - straightY * eddy
                airY = straightY + straightX * eddy
            }
            val push = PUSH * weights[index]
            val isPushed = abs(airX) + abs(airY) > STILL_AIR
            rested[index] = if (isPushed) 0f else rested[index] + STEP
            // Points leave at slightly different times, so the portrait gathers softly.
            val homeward =
                ((rested[index] - REST_SECONDS * weights[index]) / EASE_IN_SECONDS).coerceIn(0f, 1f)
            val friction = FRICTION + (HOMEWARD_FRICTION - FRICTION) * homeward
            velocities[i] = (velocities[i] + airX * push) * friction - offsets[i] * HOMEWARD * homeward
            velocities[j] = (velocities[j] + airY * push) * friction - offsets[j] * HOMEWARD * homeward
            val hitSide = moveWithinWall(i, homeX[index], width / 2)
            val hitTopOrBottom = moveWithinWall(j, homeY[index], height / 2)
            if (hitSide || hitTopOrBottom) sendHome(index)
            farthest = max(farthest, max(abs(offsets[i]), abs(offsets[j])))
            farthest = max(farthest, max(abs(velocities[i]), abs(velocities[j])))
        }
        isAtRest = isCalm && farthest < AT_HOME
    }

    /** Moves a point along one axis. Tells whether it ran into the wall. */
    private fun moveWithinWall(i: Int, home: Float, wall: Float): Boolean {
        offsets[i] += velocities[i]
        val position = home + offsets[i]
        val isOutwards = velocities[i] * position > 0
        if (abs(position) <= wall || !isOutwards) return false
        offsets[i] = sign(position) * wall - home
        return true
    }

    /** Skips the rest, so the point heads home right away. */
    private fun sendHome(index: Int) {
        velocities[index * 2] = 0f
        velocities[index * 2 + 1] = 0f
        rested[index] = REST_SECONDS * weights[index] + EASE_IN_SECONDS
    }

    private companion object {
        const val CELLS = 56
        const val LAST_CELL = CELLS - 1.001f
        const val STEP = 1 / 60f
        const val MAX_STEPS = 3

        /** How the air behaves. Speeds are pixels per 1/60 second. */
        const val GUST = 0.85f
        const val MAX_SPEED = 26f
        const val SPREADING = 0.15f
        const val FADING = 0.82f
        const val CALM = 0.02f

        /** Share of a gust that blows outwards from the pointer instead of along its path. */
        const val OUTWARDS = 0.35f

        /** Distance between two injected gusts on a fast swipe, as a share of the gust's radius. */
        const val SWIPE_SPACING = 0.5f

        /** How points move in it: the air pushes, friction slows, walls send them home. */
        const val PUSH = 0.2f
        const val FRICTION = 0.965f
        const val TURBULENCE = 0.2f

        /** Once the air around a point was still for this many seconds, the point floats home. */
        const val REST_SECONDS = 1.2f
        const val EASE_IN_SECONDS = 0.9f
        const val HOMEWARD = 0.007f
        const val HOMEWARD_FRICTION = 0.86f
        const val STILL_AIR = 0.3f

        /** Pixels from home that nobody can see. */
        const val AT_HOME = 0.01f
    }
}
