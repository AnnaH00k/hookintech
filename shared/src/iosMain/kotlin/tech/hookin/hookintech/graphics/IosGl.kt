@file:OptIn(ExperimentalForeignApi::class)

package tech.hookin.hookintech.graphics

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.allocArrayOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.cstr
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.gles3.*

/** Every frame starts with the color [ground]: red, green, blue and opacity. */
class IosGl(private val ground: FloatArray = FloatArray(4)) : Gl {
    override fun createProgram(vertexShader: String, fragmentShader: String, attributes: List<String>): Int {
        val program = glCreateProgram()
        val shaders = listOf(compile(GL_VERTEX_SHADER, vertexShader), compile(GL_FRAGMENT_SHADER, fragmentShader))
        shaders.forEach { glAttachShader(program, it) }
        attributes.forEachIndexed { location, name -> glBindAttribLocation(program, location.toUInt(), name) }
        glLinkProgram(program)
        memScoped {
            val status = alloc<IntVar>()
            glGetProgramiv(program, GL_LINK_STATUS.convert(), status.ptr)
            check(status.value == GL_TRUE) {
                val log = allocArray<ByteVar>(LOG_LENGTH)
                glGetProgramInfoLog(program, LOG_LENGTH, null, log)
                "Shader: ${log.toKString()}"
            }
        }
        shaders.forEach { glDeleteShader(it) }
        return program.toInt()
    }

    private fun compile(type: Int, source: String): UInt = memScoped {
        val shader = glCreateShader(type.convert())
        glShaderSource(shader, 1, allocArrayOf(source.cstr.ptr), null)
        glCompileShader(shader)
        val status = alloc<IntVar>()
        glGetShaderiv(shader, GL_COMPILE_STATUS.convert(), status.ptr)
        check(status.value == GL_TRUE) {
            val log = allocArray<ByteVar>(LOG_LENGTH)
            glGetShaderInfoLog(shader, LOG_LENGTH, null, log)
            "Shader: ${log.toKString()}"
        }
        shader
    }

    override fun deleteProgram(program: Int) = glDeleteProgram(program.toUInt())
    override fun useProgram(program: Int) = glUseProgram(program.toUInt())
    override fun uniformLocation(program: Int, name: String) = glGetUniformLocation(program.toUInt(), name)
    override fun uniform(location: Int, value: Float) = glUniform1f(location, value)
    override fun uniform(location: Int, matrix: FloatArray) =
        matrix.usePinned { glUniformMatrix4fv(location, 1, GL_FALSE.convert(), it.addressOf(0)) }

    override fun createVertexArray(): Int = memScoped {
        val id = alloc<UIntVar>()
        glGenVertexArrays(1, id.ptr)
        id.value.toInt()
    }

    override fun deleteVertexArray(vertexArray: Int) = memScoped {
        val id = alloc<UIntVar>()
        id.value = vertexArray.toUInt()
        glDeleteVertexArrays(1, id.ptr)
    }

    override fun bindVertexArray(vertexArray: Int) = glBindVertexArray(vertexArray.toUInt())

    override fun createBuffer(): Int = memScoped {
        val id = alloc<UIntVar>()
        glGenBuffers(1, id.ptr)
        id.value.toInt()
    }

    override fun deleteBuffer(buffer: Int) = memScoped {
        val id = alloc<UIntVar>()
        id.value = buffer.toUInt()
        glDeleteBuffers(1, id.ptr)
    }

    override fun allocate(buffer: Int, floats: Int) {
        bind(buffer)
        glBufferData(GL_ARRAY_BUFFER.convert(), bytes(floats).convert(), null, GL_DYNAMIC_DRAW.convert())
    }

    override fun fill(buffer: Int, data: FloatArray) {
        if (data.isEmpty()) return
        bind(buffer)
        data.usePinned {
            glBufferData(GL_ARRAY_BUFFER.convert(), bytes(data.size).convert(), it.addressOf(0), GL_STATIC_DRAW.convert())
        }
    }

    override fun update(buffer: Int, data: FloatArray, floats: Int) {
        if (floats == 0) return
        bind(buffer)
        data.usePinned {
            glBufferSubData(GL_ARRAY_BUFFER.convert(), 0.convert(), bytes(floats).convert(), it.addressOf(0))
        }
    }

    private fun bind(buffer: Int) = glBindBuffer(GL_ARRAY_BUFFER.convert(), buffer.toUInt())
    private fun bytes(floats: Int) = floats * Float.SIZE_BYTES

    override fun attribute(location: Int, buffer: Int, size: Int, stride: Int, offset: Int, divisor: Int) {
        bind(buffer)
        glEnableVertexAttribArray(location.toUInt())
        glVertexAttribPointer(
            location.toUInt(),
            size,
            GL_FLOAT.convert(),
            GL_FALSE.convert(),
            bytes(stride),
            bytes(offset).toLong().toCPointer<ByteVar>(),
        )
        glVertexAttribDivisor(location.toUInt(), divisor.toUInt())
    }

    override fun drawTriangles(vertices: Int, instances: Int) =
        glDrawArraysInstanced(GL_TRIANGLES.convert(), 0, vertices, instances)

    override fun drawLines(vertices: Int) = glDrawArrays(GL_LINES.convert(), 0, vertices)
    override fun drawPoints(vertices: Int) = glDrawArrays(GL_POINTS.convert(), 0, vertices)

    override fun beginFrame(width: Int, height: Int) {
        glViewport(0, 0, width, height)
        glEnable(GL_DEPTH_TEST.convert())
        glClearColor(ground[0], ground[1], ground[2], ground[3])
        glClear((GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT).convert())
    }

    override fun setBlending(isOn: Boolean) {
        glDepthMask((if (isOn) GL_FALSE else GL_TRUE).convert())
        if (!isOn) return glDisable(GL_BLEND.convert())
        glEnable(GL_BLEND.convert())
        glBlendFuncSeparate(
            GL_SRC_ALPHA.convert(),
            GL_ONE_MINUS_SRC_ALPHA.convert(),
            GL_ONE.convert(),
            GL_ONE_MINUS_SRC_ALPHA.convert(),
        )
    }

    private companion object {
        const val LOG_LENGTH = 1024
    }
}
