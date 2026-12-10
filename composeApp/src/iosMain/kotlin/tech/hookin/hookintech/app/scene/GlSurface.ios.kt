@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package tech.hookin.hookintech.app.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRect
import platform.CoreGraphics.CGRectMake
import platform.EAGL.EAGLContext
import platform.EAGL.kEAGLRenderingAPIOpenGLES3
import platform.Foundation.NSRunLoop
import platform.Foundation.NSRunLoopCommonModes
import platform.Foundation.NSSelectorFromString
import platform.GLKit.GLKView
import platform.GLKit.GLKViewDelegateProtocol
import platform.GLKit.GLKViewDrawableDepthFormat16
import platform.GLKit.GLKViewDrawableMultisample4X
import platform.QuartzCore.CADisplayLink
import platform.UIKit.UIColor
import platform.UIKit.UIScreen
import platform.darwin.NSObject
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.IosGl

@Composable
actual fun GlSurface(
    modifier: Modifier,
    pixelRatio: Float,
    isGround: Boolean,
    isRunning: Boolean,
    create: (Gl) -> GlScene,
) {
    val loop = remember { GlLoop(pixelRatio, isGround, create) }
    SideEffect { loop.isRunning = isRunning }
    UIKitView(
        factory = { loop.view },
        modifier = modifier,
        onRelease = { loop.stop() },
        properties = UIKitInteropProperties(interactionMode = null, isNativeAccessibilityEnabled = false),
    )
}

/** Draws a scene before every frame, on the main thread. iOS pauses it in the background. */
private class GlLoop(pixelRatio: Float, isGround: Boolean, create: (Gl) -> GlScene) : NSObject(), GLKViewDelegateProtocol {
    private val scale = pixelRatio.coerceAtMost(UIScreen.mainScreen.scale.toFloat())
    private val context: EAGLContext? = EAGLContext(kEAGLRenderingAPIOpenGLES3)
    private val link = CADisplayLink.displayLinkWithTarget(this, NSSelectorFromString("tick"))
    private var width = 0f
    private var height = 0f
    private var last = 0.0

    val view = GLKView(CGRectMake(0.0, 0.0, 0.0, 0.0)).apply {
        enableSetNeedsDisplay = false
        contentScaleFactor = this@GlLoop.scale.toDouble()
        drawableDepthFormat = GLKViewDrawableDepthFormat16
        if (isGround) drawableMultisample = GLKViewDrawableMultisample4X
        opaque = isGround
        backgroundColor = if (isGround) groundColor else UIColor.clearColor
    }

    /** A device without OpenGL ES 3 goes without the scene, which is only decoration. */
    private val scene: GlScene? = context?.let {
        EAGLContext.setCurrentContext(it)
        runCatching { create(if (isGround) IosGl(Palette.ground) else IosGl()) }.getOrNull()
    }

    var isRunning = false
        set(value) {
            if (field == value) return
            field = value
            last = 0.0
            link.paused = !value || scene == null
        }

    init {
        context?.let { view.context = it }
        view.delegate = this
        link.paused = true
        link.addToRunLoop(NSRunLoop.mainRunLoop, NSRunLoopCommonModes)
    }

    @ObjCAction
    fun tick() {
        val (newWidth, newHeight) = view.bounds.useContents { size.width.toFloat() to size.height.toFloat() }
        if (newWidth < 1 || newHeight < 1) return
        EAGLContext.setCurrentContext(context)
        if (newWidth != width || newHeight != height) scene?.resize(newWidth, newHeight, scale)
        width = newWidth
        height = newHeight
        view.display()
    }

    override fun glkView(view: GLKView, drawInRect: CValue<CGRect>) {
        val now = link.timestamp
        scene?.frame(if (last == 0.0) 0f else (now - last).toFloat())
        last = now
    }

    fun stop() {
        link.invalidate()
        EAGLContext.setCurrentContext(context)
        scene?.dispose()
        EAGLContext.setCurrentContext(null)
    }
}

private val groundColor = with(Palette.background) {
    UIColor(red = red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = 1.0)
}
