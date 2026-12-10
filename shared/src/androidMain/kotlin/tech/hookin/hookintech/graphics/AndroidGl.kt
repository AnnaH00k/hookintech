package tech.hookin.hookintech.graphics

import android.opengl.GLES30 as GL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/** Every frame starts with the color [ground]: red, green, blue and opacity. */
class AndroidGl(private val ground: FloatArray = FloatArray(4)) : Gl {
    /** Takes data over to OpenGL. Grows when needed, and is never thrown away. */
    private var transfer = newTransfer(INITIAL_TRANSFER)
    private val id = IntArray(1)
    private val status = IntArray(1)

    override fun createProgram(vertexShader: String, fragmentShader: String, attributes: List<String>): Int {
        val program = GL.glCreateProgram()
        val shaders = listOf(compile(GL.GL_VERTEX_SHADER, vertexShader), compile(GL.GL_FRAGMENT_SHADER, fragmentShader))
        shaders.forEach { GL.glAttachShader(program, it) }
        attributes.forEachIndexed { location, name -> GL.glBindAttribLocation(program, location, name) }
        GL.glLinkProgram(program)
        GL.glGetProgramiv(program, GL.GL_LINK_STATUS, status, 0)
        check(status[0] == GL.GL_TRUE) { "Shader: ${GL.glGetProgramInfoLog(program)}" }
        shaders.forEach(GL::glDeleteShader)
        return program
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GL.glCreateShader(type)
        GL.glShaderSource(shader, source)
        GL.glCompileShader(shader)
        GL.glGetShaderiv(shader, GL.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GL.GL_TRUE) { "Shader: ${GL.glGetShaderInfoLog(shader)}" }
        return shader
    }

    override fun deleteProgram(program: Int) = GL.glDeleteProgram(program)
    override fun useProgram(program: Int) = GL.glUseProgram(program)
    override fun uniformLocation(program: Int, name: String) = GL.glGetUniformLocation(program, name)
    override fun uniform(location: Int, value: Float) = GL.glUniform1f(location, value)
    override fun uniform(location: Int, matrix: FloatArray) = GL.glUniformMatrix4fv(location, 1, false, matrix, 0)

    override fun createVertexArray(): Int {
        GL.glGenVertexArrays(1, id, 0)
        return id[0]
    }

    override fun deleteVertexArray(vertexArray: Int) {
        id[0] = vertexArray
        GL.glDeleteVertexArrays(1, id, 0)
    }

    override fun bindVertexArray(vertexArray: Int) = GL.glBindVertexArray(vertexArray)

    override fun createBuffer(): Int {
        GL.glGenBuffers(1, id, 0)
        return id[0]
    }

    override fun deleteBuffer(buffer: Int) {
        id[0] = buffer
        GL.glDeleteBuffers(1, id, 0)
    }

    override fun allocate(buffer: Int, floats: Int) {
        GL.glBindBuffer(GL.GL_ARRAY_BUFFER, buffer)
        GL.glBufferData(GL.GL_ARRAY_BUFFER, floats * Float.SIZE_BYTES, null, GL.GL_DYNAMIC_DRAW)
    }

    override fun fill(buffer: Int, data: FloatArray) {
        GL.glBindBuffer(GL.GL_ARRAY_BUFFER, buffer)
        GL.glBufferData(GL.GL_ARRAY_BUFFER, data.size * Float.SIZE_BYTES, load(data, data.size), GL.GL_STATIC_DRAW)
    }

    override fun update(buffer: Int, data: FloatArray, floats: Int) {
        GL.glBindBuffer(GL.GL_ARRAY_BUFFER, buffer)
        GL.glBufferSubData(GL.GL_ARRAY_BUFFER, 0, floats * Float.SIZE_BYTES, load(data, floats))
    }

    private fun load(data: FloatArray, floats: Int): FloatBuffer {
        if (transfer.capacity() < floats) transfer = newTransfer(floats)
        transfer.clear()
        transfer.put(data, 0, floats).flip()
        return transfer
    }

    override fun attribute(location: Int, buffer: Int, size: Int, stride: Int, offset: Int, divisor: Int) {
        GL.glBindBuffer(GL.GL_ARRAY_BUFFER, buffer)
        GL.glEnableVertexAttribArray(location)
        GL.glVertexAttribPointer(location, size, GL.GL_FLOAT, false, stride * Float.SIZE_BYTES, offset * Float.SIZE_BYTES)
        GL.glVertexAttribDivisor(location, divisor)
    }

    override fun drawTriangles(vertices: Int, instances: Int) =
        GL.glDrawArraysInstanced(GL.GL_TRIANGLES, 0, vertices, instances)

    override fun drawLines(vertices: Int) = GL.glDrawArrays(GL.GL_LINES, 0, vertices)
    override fun drawPoints(vertices: Int) = GL.glDrawArrays(GL.GL_POINTS, 0, vertices)

    override fun beginFrame(width: Int, height: Int) {
        GL.glViewport(0, 0, width, height)
        GL.glEnable(GL.GL_DEPTH_TEST)
        GL.glClearColor(ground[0], ground[1], ground[2], ground[3])
        GL.glClear(GL.GL_COLOR_BUFFER_BIT or GL.GL_DEPTH_BUFFER_BIT)
    }

    override fun setBlending(isOn: Boolean) {
        GL.glDepthMask(!isOn)
        if (!isOn) return GL.glDisable(GL.GL_BLEND)
        GL.glEnable(GL.GL_BLEND)
        GL.glBlendFuncSeparate(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA, GL.GL_ONE, GL.GL_ONE_MINUS_SRC_ALPHA)
    }

    private companion object {
        const val INITIAL_TRANSFER = 16_384

        fun newTransfer(floats: Int): FloatBuffer =
            ByteBuffer.allocateDirect(floats * Float.SIZE_BYTES).order(ByteOrder.nativeOrder()).asFloatBuffer()
    }
}
