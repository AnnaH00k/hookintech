package tech.hookin.hookintech.space

import tech.hookin.hookintech.graphics.Cubes
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.LinearColor
import tech.hookin.hookintech.graphics.Program

/** Draws the tree, the flying cubes and the lines between them. */
internal class SpaceRenderer(private val gl: Gl, private val cubes: FlyingCubes, private val tree: CubeTree?) {
    private val buffers = mutableListOf<Int>()
    private val vertexArrays = mutableListOf<Int>()
    private val box = newBuffer(Cubes.box)

    private val cubeProgram =
        Program(gl, CUBE_SHADER, Cubes.fragmentShader, listOf("corner", "normal", "place", "turn", "size", "color"))
    private val cubeBuffer = newBuffer(cubes.cubeData.size)
    private val cubeArray = newVertexArray {
        useBox()
        val stride = FlyingCubes.CUBE_FLOATS
        gl.attribute(2, cubeBuffer, size = 2, stride, offset = 0, divisor = 1)
        gl.attribute(3, cubeBuffer, size = 3, stride, offset = 2, divisor = 1)
        gl.attribute(4, cubeBuffer, size = 1, stride, offset = 5, divisor = 1)
        gl.attribute(5, cubeBuffer, size = 3, stride, offset = 6, divisor = 1)
    }

    private val lineProgram = Program(gl, LINE_SHADER, LINE_FRAGMENT_SHADER, listOf("place", "opacity"))
    private val lineBuffer = newBuffer(cubes.lineData.size)
    private val lineArray = newVertexArray {
        val stride = FlyingCubes.LINE_FLOATS
        gl.attribute(0, lineBuffer, size = 2, stride, offset = 0)
        gl.attribute(1, lineBuffer, size = 1, stride, offset = 2)
    }

    private val treeParts = tree?.let { TreeParts(it) }

    private inner class TreeParts(val tree: CubeTree) {
        val program =
            Program(gl, TREE_SHADER, Cubes.fragmentShader, listOf("corner", "normal", "home", "delay", "color", "offset"))
        val offsets = newBuffer(tree.offsets)
        private val homes = newBuffer(tree.homes)
        val vertexArray = newVertexArray {
            useBox()
            val stride = CubeTree.HOME_FLOATS
            gl.attribute(2, homes, size = 2, stride, offset = 0, divisor = 1)
            gl.attribute(3, homes, size = 1, stride, offset = 2, divisor = 1)
            gl.attribute(4, homes, size = 3, stride, offset = 3, divisor = 1)
            gl.attribute(5, offsets, size = 3, stride = 3, offset = 0, divisor = 1)
        }
    }

    private fun newBuffer(floats: Int) = gl.createBuffer().also {
        gl.allocate(it, floats)
        buffers += it
    }

    private fun newBuffer(data: FloatArray) = gl.createBuffer().also {
        gl.fill(it, data)
        buffers += it
    }

    private fun newVertexArray(setUp: () -> Unit) = gl.createVertexArray().also {
        gl.bindVertexArray(it)
        setUp()
        vertexArrays += it
    }

    private fun useBox() {
        gl.attribute(0, box, size = 3, Cubes.FLOATS_PER_VERTEX, offset = 0)
        gl.attribute(1, box, size = 3, Cubes.FLOATS_PER_VERTEX, offset = 3)
    }

    fun drawTree(camera: FloatArray, model: FloatArray, haveCubesMoved: Boolean) {
        val parts = treeParts ?: return
        if (haveCubesMoved) gl.update(parts.offsets, parts.tree.offsets, parts.tree.offsets.size)
        parts.program.use()
        parts.program["camera"] = camera
        parts.program["model"] = model
        parts.program["age"] = parts.tree.age
        gl.bindVertexArray(parts.vertexArray)
        gl.drawTriangles(Cubes.VERTICES, parts.tree.count)
    }

    fun drawCubes(camera: FloatArray) {
        gl.update(cubeBuffer, cubes.cubeData, cubes.cubeCount * FlyingCubes.CUBE_FLOATS)
        cubeProgram.use()
        cubeProgram["camera"] = camera
        gl.bindVertexArray(cubeArray)
        gl.drawTriangles(Cubes.VERTICES, cubes.cubeCount)

        if (cubes.linkCount == 0) return
        gl.update(lineBuffer, cubes.lineData, cubes.linkCount * 2 * FlyingCubes.LINE_FLOATS)
        gl.setBlending(true)
        lineProgram.use()
        lineProgram["camera"] = camera
        gl.bindVertexArray(lineArray)
        gl.drawLines(cubes.linkCount * 2)
        gl.setBlending(false)
    }

    fun dispose() {
        listOfNotNull(cubeProgram, lineProgram, treeParts?.program).forEach(Program::dispose)
        vertexArrays.forEach(gl::deleteVertexArray)
        buffers.forEach(gl::deleteBuffer)
    }

    private companion object {
        /** In front of the tree, so that cubes come off its front. */
        const val DEPTH = "26.0"
        val LINK_COLOR = LinearColor.fromSrgb(0x4F7A45)

        const val CUBE_SHADER = """#version 300 es
in vec3 corner;
in vec3 normal;
in vec2 place;
in vec3 turn;
in float size;
in vec3 color;
uniform mat4 camera;
out vec3 vNormal;
out vec3 vColor;
${Cubes.ROTATION}
void main() {
  mat3 turned = rotation(turn);
  vNormal = turned * normal;
  vColor = color;
  gl_Position = camera * vec4(turned * corner * size + vec3(place, $DEPTH), 1.0);
}
"""

        /** Cubes pop up one after the other, a little too large at first. Moved ones are turned. */
        val TREE_SHADER = """#version 300 es
in vec3 corner;
in vec3 normal;
in vec2 home;
in float delay;
in vec3 color;
in vec3 offset;
uniform mat4 camera;
uniform mat4 model;
uniform float age;
out vec3 vNormal;
out vec3 vColor;
${Cubes.ROTATION}
void main() {
  float t = clamp((age - delay) / float(${CubeTree.APPEAR_SECONDS}), 0.0, 1.0) - 1.0;
  float size = t == -1.0 ? 0.0 : 1.0 + 2.7 * t * t * t + 1.7 * t * t;
  mat3 turned = rotation(vec3(offset.y, offset.x, 0.0) * 0.15);
  vNormal = mat3(model) * turned * normal;
  vColor = color;
  vec3 place = turned * corner * size * float(${CubeTree.CUBE_SIZE}) + vec3(home, 0.0) + offset;
  gl_Position = camera * model * vec4(place, 1.0);
}
"""

        const val LINE_SHADER = """#version 300 es
in vec2 place;
in float opacity;
uniform mat4 camera;
out float vOpacity;
void main() {
  vOpacity = opacity;
  gl_Position = camera * vec4(place, $DEPTH, 1.0);
}
"""

        val LINE_FRAGMENT_SHADER = """#version 300 es
precision highp float;
in float vOpacity;
out vec4 result;
${Cubes.TO_SRGB}
void main() {
  result = vec4(toSrgb(vec3(${LINK_COLOR.red}, ${LINK_COLOR.green}, ${LINK_COLOR.blue})), vOpacity);
}
"""
    }
}
