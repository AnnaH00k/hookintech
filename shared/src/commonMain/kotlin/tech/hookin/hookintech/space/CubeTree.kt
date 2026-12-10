package tech.hookin.hookintech.space

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import tech.hookin.hookintech.graphics.LinearColor
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.graphics.ease
import tech.hookin.hookintech.graphics.spread

/**
 * The logo tree, built from one small cube per pixel of its picture. The cubes part around the
 * pointer. Lengths are pixels of the picture; the tree stands on the origin.
 */
class CubeTree(picture: Pixels, private val random: Random = Random) {
    /** The end of a branch, and the direction it points in. */
    class Tip(val x: Float, val y: Float, val color: LinearColor, val angle: Float)

    val count: Int
    private val x: FloatArray
    private val y: FloatArray

    /** Per cube: x, y, seconds before it appears, red, green, blue. */
    val homes: FloatArray

    /** Per cube: how far it is from home, to the right, up and out. */
    val offsets: FloatArray
    private val pushed: FloatArray

    /** How far an impact has thrown each cube, and how fast it moves. */
    private val thrown: FloatArray
    private val speeds: FloatArray

    private val tips: List<Tip>
    val halfWidth: Float
    val height: Float
    private val reach = picture.width * REACH
    private val push = picture.width * PUSH

    var age = 0f
        private set
    private var isResting = true
    private var isThrown = false

    init {
        val width = picture.width
        val middle = (width - 1) / 2f
        val lowestRow = (picture.height - 1 downTo 0).firstOrNull { row ->
            (0 until width).any { picture.alpha(it, row) >= OPAQUE }
        } ?: 0
        fun heightOf(row: Int) = lowestRow - row + 0.5f

        // The picture grows from the middle of its bottom edge, like a tree from its trunk.
        val farthest = hypot(width / 2f, picture.height.toFloat())
        val cubes = ArrayList<Float>()
        for (row in 0 until picture.height) for (column in 0 until width) {
            if (picture.alpha(column, row) < OPAQUE) continue
            val fromMiddle = column - middle
            val fromTrunk = hypot(fromMiddle, (picture.height - row).toFloat()) / farthest
            val color = picture.colorAt(column, row)
            cubes += fromMiddle
            cubes += heightOf(row)
            cubes += fromTrunk * GROW_SECONDS + random.nextFloat() * 0.15f
            cubes += color.red
            cubes += color.green
            cubes += color.blue
        }
        homes = cubes.toFloatArray()
        count = homes.size / HOME_FLOATS
        x = FloatArray(count) { homes[it * HOME_FLOATS] }
        y = FloatArray(count) { homes[it * HOME_FLOATS + 1] }
        offsets = FloatArray(count * 3)
        pushed = FloatArray(count * 3)
        thrown = FloatArray(count * 3)
        speeds = FloatArray(count * 3)
        halfWidth = (x.maxOrNull() ?: 0f) + 0.5f
        height = (y.maxOrNull() ?: 0f) + 0.5f
        tips = TIPS.map { (column, row, angle) ->
            val isCube = column < width && row < picture.height && picture.alpha(column, row) >= OPAQUE
            Tip(column - middle, heightOf(row), if (isCube) picture.colorAt(column, row) else TIP_COLOR, angle)
        }
    }

    private fun Pixels.colorAt(column: Int, row: Int) =
        LinearColor.fromSrgb(red(column, row), green(column, row), blue(column, row))

    fun randomTip(): Tip = tips[random.nextInt(tips.size)]

    /** Something hits the tree: cubes there are thrown away, and come back. */
    fun impact(hitX: Float, hitY: Float) {
        val impactReach = reach * (IMPACT_REACH / REACH)
        for (index in 0 until count) {
            val dx = x[index] - hitX
            val dy = y[index] - hitY
            val distance = max(hypot(dx, dy), 0.5f)
            val near = max(0f, 1 - distance / impactReach).pow(1.4f)
            val speed = near * THROW * (0.35f + random.nextFloat() * 0.95f) + SHOCK * random.nextFloat()
            val angle = atan2(dy, dx) + random.spread(0.9f)
            speeds[index * 3] += cos(angle) * speed
            speeds[index * 3 + 1] += sin(angle) * speed
            speeds[index * 3 + 2] += near * THROW * random.nextFloat() * 0.8f
        }
        isThrown = true
    }

    /** The pointer counts only if [hasPointer]. Returns whether any cube moved. */
    fun advance(delta: Float, hasPointer: Boolean = false, pointerX: Float = 0f, pointerY: Float = 0f): Boolean {
        age += delta
        val isPushed = hasPointer && isNear(pointerX, pointerY)
        if (isResting && !isPushed && !isThrown) return false
        if (isThrown) flyBack(min(delta, MAX_FLIGHT_STEP))

        val share = ease(RETURN_SPEED, delta)
        var farthest = 0f
        for (index in 0 until count) {
            var goalX = 0f
            var goalY = 0f
            var goalZ = 0f
            if (isPushed) {
                val dx = x[index] - pointerX
                val dy = y[index] - pointerY
                val distance = hypot(dx, dy)
                if (distance < reach) {
                    val nearness = 1 - distance / reach
                    val force = nearness * nearness * push
                    val away = force / max(distance, 0.001f)
                    goalX = dx * away
                    goalY = dy * away
                    goalZ = force * 2
                }
            }
            val o = index * 3
            farthest = max(farthest, move(o, goalX, share))
            farthest = max(farthest, move(o + 1, goalY, share))
            farthest = max(farthest, move(o + 2, goalZ, share))
        }
        isResting = farthest < AT_HOME && !isThrown
        if (isResting) for (values in listOf(pushed, thrown, speeds, offsets)) values.fill(0f)
        return true
    }

    private fun isNear(pointerX: Float, pointerY: Float) =
        abs(pointerX) < halfWidth + reach && pointerY > -reach && pointerY < height + reach

    /** Returns how far the pointer has pushed it. */
    private fun move(i: Int, goal: Float, share: Float): Float {
        pushed[i] += (goal - pushed[i]) * share
        offsets[i] = pushed[i] + thrown[i]
        return abs(pushed[i])
    }

    private fun flyBack(delta: Float) {
        var away = 0f
        for (i in thrown.indices) {
            speeds[i] -= (SPRING * thrown[i] + DRAG * speeds[i]) * delta
            thrown[i] += speeds[i] * delta
            away = max(away, abs(thrown[i]) + abs(speeds[i]))
        }
        isThrown = away > AT_HOME
    }

    companion object {
        const val HOME_FLOATS = 6
        const val CUBE_SIZE = 0.9f
        const val GROW_SECONDS = 2f
        const val APPEAR_SECONDS = 0.5f
        private const val RETURN_SPEED = 7f

        /** Pointer reach and push, as a share of the picture's width. */
        private const val REACH = 0.11f
        private const val PUSH = 0.05f
        private const val OPAQUE = 128 / 255f

        /** Offsets below this count as back home. */
        private const val AT_HOME = 0.005f

        /** An impact: its reach as a share of the picture's width, how fast it throws cubes and shakes the rest, per second. */
        private const val IMPACT_REACH = 0.24f
        private const val THROW = 430f
        private const val SHOCK = 9f

        /** How thrown cubes come back: a soft spring, and what slows them down. */
        private const val SPRING = 15f
        private const val DRAG = 4.2f
        private const val MAX_FLIGHT_STEP = 0.04f

        private val TIP_COLOR = LinearColor.fromSrgb(0xD7E0C5)
        private const val UP = (PI / 2).toFloat()
        private const val LEFT = PI.toFloat()

        /** The ends of the branches in the picture: column, row, and the direction they point in. */
        private val TIPS = listOf(
            Triple(32, 0, UP),
            Triple(54, 1, UP),
            Triple(76, 2, UP),
            Triple(90, 16, UP),
            Triple(70, 16, UP),
            Triple(2, 30, LEFT),
            Triple(0, 54, LEFT),
            Triple(17, 71, -UP),
            Triple(108, 34, 0f),
            Triple(110, 54, 0f),
            Triple(94, 69, -UP),
        )
    }
}
