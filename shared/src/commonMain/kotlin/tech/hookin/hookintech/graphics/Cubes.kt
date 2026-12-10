package tech.hookin.hookintech.graphics

import kotlin.math.PI
import kotlin.math.sqrt

/** GLSL and geometry that everything made of cubes shares. Each corner is a position and a normal. */
internal object Cubes {
    const val VERTICES = 36
    const val FLOATS_PER_VERTEX = 6

    /** A box with edges of length 1. */
    val box: FloatArray = buildList {
        for (axis in 0..2) for (side in listOf(-0.5f, 0.5f)) {
            val corners = listOf(-0.5f to -0.5f, 0.5f to -0.5f, 0.5f to 0.5f, -0.5f to -0.5f, 0.5f to 0.5f, -0.5f to 0.5f)
            for ((u, v) in corners) {
                val place = FloatArray(3)
                place[axis] = side
                place[(axis + 1) % 3] = u
                place[(axis + 2) % 3] = v
                val normal = FloatArray(3)
                normal[axis] = side * 2
                addAll(place.asList())
                addAll(normal.asList())
            }
        }
    }.toFloatArray()

    /** Turns by x, then y, then z angles, in the order three.js calls XYZ. */
    const val ROTATION = """
mat3 rotation(vec3 turn) {
  vec3 s = sin(turn);
  vec3 c = cos(turn);
  return mat3(1.0, 0.0, 0.0, 0.0, c.x, s.x, 0.0, -s.x, c.x)
    * mat3(c.y, 0.0, -s.y, 0.0, 1.0, 0.0, s.y, 0.0, c.y)
    * mat3(c.z, s.z, 0.0, -s.z, c.z, 0.0, 0.0, 0.0, 1.0);
}
"""

    /** Linear light to sRGB. */
    const val TO_SRGB = """
vec3 toSrgb(vec3 color) {
  return mix(color * 12.92, 1.055 * pow(color, vec3(1.0 / 2.4)) - 0.055, step(0.0031308, color));
}
"""

    private const val AMBIENT = 1.5 / PI
    private const val SUN = 1.9 / PI
    private val sunLength = sqrt(0.4 * 0.4 + 0.6 * 0.6 + 2.0 * 2.0)

    /** Soft light from everywhere, and a sun from the upper left. */
    val fragmentShader = """#version 300 es
precision highp float;
in vec3 vNormal;
in vec3 vColor;
out vec4 result;
$TO_SRGB
void main() {
  vec3 sun = vec3(${-0.4 / sunLength}, ${0.6 / sunLength}, ${2.0 / sunLength});
  float light = $AMBIENT + $SUN * max(dot(normalize(vNormal), sun), 0.0);
  result = vec4(toSrgb(min(vColor * light, 1.0)), 1.0);
}
"""
}
