package tech.hookin.hookintech.roster

import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import tech.hookin.hookintech.graphics.Pixels

/** How a portrait's points are chosen and colored. */
data class PortraitStyle(
    /** Dark fur gets more and brighter points, so its details stay readable. */
    val isDark: Boolean = false,
    /** More points, for pictures with soft contrasts. */
    val isFine: Boolean = false,
) {
    /** Smallest gap between two points, as a share of the picture's width. */
    internal val spacing get() = if (isDark || isFine) 1 / 206f else 1 / 156f

    /** Share of an S-curve, which tells light from dark fur more clearly, and the brightness after it. */
    internal val contrast get() = if (isDark) 0.2f else 0f
    internal val gain get() = if (isDark) 1.35f else 1f
}

/**
 * A picture scattered into points. Its transparency is the chance that a point exists, and the
 * bright parts of [depth] come forward. Takes a while to build, but needs no OpenGL for it.
 */
class Portrait(picture: Pixels, depth: Pixels, val style: PortraitStyle, random: Random = Random) {
    val width = picture.width

    /** Per point: x, y, z, red, green, blue, and four random numbers. */
    val points: FloatArray
    val count: Int

    init {
        require(picture.width == depth.width && picture.height == depth.height) { "The depth has another size" }
        val spots = scatter(picture.width, picture.height, width * style.spacing, random)
        val data = FloatArray(spots.size / 2 * FLOATS)
        var o = 0
        for (i in spots.indices step 2) {
            val column = spots[i].toInt()
            val row = spots[i + 1].toInt()
            if (picture.alpha(column, row) <= random.nextFloat()) continue
            data[o++] = spots[i] - picture.width / 2f
            data[o++] = picture.height / 2f - spots[i + 1]
            data[o++] = (depth.red(column, row) - 0.5f) * RELIEF * width
            data[o++] = picture.red(column, row)
            data[o++] = picture.green(column, row)
            data[o++] = picture.blue(column, row)
            repeat(4) { data[o++] = random.nextFloat() }
        }
        points = data.copyOf(o)
        count = o / FLOATS
    }

    companion object {
        const val FLOATS = 10

        /** Distance from the deepest to the nearest point, as a share of the picture's width. */
        private const val RELIEF = 0.3f

        /** Tries per point. More tries fill the picture more evenly. */
        private const val TRIES = 12

        /** Random spots, x and y in turn, that keep their distance from each other, so every point stays visible. */
        private fun scatter(width: Int, height: Int, gap: Float, random: Random): FloatArray {
            val columns = ceil(width / gap).toInt()
            val rows = ceil(height / gap).toInt()
            val cellX = FloatArray(columns * rows) { EMPTY }
            val cellY = FloatArray(columns * rows)
            val spots = FloatArray(columns * rows * 2)
            var found = 0

            fun isFree(x: Float, y: Float, column: Int, row: Int): Boolean {
                for (r in max(0, row - 1)..min(rows - 1, row + 1)) {
                    for (c in max(0, column - 1)..min(columns - 1, column + 1)) {
                        val cell = r * columns + c
                        if (cellX[cell] != EMPTY && hypot(cellX[cell] - x, cellY[cell] - y) < gap) return false
                    }
                }
                return true
            }

            repeat(columns * rows * TRIES) {
                val x = random.nextFloat() * width
                val y = random.nextFloat() * height
                val column = min((x / gap).toInt(), columns - 1)
                val row = min((y / gap).toInt(), rows - 1)
                val cell = row * columns + column
                if (cellX[cell] != EMPTY || !isFree(x, y, column, row)) return@repeat
                cellX[cell] = x
                cellY[cell] = y
                spots[found++] = x
                spots[found++] = y
            }
            return spots.copyOf(found)
        }

        private const val EMPTY = -1f
    }
}
