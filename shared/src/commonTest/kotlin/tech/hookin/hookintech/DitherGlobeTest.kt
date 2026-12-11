package tech.hookin.hookintech

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.visions.DitherGlobe

class DitherGlobeTest {
    @Test
    fun everyDotLiesOnTheGlobe() {
        val size = 40
        val dots = DitherGlobe.createDots(Pixels(size, size, ByteArray(size * size * 4) { 127 }), Random(1))
        val places = dots.toList().chunked(DitherGlobe.FLOATS)
        // A circle covers a bit more than three quarters of its square.
        assertTrue(places.size in 1200..1280)
        for ((x, y, z) in places) assertEquals(1f, x * x + y * y + z * z, 0.001f)
    }
}
