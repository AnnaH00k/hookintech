package tech.hookin.hookintech

import kotlin.math.PI
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tech.hookin.hookintech.graphics.LinearColor
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.roster.Portrait
import tech.hookin.hookintech.roster.PortraitStyle
import tech.hookin.hookintech.roster.Wind
import tech.hookin.hookintech.space.FlyingCubes
import tech.hookin.hookintech.space.Source

/** The simulations, with the same random numbers every time. */
class SimulationTest {
    private val random = Random(7)

    private fun fly(seconds: Int): FlyingCubes {
        val random = Random(7)
        val cubes = FlyingCubes(capacity = 50, random).apply { resize(800f, 600f) }
        val color = LinearColor.fromSrgb(0x8F9678)
        repeat(seconds * FRAMES) {
            cubes.advance(FRAME, 30, { Source(-400f, 0f, color, 6f, random.nextFloat() * PI.toFloat() / 2) }, false, 0f, 0f)
        }
        return cubes
    }

    @Test
    fun cubesFillTheWindowAndStayFinite() {
        val cubes = fly(seconds = 40)
        assertTrue(cubes.cubeCount in 10..50, "${cubes.cubeCount} cubes")
        assertTrue(cubes.cubeData.all { it.isFinite() })
        assertTrue(cubes.lineData.all { it.isFinite() })
    }

    @Test
    fun theSameChancesGiveTheSameFlight() = assertContentEquals(fly(5).cubeData, fly(5).cubeData)

    @Test
    fun theWindBlowsPointsAwayAndLetsThemComeHome() {
        val wind = Wind(1, random).apply { resize(400f, 400f, 20f) }
        val home = floatArrayOf(0f)
        assertTrue(wind.isAtRest)
        wind.movePointer(-30f, 0f)
        wind.movePointer(30f, 0f)
        repeat(FRAMES / 2) { wind.advance(FRAME, home, home) }
        assertTrue(wind.offsets[0] > 1f, "It was blown ${wind.offsets[0]} to the right")
        repeat(FRAMES * 20) { wind.advance(FRAME, home, home) }
        assertTrue(abs(wind.offsets[0]) < 0.1f, "It is ${wind.offsets[0]} from home")
        assertTrue(wind.isAtRest)
    }

    @Test
    fun portraitsKeepTheirPointsApartAndLeaveClearPartsEmpty() {
        // The left half is opaque, the right one clear.
        val size = 100
        val bytes = ByteArray(size * size * 4) { i ->
            if (i % 4 == 3 && i / 4 % size >= size / 2) 0 else 0xFF.toByte()
        }
        val picture = Pixels(size, size, bytes)
        val portrait = Portrait(picture, picture, PortraitStyle(), random)
        assertTrue(portrait.count > 500, "${portrait.count} points")
        assertEquals(portrait.count * Portrait.FLOATS, portrait.points.size)
        for (point in 0 until portrait.count) assertTrue(portrait.points[point * Portrait.FLOATS] <= 0f)
    }

    private companion object {
        const val FRAMES = 60
        const val FRAME = 1f / FRAMES
    }
}
