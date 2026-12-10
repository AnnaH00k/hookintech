package tech.hookin.hookintech.graphics

import kotlin.math.cos
import kotlin.math.sin

/** 4 by 4 matrices, column by column, as OpenGL wants them. */
object Matrix {
    fun create() = FloatArray(16)

    /** Looks along -z from [distance] in front of the origin. [scale] is 1 / tan(half the angle of view). */
    fun perspective(out: FloatArray, scale: Float, aspect: Float, near: Float, far: Float, distance: Float) {
        val depth = (far + near) / (near - far)
        out.fill(0f)
        out[0] = scale / aspect
        out[5] = scale
        out[10] = depth
        out[11] = -1f
        out[14] = -distance * depth + 2 * far * near / (near - far)
        out[15] = distance
    }

    /** One unit is one unit of a window of this size, whose middle is the origin. */
    fun orthographic(out: FloatArray, width: Float, height: Float, depth: Float) {
        out.fill(0f)
        out[0] = 2 / width
        out[5] = 2 / height
        out[10] = -1 / depth
        out[15] = 1f
    }

    /** Scales, turns around y, then x, and moves. */
    fun model(out: FloatArray, x: Float, y: Float, z: Float, scale: Float, turnX: Float = 0f, turnY: Float = 0f) {
        val sinX = sin(turnX)
        val cosX = cos(turnX)
        val sinY = sin(turnY)
        val cosY = cos(turnY)
        out.fill(0f)
        out[0] = cosY * scale
        out[1] = sinX * sinY * scale
        out[2] = -cosX * sinY * scale
        out[5] = cosX * scale
        out[6] = sinX * scale
        out[8] = sinY * scale
        out[9] = -sinX * cosY * scale
        out[10] = cosX * cosY * scale
        out[12] = x
        out[13] = y
        out[14] = z
        out[15] = 1f
    }
}
