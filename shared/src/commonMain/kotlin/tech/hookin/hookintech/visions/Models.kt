package tech.hookin.hookintech.visions

import tech.hookin.hookintech.graphics.LinearColor

/** A box in the middle of [place], and where it goes when the model is taken apart. */
internal class Block(val place: Triple3, val size: Triple3, val color: LinearColor, val part: Int, val away: Triple3)

internal class Triple3(val x: Float, val y: Float, val z: Float)

/** Something made of boxes that can be taken apart. Its parts are counted from 0. */
class Model internal constructor(internal val blocks: List<Block>, val parts: Int, internal val whole: View, internal val apart: View) {
    /** How high up its [middle] is, and how much to see above and below it. */
    internal class View(val middle: Float, val reach: Float)
}

/** Adds boxes to a model. [away] and [part] are those of all that follow. */
private class Builder {
    val blocks = mutableListOf<Block>()
    private var part = Models.NO_PART
    private var away = Triple3(0f, 0f, 0f)

    fun part(number: Int, x: Double = 0.0, y: Double = 0.0, z: Double = 0.0) {
        part = number
        away = triple(x, y, z)
    }

    fun box(x: Double, y: Double, z: Double, width: Double, height: Double, depth: Double, color: Int) {
        blocks += Block(triple(x, y, z), triple(width, height, depth), LinearColor.fromSrgb(color), part, away)
    }

    private fun triple(x: Double, y: Double, z: Double) = Triple3(x.toFloat(), y.toFloat(), z.toFloat())
}

object Models {
    /** For boxes that no words are about. */
    internal const val NO_PART = -10

    private const val CREAM = 0xD7E0C5
    private const val MOSS = 0xB5BFA0
    private const val SPRING = 0xA9C25F
    private const val GREENY = 0x7C9838
    private const val LEAF = 0x5F7F2A
    private const val GRASS = 0x46602A
    private const val WOOD = 0x8B7355
    private const val DARK = 0x3B4738
    private const val WATER = 0x7FB4B4
    private const val PANEL = 0x2C4A5E
    private const val LIGHT = 0xFFF0B8
    private const val WHITE = 0xF4F6EF

    /** A home without barriers. Its parts are the features of the page about life. */
    val bungalow by lazy { Model(Builder().apply { buildBungalow() }.blocks, parts = 9, Model.View(0.5f, 2.9f), Model.View(1.1f, 4.6f)) }

    /** A farm in a tower: roof, light, leaves, water, market. */
    val farm by lazy { Model(Builder().apply { buildFarm() }.blocks, parts = 5, Model.View(2.1f, 3.3f), Model.View(3f, 5.4f)) }

    private fun Builder.buildBungalow() {
        // The doorway, in the front wall
        part(0, z = 1.5)
        for (x in listOf(-0.52, 0.52)) box(x, 0.55, 1.5, 0.12, 1.1, 0.2, SPRING)
        box(0.0, 1.15, 1.5, 1.16, 0.1, 0.2, SPRING)
        box(0.86, 0.53, 1.64, 0.86, 1.06, 0.06, GREENY)
        box(0.5, 0.55, 1.7, 0.05, 0.3, 0.06, CREAM)

        // The kitchen
        part(1, x = 0.5, y = 0.35)
        box(1.2, 0.5, -1.15, 1.4, 0.08, 0.5, CREAM)
        for (x in listOf(0.75, 1.65)) {
            box(x, 0.23, -1.15, 0.12, 0.46, 0.12, MOSS)
            box(x, 0.06, -1.15, 0.3, 0.06, 0.4, DARK)
        }
        box(1.45, 0.56, -1.15, 0.34, 0.06, 0.3, WATER)
        box(0.9, 0.56, -1.15, 0.34, 0.04, 0.3, DARK)

        // The bathroom
        part(2, x = -0.5, y = 0.35)
        box(-1.35, 0.22, -1.1, 1.05, 0.44, 0.56, WHITE)
        box(-1.35, 0.44, -1.1, 0.88, 0.03, 0.4, WATER)
        box(-1.35, 0.85, -1.36, 0.8, 0.06, 0.06, SPRING)
        box(-0.75, 0.7, -1.1, 0.06, 0.7, 0.06, SPRING)

        // Lamps
        part(3, y = 1.3)
        for (x in listOf(-1.2, 0.0, 1.2)) for (z in listOf(-0.7, 0.7)) {
            box(x, 1.22, z, 0.03, 0.16, 0.03, MOSS)
            box(x, 1.1, z, 0.34, 0.1, 0.34, LIGHT)
        }

        // The floor
        part(4, y = -0.75)
        box(0.0, -0.06, 0.0, 4.2, 0.12, 3.2, MOSS)
        for (x in -3..3) box(x * 0.58, 0.005, 0.0, 0.5, 0.02, 3.0, CREAM)

        // The garden
        part(5, y = -1.65)
        box(0.0, -0.24, 0.5, 6.4, 0.22, 5.6, GRASS)
        box(0.0, -0.12, 2.45, 1.1, 0.04, 1.7, CREAM)
        box(2.1, 0.12, 2.5, 1.0, 0.07, 0.36, WOOD)
        box(2.1, 0.38, 2.33, 1.0, 0.3, 0.06, WOOD)
        for (x in listOf(1.7, 2.5)) box(x, -0.02, 2.5, 0.08, 0.24, 0.3, DARK)
        for ((x, z) in listOf(-2.6 to 2.5, 2.75 to 0.6, -2.7 to -1.6)) {
            box(x, 0.15, z, 0.16, 0.6, 0.16, WOOD)
            box(x, 0.75, z, 0.7, 0.7, 0.7, LEAF)
            box(x, 1.2, z, 0.44, 0.4, 0.44, SPRING)
        }
        box(-1.2, 0.15, 2.9, 0.06, 0.6, 0.06, DARK)
        box(-1.2, 0.5, 2.9, 0.18, 0.16, 0.18, LIGHT)
        for (x in listOf(-1.9, -1.5, -1.0, 1.0)) box(x, -0.03, 1.95, 0.24, 0.24, 0.24, LEAF)

        // The panel that controls the house
        part(6, z = -0.2, y = 0.75)
        box(0.0, 0.85, -1.38, 0.72, 0.46, 0.06, DARK)
        for (x in listOf(-0.2, 0.0, 0.2)) box(x, 0.93, -1.33, 0.12, 0.12, 0.05, SPRING)
        box(0.0, 0.74, -1.33, 0.52, 0.08, 0.05, LIGHT)

        // The bed, and the screen that watches over it
        part(7, x = -0.4, y = 0.35)
        box(-1.35, 0.14, 0.65, 1.2, 0.2, 0.8, WOOD)
        box(-1.3, 0.3, 0.65, 1.1, 0.14, 0.76, WHITE)
        box(-1.1, 0.39, 0.65, 0.7, 0.06, 0.78, GREENY)
        box(-1.75, 0.42, 0.65, 0.26, 0.1, 0.5, CREAM)
        box(-1.88, 0.95, 0.65, 0.06, 0.4, 0.6, DARK)
        box(-1.84, 0.95, 0.65, 0.04, 0.06, 0.4, SPRING)

        // The armchair, and the voice beside it
        part(8, x = 0.4, y = 0.35)
        box(1.15, 0.2, 0.7, 0.6, 0.2, 0.56, GREENY)
        box(1.15, 0.5, 0.46, 0.6, 0.6, 0.14, GREENY)
        for (x in listOf(0.82, 1.48)) box(x, 0.32, 0.72, 0.12, 0.3, 0.56, LEAF)
        box(1.75, 0.25, 0.7, 0.3, 0.04, 0.3, WOOD)
        box(1.75, 0.12, 0.7, 0.06, 0.24, 0.06, WOOD)
        box(1.75, 0.38, 0.7, 0.18, 0.22, 0.18, SPRING)

        // Walls with windows
        part(NO_PART, z = -1.1)
        box(0.0, 0.65, -1.5, 4.0, 1.3, 0.12, CREAM)
        for (side in listOf(-1.0, 1.0)) {
            part(NO_PART, x = side * 1.2)
            box(side * 2, 0.22, 0.0, 0.12, 0.44, 3.0, CREAM)
            box(side * 2, 1.2, 0.0, 0.12, 0.2, 3.0, CREAM)
            for (z in listOf(-1.4, 0.0, 1.4)) box(side * 2, 0.75, z, 0.12, 0.7, 0.24, CREAM)
            part(NO_PART, x = side * 0.5, z = 1.1)
            box(side * 1.3, 0.22, 1.5, 1.4, 0.44, 0.12, CREAM)
            box(side * 1.3, 1.2, 1.5, 1.4, 0.2, 0.12, CREAM)
            for (x in listOf(0.7, 1.88)) box(side * x, 0.75, 1.5, 0.24, 0.7, 0.12, CREAM)
        }

        // The roof with its solar panels
        part(NO_PART, y = 2.5)
        box(0.0, 1.38, 0.0, 4.6, 0.14, 3.6, GREENY)
        box(0.0, 1.5, 0.0, 4.2, 0.1, 3.2, LEAF)
        for (x in listOf(-1.25, 0.0, 1.25)) for (z in listOf(-0.7, 0.7)) box(x, 1.6, z, 1.05, 0.08, 1.1, PANEL)
    }

    private const val FLOORS = 3

    private fun Builder.buildFarm() {
        part(0, y = 2.6)
        box(0.0, 4.2, 0.0, 2.6, 0.14, 2.6, CREAM)
        for (x in listOf(-0.6, 0.6)) for (z in listOf(-0.6, 0.6)) box(x, 4.34, z, 1.05, 0.08, 1.05, PANEL)

        for (floor in 0 until FLOORS) {
            val base = 1.2 + floor
            val rise = floor * 0.85
            part(NO_PART, y = rise)
            box(0.0, base, 0.0, 2.5, 0.1, 2.5, MOSS)
            for (x in listOf(-1.18, 1.18)) for (z in listOf(-1.18, 1.18)) box(x, base + 0.5, z, 0.1, 0.9, 0.1, CREAM)

            part(1, y = rise + 0.2)
            for (z in listOf(-0.75, 0.0, 0.75)) box(0.0, base + 0.86, z, 2.0, 0.07, 0.14, LIGHT)

            part(2, y = rise)
            for (x in -2..2) for (z in -1..1) {
                val height = 0.24 + (x * 3 + z * 5 + floor + 20) % 3 * 0.07
                box(x * 0.42, base + 0.24 + height / 2, z * 0.75, 0.3, height, 0.34, if ((x + z + floor) % 2 == 0) SPRING else LEAF)
            }

            part(3, y = rise - 0.2, z = 0.0)
            for (z in listOf(-0.75, 0.0, 0.75)) box(0.0, base + 0.15, z, 2.16, 0.14, 0.5, WATER)
            box(1.32, base + 0.3, 0.0, 0.1, 1.0, 0.1, WATER)
        }

        // The market
        part(4, y = -1.0)
        box(0.0, -0.1, 0.3, 4.4, 0.2, 4.0, GRASS)
        box(0.0, 0.02, 0.0, 2.6, 0.06, 2.6, CREAM)
        for (x in listOf(-1.18, 1.18)) for (z in listOf(-1.18, 1.18)) box(x, 0.6, z, 0.12, 1.1, 0.12, CREAM)
        box(0.0, 0.3, 1.0, 1.9, 0.5, 0.4, WOOD)
        for ((index, x) in listOf(-0.7, -0.35, 0.0, 0.35, 0.7).withIndex()) {
            box(x, 0.62, 1.0, 0.26, 0.14, 0.3, if (index % 2 == 0) SPRING else LEAF)
        }
        for ((x, z) in listOf(-0.5 to 1.75, 0.9 to 1.9, -1.6 to 1.5)) {
            box(x, 0.25, z, 0.24, 0.5, 0.2, if (x > 0) GREENY else MOSS)
            box(x, 0.62, z, 0.2, 0.2, 0.2, WOOD)
        }
    }
}
