package tech.hookin.hookintech.app.scene

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import kotlin.concurrent.Volatile
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.ui.loadPixels
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.space.SpaceScene

/** The box that the tree stands in, in dp. [bottom] is counted from the page's top. */
data class TreeBox(val width: Float, val height: Float, val bottom: Float)

/** What a page tells the 3D behind it. The main thread writes, the one that draws reads. */
class SpaceInput {
    @Volatile
    var scroll = 0f

    @Volatile
    var pointer: Point? = null

    @Volatile
    var tree: TreeBox? = null

    /** Where the tree was hit, until the 3D has seen it. */
    @Volatile
    var hit: Point? = null
}

private const val TREE_PICTURE = "images/points/tree.png"

/** The flying cubes behind a page, and the tree they come from if there is one. */
@Composable
fun SpaceLayer(input: SpaceInput, hasTree: Boolean) {
    if (LocalStillness.current) return
    val treePicture by produceState<Pixels?>(null) { if (hasTree) value = loadPixels(TREE_PICTURE) }
    if (hasTree && treePicture == null) return
    GlSurface(Modifier.fillMaxSize(), SpaceScene.MAX_PIXEL_RATIO, isGround = true, isRunning = true) { gl ->
        SpaceDrawing(gl, treePicture, input)
    }
}

private class SpaceDrawing(gl: Gl, treePicture: Pixels?, private val input: SpaceInput) : GlScene {
    private val scene = SpaceScene(gl, treePicture)
    private var tree: TreeBox? = null

    override fun resize(width: Float, height: Float, pixelRatio: Float) = scene.resize(width, height, pixelRatio)

    override fun frame(seconds: Float) {
        val newTree = input.tree
        if (newTree != null && newTree != tree) scene.placeTree(newTree.width, newTree.height, newTree.bottom)
        tree = newTree
        scene.scroll = input.scroll
        val pointer = input.pointer
        if (pointer == null) scene.losePointer() else scene.movePointer(pointer.x, pointer.y)
        input.hit?.let { scene.hit(it.x, it.y) }
        input.hit = null
        scene.frame(seconds)
    }

    override fun dispose() = scene.dispose()
}
