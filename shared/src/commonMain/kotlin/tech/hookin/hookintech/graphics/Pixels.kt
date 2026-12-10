package tech.hookin.hookintech.graphics

/** A decoded picture: red, green, blue and alpha per pixel, row by row, alpha not multiplied in. */
class Pixels(val width: Int, val height: Int, private val rgba: ByteArray) {
    init {
        require(rgba.size >= width * height * CHANNELS) { "Too little data for $width by $height pixels" }
    }

    fun red(column: Int, row: Int) = channel(column, row, 0)
    fun green(column: Int, row: Int) = channel(column, row, 1)
    fun blue(column: Int, row: Int) = channel(column, row, 2)
    fun alpha(column: Int, row: Int) = channel(column, row, 3)

    /** 0 to 1. */
    private fun channel(column: Int, row: Int, channel: Int): Float =
        (rgba[(row * width + column) * CHANNELS + channel].toInt() and 0xFF) / 255f

    private companion object {
        const val CHANNELS = 4
    }
}
