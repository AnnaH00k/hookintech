package tech.hookin.hookintech.app.scene

import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Choreographer
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.graphics.AndroidGl
import tech.hookin.hookintech.graphics.Gl

/** Draws a scene on a surface before every frame, on a thread of its own. */
internal class GlLoop(private val surface: SurfaceTexture, isGround: Boolean, create: (Gl) -> GlScene) {
    private val thread = HandlerThread("GlLoop").apply { start() }
    private val handler = Handler(thread.looper)

    // Only the thread uses these.
    private var window: GlWindow? = null
    private var scene: GlScene? = null
    private var isDrawing = false
    private var last = 0L
    private val nextFrame = Choreographer.FrameCallback(::draw)

    /** For the main thread. */
    var isRunning = false
        set(value) {
            if (field == value) return
            field = value
            handler.post { setDrawing(value) }
        }

    init {
        handler.post {
            // A device without OpenGL ES 3 goes without the scene, which is only decoration.
            runCatching {
                window = GlWindow(surface, isGround)
                scene = create(if (isGround) AndroidGl(Palette.ground) else AndroidGl())
            }.onFailure { Log.w("GlLoop", "No scene", it) }
        }
    }

    fun resize(width: Float, height: Float, pixelRatio: Float) {
        handler.post { scene?.resize(width, height, pixelRatio) }
    }

    private fun setDrawing(value: Boolean) {
        isDrawing = value && scene != null
        Choreographer.getInstance().removeFrameCallback(nextFrame)
        last = 0
        if (isDrawing) Choreographer.getInstance().postFrameCallback(nextFrame)
    }

    private fun draw(nanos: Long) {
        if (!isDrawing) return
        val seconds = if (last == 0L) 0f else (nanos - last) / 1e9f
        last = nanos
        scene?.frame(seconds)
        window?.show()
        Choreographer.getInstance().postFrameCallback(nextFrame)
    }

    fun stop() {
        handler.post {
            setDrawing(false)
            scene?.dispose()
            window?.close()
            surface.release()
            thread.quitSafely()
        }
    }
}

/** The connection between OpenGL and a surface, for the thread that creates it. */
private class GlWindow(texture: SurfaceTexture, isGround: Boolean) {
    private val display: EGLDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    private val context: EGLContext
    private val surface: EGLSurface

    init {
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1)) { "No display" }
        val config = checkNotNull((if (isGround) findConfig(SAMPLES) else null) ?: findConfig(0)) { "No configuration" }
        val contextAttributes = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE)
        context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, contextAttributes, 0)
        check(context != EGL14.EGL_NO_CONTEXT) { "No context" }
        surface = EGL14.eglCreateWindowSurface(display, config, texture, intArrayOf(EGL14.EGL_NONE), 0)
        check(EGL14.eglMakeCurrent(display, surface, surface, context)) { "No surface" }
    }

    private fun findConfig(samples: Int): EGLConfig? {
        val attributes = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR,
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_DEPTH_SIZE, 16,
            EGL14.EGL_SAMPLE_BUFFERS, if (samples > 0) 1 else 0,
            EGL14.EGL_SAMPLES, samples,
            EGL14.EGL_NONE,
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        EGL14.eglChooseConfig(display, attributes, 0, configs, 0, 1, IntArray(1), 0)
        return configs[0]
    }

    fun show() {
        EGL14.eglSwapBuffers(display, surface)
    }

    /** The display itself stays open, since other surfaces use it too. */
    fun close() {
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(display, surface)
        EGL14.eglDestroyContext(display, context)
        EGL14.eglReleaseThread()
    }

    private companion object {
        const val SAMPLES = 4
    }
}
