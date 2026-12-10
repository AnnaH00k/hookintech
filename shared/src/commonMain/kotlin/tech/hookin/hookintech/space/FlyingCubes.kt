package tech.hookin.hookintech.space

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import tech.hookin.hookintech.graphics.LinearColor
import tech.hookin.hookintech.graphics.between
import tech.hookin.hookintech.graphics.ease
import tech.hookin.hookintech.graphics.spread

/** Where a cube comes from, and the direction in which it leaves. */
class Source(val x: Float, val y: Float, val color: LinearColor, val size: Float, val angle: Float)

/** An ellipse that cubes bounce off. Its middle is straight above or below the window's middle. */
class Zone {
    var centerY = 0f
    var radiusX = 1f
    var radiusY = 1f
}

/**
 * Cubes that float around the window. Those that meet get connected, and float on as a cluster.
 * Lengths are pixels from the window's middle, speeds pixels per second.
 */
class FlyingCubes(private val capacity: Int, private val random: Random = Random) {
    private class Cube(source: Source, val fullSize: Float, val ownSpeed: Float, life: Float, random: Random) {
        var x = source.x
        var y = source.y
        var speedX = 0f
        var speedY = 0f
        val size = source.size
        val color = source.color * SHADE

        /** How many cubes it is connected to. */
        var neighbors = 0
        var age = 0f

        /** The age at which it vanishes. */
        var end = life
        val spinX = random.spread(1f)
        val spinY = random.spread(1f)
        val spinZ = random.spread(0.6f)
        var turn = 0f

        val isAlive get() = age < end

        /** 0 to 1: falls at the end of its life. */
        val presence get() = ((end - age) / FADE_SECONDS).coerceIn(0f, 1f)
    }

    /** Two cubes that have met, and the distance they want to have. */
    private class Link(val a: Cube, val b: Cube, val rest: Float)

    private val cubes = ArrayList<Cube>(capacity)
    private val links = ArrayList<Link>(MAX_LINKS)
    private var untilNext = 0f

    /** Cubes of a burst that still have to come. */
    private var pending = 0
    private var burstSource: () -> Source? = { null }
    private var halfWidth = 1f
    private var halfHeight = 1f

    /** Cubes stay out of here. */
    var zone: Zone? = null

    /** Per cube: x, y, three angles, size, red, green, blue. */
    val cubeData = FloatArray(capacity * CUBE_FLOATS)

    /** Two ends per line, each x, y and opacity. */
    val lineData = FloatArray(MAX_LINKS * 2 * LINE_FLOATS)

    val cubeCount get() = cubes.size
    val linkCount get() = links.size

    /** Lets a lot of cubes out at once. The oldest make room for them. */
    fun burst(amount: Int, source: () -> Source?) {
        pending = amount
        burstSource = source
        val excess = (cubes.size + amount - capacity).coerceIn(0, cubes.size)
        for (i in 0 until excess) with(cubes[i]) { end = min(end, age + random.between(0f, 0.3f)) }
    }

    fun resize(width: Float, height: Float) {
        halfWidth = width / 2
        halfHeight = height / 2
    }

    /**
     * New cubes keep coming at random intervals while old ones vanish, so that there are about
     * [count] of them. [next] says where a new one comes from.
     */
    fun advance(
        delta: Float,
        count: Int,
        next: () -> Source?,
        hasMouse: Boolean = false,
        mouseX: Float = 0f,
        mouseY: Float = 0f,
    ) {
        untilNext -= delta
        if (untilNext <= 0 && cubes.size < capacity) {
            untilNext = -ln(1 - random.nextFloat()) * (LIFE / count)
            next()?.let { launch(it) }
        }
        repeat(min(BURST_PER_FRAME, pending)) {
            pending--
            if (cubes.size < capacity) burstSource()?.let { launch(it, isBurst = true) }
        }
        for (link in links) pull(link, delta)
        for (cube in cubes) move(cube, delta, hasMouse, mouseX, mouseY)
        cubes.removeAll { !it.isAlive }
        dropLinks()
        meet()
        writeCubes()
        writeLines()
    }

    private fun launch(source: Source, isBurst: Boolean = false) {
        val cube = Cube(
            source,
            fullSize = random.between(MIN_SIZE, MAX_SIZE),
            ownSpeed = random.between(MIN_SPEED, MAX_OWN_SPEED),
            life = (if (isBurst) BURST_LIFE else LIFE) * random.between(0.7f, 1.3f),
            random = random,
        )
        val speed = LAUNCH * random.between(0.5f, 1.2f) * (if (isBurst) BURST_LAUNCH else 1f)
        cube.speedX = cos(source.angle) * speed
        cube.speedY = sin(source.angle) * speed
        cubes += cube
    }

    private fun move(cube: Cube, delta: Float, hasMouse: Boolean, mouseX: Float, mouseY: Float) = with(cube) {
        age += delta
        wander(delta)
        if (hasMouse) flee(mouseX, mouseY, delta)
        zone?.let { leave(it) }

        val speed = max(hypot(speedX, speedY), 0.01f)
        val calmed = speed + (ownSpeed - speed) * ease(CALM, delta)
        val change = min(calmed, MAX_SPEED) / speed
        speedX *= change
        speedY *= change
        x += speedX * delta
        y += speedY * delta
        turn += delta * (0.4f + calmed / 90)
        stayInWindow()
    }

    private fun Cube.wander(delta: Float) {
        val angle = random.spread(2f) * WANDER * sqrt(delta)
        val sin = sin(angle)
        val cos = cos(angle)
        val straightX = speedX
        speedX = straightX * cos - speedY * sin
        speedY = straightX * sin + speedY * cos
    }

    private fun Cube.flee(mouseX: Float, mouseY: Float, delta: Float) {
        val gapX = x - mouseX
        val gapY = y - mouseY
        val distance = max(hypot(gapX, gapY), 0.01f)
        val push = max(0f, 1 - distance / MOUSE_REACH) * MOUSE_PUSH * delta / distance
        speedX += gapX * push
        speedY += gapY * push
    }

    private fun Cube.leave(zone: Zone) {
        val gapX = x / zone.radiusX
        val gapY = (y - zone.centerY) / zone.radiusY
        if (gapX * gapX + gapY * gapY > 1) return
        val length = hypot(gapX / zone.radiusX, gapY / zone.radiusY)
        if (length == 0f) return
        val outX = gapX / zone.radiusX / length
        val outY = gapY / zone.radiusY / length
        val speed = speedX * outX + speedY * outY
        if (speed >= LEAVE) return
        val change = max(LEAVE, -speed) - speed
        speedX += outX * change
        speedY += outY * change
    }

    private fun Cube.stayInWindow() {
        // The window's edges send it back.
        val edgeX = halfWidth - fullSize
        val edgeY = halfHeight - fullSize
        if (abs(x) > edgeX) speedX = -sign(x) * abs(speedX)
        if (abs(y) > edgeY) speedY = -sign(y) * abs(speedY)
        // Cubes may fly in from outside, but none gets lost there when the window becomes smaller.
        val farX = max(0f, edgeX + OUTSIDE)
        val farY = max(0f, edgeY + OUTSIDE)
        x = x.coerceIn(-farX, farX)
        y = y.coerceIn(-farY, farY)
    }

    private fun meet() {
        for (i in cubes.indices) {
            val a = cubes[i]
            if (a.age < GROW_SECONDS) continue
            for (j in 0 until i) {
                val b = cubes[j]
                if (b.age < GROW_SECONDS) continue
                val gapX = a.x - b.x
                val gapY = a.y - b.y
                val near = (a.fullSize + b.fullSize) / 2 * MEETING
                if (gapX * gapX + gapY * gapY > near * near) continue
                val approach = (a.speedX - b.speedX) * gapX + (a.speedY - b.speedY) * gapY
                if (approach >= 0) continue
                val away = atan2(gapY, gapX)
                send(a, away)
                send(b, away + PI.toFloat())
                connect(a, b)
            }
        }
    }

    private fun send(cube: Cube, towards: Float) {
        val angle = towards + random.spread(1.6f)
        cube.speedX = cos(angle) * cube.ownSpeed * BOUNCE
        cube.speedY = sin(angle) * cube.ownSpeed * BOUNCE
    }

    private fun connect(a: Cube, b: Cube) {
        if (a.neighbors >= MAX_NEIGHBORS || b.neighbors >= MAX_NEIGHBORS || links.size >= MAX_LINKS) return
        if (links.any { (it.a === a && it.b === b) || (it.a === b && it.b === a) }) return
        links += Link(a, b, random.between(MIN_REST, MAX_REST))
        a.neighbors++
        b.neighbors++
    }

    private fun dropLinks() {
        links.removeAll { (a, b) ->
            val isOver = !a.isAlive || !b.isAlive
            if (isOver) {
                a.neighbors--
                b.neighbors--
            }
            isOver
        }
    }

    private operator fun Link.component1() = a
    private operator fun Link.component2() = b

    /** Brings two connected cubes to their distance, and lets them fly the same way. */
    private fun pull(link: Link, delta: Float) {
        val (a, b) = link
        val gapX = b.x - a.x
        val gapY = b.y - a.y
        val distance = max(hypot(gapX, gapY), 0.01f)
        val force = ((distance - link.rest) * PULL).coerceIn(-MAX_PULL, MAX_PULL) * delta / distance
        a.speedX += gapX * force
        a.speedY += gapY * force
        b.speedX -= gapX * force
        b.speedY -= gapY * force
        val share = min(0.5f, ALIGN * delta / 2)
        val turnX = (b.speedX - a.speedX) * share
        val turnY = (b.speedY - a.speedY) * share
        a.speedX += turnX
        a.speedY += turnY
        b.speedX -= turnX
        b.speedY -= turnY
    }

    private fun writeCubes() {
        var o = 0
        for (cube in cubes) {
            val t = (cube.age / GROW_SECONDS).coerceAtMost(1f)
            val grown = t * t * (3 - 2 * t)
            cubeData[o++] = cube.x
            cubeData[o++] = cube.y
            cubeData[o++] = cube.spinX * cube.turn
            cubeData[o++] = cube.spinY * cube.turn
            cubeData[o++] = cube.spinZ * cube.turn
            cubeData[o++] = (cube.size + (cube.fullSize - cube.size) * grown) * cube.presence
            cubeData[o++] = cube.color.red
            cubeData[o++] = cube.color.green
            cubeData[o++] = cube.color.blue
        }
    }

    private fun writeLines() {
        var o = 0
        for ((a, b) in links) {
            val opacity = LINK_STRENGTH * a.presence * b.presence
            lineData[o++] = a.x
            lineData[o++] = a.y
            lineData[o++] = opacity
            lineData[o++] = b.x
            lineData[o++] = b.y
            lineData[o++] = opacity
        }
    }

    companion object {
        const val CUBE_FLOATS = 9
        const val LINE_FLOATS = 3

        /** Cubes do not connect to more than this, so that clusters stay airy. */
        const val MAX_NEIGHBORS = 3
        const val MAX_LINKS = 400

        private const val MIN_SIZE = 4f
        private const val MAX_SIZE = 9f
        private const val MIN_SPEED = 14f
        private const val MAX_OWN_SPEED = 34f

        /** How fast cubes leave the tree, and leave each other after they met. */
        private const val LAUNCH = 170f
        private const val BOUNCE = 2.2f

        /** Cubes meet a little before they touch. */
        private const val MEETING = 2.6f

        /** Connected cubes gather at about this distance from each other. */
        private const val MIN_REST = 36f
        private const val MAX_REST = 78f

        /** How strongly a connection pulls, and at most, and how quickly its cubes take on one direction. */
        private const val PULL = 1.6f
        private const val MAX_PULL = 260f
        private const val ALIGN = 1.4f

        /** The mouse's reach and push. */
        private const val MOUSE_REACH = 110f
        private const val MOUSE_PUSH = 1500f
        private const val MAX_SPEED = 1100f

        /** How quickly a cube gets back to its own speed, and how much it wanders. */
        private const val CALM = 0.9f
        private const val WANDER = 0.5f

        /** How fast cubes at least leave the protected zone. */
        private const val LEAVE = 70f
        private const val OUTSIDE = 60f
        private const val GROW_SECONDS = 1.6f

        /** How long a cube lives on average, and how long it takes to vanish. */
        private const val LIFE = 75f
        private const val FADE_SECONDS = 2.5f

        /** Cubes of a burst are faster, and vanish sooner. */
        private const val BURST_LIFE = 14f
        private const val BURST_LAUNCH = 4.5f
        private const val BURST_PER_FRAME = 4
        private const val LINK_STRENGTH = 0.32f

        /** Flying cubes are darker than where they come from. */
        private const val SHADE = 0.4f
    }
}
