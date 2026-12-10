package tech.hookin.hookintech.graphics

import org.khronos.webgl.Float32Array
import org.khronos.webgl.WebGLBuffer
import org.khronos.webgl.WebGLProgram
import org.khronos.webgl.WebGLRenderingContext
import org.khronos.webgl.WebGLRenderingContext.Companion as GL
import org.khronos.webgl.WebGLShader
import org.khronos.webgl.WebGLUniformLocation

/** What WebGL2 adds to WebGL, as far as it is needed here. */
abstract external class WebGl2Context : WebGLRenderingContext {
    fun createVertexArray(): dynamic
    fun bindVertexArray(vertexArray: dynamic)
    fun deleteVertexArray(vertexArray: dynamic)
    fun vertexAttribDivisor(index: Int, divisor: Int)
    fun drawArraysInstanced(mode: Int, first: Int, count: Int, instances: Int)
    fun bufferSubData(target: Int, byteOffset: Int, data: Float32Array, offset: Int, length: Int)
}

class WebGl(private val gl: WebGl2Context) : Gl {
    /** Keeps WebGL's objects and gives out their places. */
    private class Pool<T : Any> {
        private val items = mutableListOf<T?>()
        fun add(item: T): Int = items.size.also { items += item }
        operator fun get(id: Int): T = items[id]!!
        fun remove(id: Int): T = this[id].also { items[id] = null }
    }

    private val programs = Pool<WebGLProgram>()
    private val buffers = Pool<WebGLBuffer>()
    private val vertexArrays = Pool<Any>()
    private val uniforms = mutableListOf<WebGLUniformLocation?>()

    private val FloatArray.js get() = unsafeCast<Float32Array>()

    override fun createProgram(vertexShader: String, fragmentShader: String, attributes: List<String>): Int {
        val program = checkNotNull(gl.createProgram()) { "WebGL is gone" }
        val shaders = listOf(compile(GL.VERTEX_SHADER, vertexShader), compile(GL.FRAGMENT_SHADER, fragmentShader))
        shaders.forEach { gl.attachShader(program, it) }
        attributes.forEachIndexed { location, name -> gl.bindAttribLocation(program, location, name) }
        gl.linkProgram(program)
        check(gl.getProgramParameter(program, GL.LINK_STATUS) == true) { "Shader: ${gl.getProgramInfoLog(program)}" }
        shaders.forEach(gl::deleteShader)
        return programs.add(program)
    }

    private fun compile(type: Int, source: String): WebGLShader {
        val shader = checkNotNull(gl.createShader(type)) { "WebGL is gone" }
        gl.shaderSource(shader, source)
        gl.compileShader(shader)
        check(gl.getShaderParameter(shader, GL.COMPILE_STATUS) == true) { "Shader: ${gl.getShaderInfoLog(shader)}" }
        return shader
    }

    override fun deleteProgram(program: Int) = gl.deleteProgram(programs.remove(program))
    override fun useProgram(program: Int) = gl.useProgram(programs[program])

    override fun uniformLocation(program: Int, name: String): Int {
        uniforms += gl.getUniformLocation(programs[program], name)
        return uniforms.lastIndex
    }

    override fun uniform(location: Int, value: Float) = gl.uniform1f(uniforms[location], value)
    override fun uniform(location: Int, matrix: FloatArray) = gl.uniformMatrix4fv(uniforms[location], false, matrix.js)

    override fun createVertexArray() = vertexArrays.add(gl.createVertexArray().unsafeCast<Any>())
    override fun deleteVertexArray(vertexArray: Int) = gl.deleteVertexArray(vertexArrays.remove(vertexArray))
    override fun bindVertexArray(vertexArray: Int) = gl.bindVertexArray(vertexArrays[vertexArray])

    override fun createBuffer() = buffers.add(checkNotNull(gl.createBuffer()) { "WebGL is gone" })
    override fun deleteBuffer(buffer: Int) = gl.deleteBuffer(buffers.remove(buffer))

    override fun allocate(buffer: Int, floats: Int) {
        gl.bindBuffer(GL.ARRAY_BUFFER, buffers[buffer])
        gl.bufferData(GL.ARRAY_BUFFER, floats * Float.SIZE_BYTES, GL.DYNAMIC_DRAW)
    }

    override fun fill(buffer: Int, data: FloatArray) {
        gl.bindBuffer(GL.ARRAY_BUFFER, buffers[buffer])
        gl.bufferData(GL.ARRAY_BUFFER, data.js, GL.STATIC_DRAW)
    }

    override fun update(buffer: Int, data: FloatArray, floats: Int) {
        // A length of 0 would mean everything.
        if (floats == 0) return
        gl.bindBuffer(GL.ARRAY_BUFFER, buffers[buffer])
        gl.bufferSubData(GL.ARRAY_BUFFER, 0, data.js, 0, floats)
    }

    override fun attribute(location: Int, buffer: Int, size: Int, stride: Int, offset: Int, divisor: Int) {
        gl.bindBuffer(GL.ARRAY_BUFFER, buffers[buffer])
        gl.enableVertexAttribArray(location)
        gl.vertexAttribPointer(location, size, GL.FLOAT, false, stride * Float.SIZE_BYTES, offset * Float.SIZE_BYTES)
        gl.vertexAttribDivisor(location, divisor)
    }

    override fun drawTriangles(vertices: Int, instances: Int) =
        gl.drawArraysInstanced(GL.TRIANGLES, 0, vertices, instances)

    override fun drawLines(vertices: Int) = gl.drawArrays(GL.LINES, 0, vertices)
    override fun drawPoints(vertices: Int) = gl.drawArrays(GL.POINTS, 0, vertices)

    override fun beginFrame(width: Int, height: Int) {
        gl.viewport(0, 0, width, height)
        gl.enable(GL.DEPTH_TEST)
        gl.clearColor(0f, 0f, 0f, 0f)
        gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT)
    }

    override fun setBlending(isOn: Boolean) {
        gl.depthMask(!isOn)
        if (!isOn) return gl.disable(GL.BLEND)
        gl.enable(GL.BLEND)
        gl.blendFuncSeparate(GL.SRC_ALPHA, GL.ONE_MINUS_SRC_ALPHA, GL.ONE, GL.ONE_MINUS_SRC_ALPHA)
    }
}
