package tech.hookin.hookintech.graphics

import kotlin.math.exp
import kotlin.random.Random

/** The share of the way to its goal that something covers in [seconds], whatever the frame rate. */
internal fun ease(speed: Float, seconds: Float): Float = 1 - exp(-speed * seconds)

internal fun Random.between(low: Float, high: Float): Float = low + nextFloat() * (high - low)

/** Around zero, over a range as wide as [width]. */
internal fun Random.spread(width: Float): Float = (nextFloat() - 0.5f) * width
