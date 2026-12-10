package tech.hookin.hookintech.graphics

/**
 * The small part of OpenGL ES 3 that the scenes need. WebGL2, Android and iOS each have one.
 * Programs, buffers and vertex arrays are known by a number.
 */
interface Gl {
    /** Compiles both shaders. An attribute's place in [attributes] is its location. */
    fun createProgram(vertexShader: String, fragmentShader: String, attributes: List<String>): Int
    fun deleteProgram(program: Int)
    fun useProgram(program: Int)

    fun uniformLocation(program: Int, name: String): Int
    fun uniform(location: Int, value: Float)
    fun uniform(location: Int, matrix: FloatArray)

    fun createVertexArray(): Int
    fun deleteVertexArray(vertexArray: Int)
    fun bindVertexArray(vertexArray: Int)

    fun createBuffer(): Int
    fun deleteBuffer(buffer: Int)

    /** Reserves space for [floats] numbers that change often. */
    fun allocate(buffer: Int, floats: Int)

    /** Fills a buffer once and for all. */
    fun fill(buffer: Int, data: FloatArray)

    /** Replaces the first [floats] numbers of a buffer. */
    fun update(buffer: Int, data: FloatArray, floats: Int)

    /** Feeds an attribute of the bound vertex array. Strides and offsets count floats; a [divisor] of 1 means per instance. */
    fun attribute(location: Int, buffer: Int, size: Int, stride: Int, offset: Int, divisor: Int = 0)

    fun drawTriangles(vertices: Int, instances: Int)
    fun drawLines(vertices: Int)
    fun drawPoints(vertices: Int)

    /** Starts a frame on a clear, see-through surface. */
    fun beginFrame(width: Int, height: Int)

    /** Blends what is drawn next over the rest, without hiding what comes after it. */
    fun setBlending(isOn: Boolean)
}

/** A program with its uniforms looked up once. */
class Program(private val gl: Gl, vertexShader: String, fragmentShader: String, attributes: List<String>) {
    private val id = gl.createProgram(vertexShader, fragmentShader, attributes)
    private val locations = HashMap<String, Int>()

    fun use() = gl.useProgram(id)

    operator fun set(name: String, value: Float) = gl.uniform(locate(name), value)
    operator fun set(name: String, matrix: FloatArray) = gl.uniform(locate(name), matrix)

    fun dispose() = gl.deleteProgram(id)

    private fun locate(name: String) = locations.getOrPut(name) { gl.uniformLocation(id, name) }
}
