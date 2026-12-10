package tech.hookin.hookintech.web.scene

import androidx.compose.runtime.Composable
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.space.SpaceScene
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** The element on the page that the 3D tree stands in. */
const val TREE_BOX = "hero-tree"
private const val TREE_PICTURE = "images/points/tree.png"

/**
 * The flying cubes behind a page, and the tree they come from if there is one. Without WebGL or
 * with reduced motion, the flat circuit stays instead.
 */
@Composable
fun SpaceLayer(hasTree: Boolean = false) = Div({
    css("pointer-events-none fixed inset-x-0 top-0 z-0 h-screen")
    hideFromReaders()
    ref { container ->
        val cleanup = Cleanup()
        var isGone = false
        if (!prefersStillness) {
            if (hasTree) loadPixels(TREE_PICTURE).then { if (!isGone) startSpace(container, it, cleanup) }
            else startSpace(container, null, cleanup)
        }
        onDispose {
            isGone = true
            cleanup.run()
        }
    }
})

private fun startSpace(container: HTMLElement, treePicture: Pixels?, cleanup: Cleanup) {
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    val gl = canvas.openGl(isSmooth = true) ?: return
    val treeBox = if (treePicture == null) null else document.getElementById(TREE_BOX) as? HTMLElement
    val scene = SpaceScene(gl, treePicture.takeIf { treeBox != null })
    container.appendChild(canvas)
    cleanup.add {
        scene.dispose()
        canvas.discard()
    }

    fun placeTree() {
        if (treeBox == null) return
        val bottom = treeBox.topOnPage() + treeBox.offsetHeight
        scene.placeTree(treeBox.offsetWidth.toFloat(), treeBox.offsetHeight.toFloat(), bottom)
    }

    fun layOut() {
        val pixelRatio = window.devicePixelRatio.toFloat().coerceAtMost(SpaceScene.MAX_PIXEL_RATIO)
        val width = container.clientWidth.toFloat()
        val height = container.clientHeight.toFloat()
        canvas.resize(width, height, pixelRatio)
        scene.resize(width, height, pixelRatio)
        placeTree()
    }

    val loop = FrameLoop { seconds ->
        scene.scroll = window.scrollY.toFloat()
        scene.frame(seconds)
    }
    layOut()
    cleanup.watchSize(container) { layOut() }
    followPointer(scene, cleanup)
    if (treeBox != null) {
        cleanup.watchSize(treeBox) { placeTree() }
        letTreeBeHit(treeBox, scene, cleanup)
    }

    val root = document.documentElement as HTMLElement
    root.setAttribute("data-space", "live")
    cleanup.add { root.removeAttribute("data-space") }
    loop.isRunning = true
    cleanup.add { loop.isRunning = false }
}

private fun followPointer(scene: SpaceScene, cleanup: Cleanup) {
    cleanup.listen(window, "pointermove") {
        it as PointerEvent
        scene.movePointer(it.clientX.toFloat(), it.clientY.toFloat())
    }
    // A finger that lifts is gone, a mouse is not.
    for (type in listOf("pointerup", "pointercancel")) cleanup.listen(window, type) {
        if ((it as PointerEvent).pointerType != "mouse") scene.losePointer()
    }
    cleanup.listen(document.documentElement!!, "pointerleave") { scene.losePointer() }
}

private fun letTreeBeHit(treeBox: HTMLElement, scene: SpaceScene, cleanup: Cleanup) {
    cleanup.listen(treeBox, "pointermove") {
        treeBox.style.cursor = if (scene.isOnTree((it as MouseEvent).clientX.toFloat())) "pointer" else ""
    }
    cleanup.listen(treeBox, "click") {
        it as MouseEvent
        scene.hit(it.clientX.toFloat(), it.clientY.toFloat())
    }
}

/** Place on the page, without the effects of transforms. */
private fun HTMLElement.topOnPage(): Float {
    var top = 0
    var element: HTMLElement? = this
    while (element != null) {
        top += element.offsetTop
        element = element.offsetParent as? HTMLElement
    }
    return top.toFloat()
}
