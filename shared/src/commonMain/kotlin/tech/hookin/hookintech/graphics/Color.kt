package tech.hookin.hookintech.graphics

import kotlin.math.pow

/** A color in linear light, so that lighting it looks right. Shaders turn it back into sRGB. */
data class LinearColor(val red: Float, val green: Float, val blue: Float) {
    operator fun times(factor: Float) = LinearColor(red * factor, green * factor, blue * factor)

    companion object {
        /** From sRGB channels between 0 and 1. */
        fun fromSrgb(red: Float, green: Float, blue: Float) =
            LinearColor(toLinear(red), toLinear(green), toLinear(blue))

        fun fromSrgb(hex: Int) = fromSrgb(
            (hex shr 16 and 0xFF) / 255f,
            (hex shr 8 and 0xFF) / 255f,
            (hex and 0xFF) / 255f,
        )

        private fun toLinear(channel: Float): Float =
            if (channel < 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)
    }
}
