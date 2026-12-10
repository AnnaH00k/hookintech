package tech.hookin.hookintech.space

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.graphics.LinearColor
import tech.hookin.hookintech.graphics.Matrix
import tech.hookin.hookintech.graphics.Pixels
import tech.hookin.hookintech.graphics.ease
import tech.hookin.hookintech.graphics.spread

/**
 * The 3D behind a page: cubes that float around the window. On the home page they fly out of the
 * cube tree. Lengths are CSS pixels or dp; places are counted from the window's upper left corner.
 */
class SpaceScene(private val gl: Gl, treePicture: Pixels? = null, private val random: Random = Random) {
    private val cubes = FlyingCubes(CAPACITY, random)
    private val tree = treePicture?.let { CubeTree(it, random) }
    private val renderer = SpaceRenderer(gl, cubes, tree)
    private val camera = Matrix.create()
    private val treeModel = Matrix.create()
    private val zone = Zone()
    private val nextCube = ::newSource

    private var width = 1f
    private var height = 1f
    private var pixelRatio = 1f
    private var count = MIN_CUBES
    private var time = 0f

    /** The tree's box on the page, and its size in there. */
    private var boxWidth = 0f
    private var boxHeight = 0f
    private var treeBottom = 0f
    private var treeScale = 1f

    /** Where the tree stands, counted up from the window's middle, and how it is turned. */
    private var ground = 0f
    private var leanX = 0f
    private var leanY = 0f

    /** Counted from the window's middle, to the right and up. */
    private var hasPointer = false
    private var pointerX = 0f
    private var pointerY = 0f

    /** Follows the pointer, between -1 and 1. */
    private var swayX = 0f
    private var swayY = 0f

    /** How far the page is scrolled. */
    var scroll = 0f

    fun resize(width: Float, height: Float, pixelRatio: Float) {
        this.width = width.coerceAtLeast(1f)
        this.height = height.coerceAtLeast(1f)
        this.pixelRatio = pixelRatio
        cubes.resize(this.width, this.height)
        count = (this.width * this.height / PIXELS_PER_CUBE).roundToInt().coerceIn(MIN_CUBES, MAX_CUBES)
        Matrix.perspective(camera, 2 / VISIBLE, this.width / this.height, 1f, FAR, this.height / VISIBLE)
        fitTree()
    }

    /** The tree fills a box on the page, which ends [bottom] below the page's top. */
    fun placeTree(width: Float, height: Float, bottom: Float) {
        boxWidth = width
        boxHeight = height
        treeBottom = bottom
        fitTree()
    }

    private fun fitTree() {
        val tree = tree ?: return
        treeScale = min(
            boxHeight * TREE_RISE / tree.height,
            min(boxWidth, width) * TREE_SHARE / (tree.halfWidth * 2),
        )
        zone.radiusX = tree.halfWidth * treeScale * ZONE_SHARE + ZONE_MARGIN
        zone.radiusY = tree.height * treeScale / 2 * ZONE_SHARE + ZONE_MARGIN
    }

    fun movePointer(x: Float, y: Float) {
        hasPointer = true
        pointerX = x - width / 2
        pointerY = height / 2 - y
    }

    fun losePointer() {
        hasPointer = false
        pointerX = 0f
        pointerY = 0f
    }

    fun isOnTree(x: Float): Boolean = tree != null && abs(x - width / 2) < tree.halfWidth * treeScale

    /** Hits the tree there: its cubes fly away, and free ones shoot out. */
    fun hit(x: Float, y: Float) {
        if (tree == null || !isOnTree(x) || time < FIRST_CUBE) return
        val hitX = x - width / 2
        val hitY = height / 2 - y
        tree.impact(toTreeX(hitX, hitY), toTreeY(hitY))
        cubes.burst(BURST) {
            val angle = random.spread(2 * PI.toFloat())
            Source(hitX + cos(angle) * 8, hitY + sin(angle) * 8, tree.randomTip().color, treeScale, angle)
        }
    }

    // The way back through the tree's turn, for a point on the plane through its foot.
    private fun toTreeX(x: Float, y: Float) = (x * cos(leanY) + (y - ground) * sin(leanX) * sin(leanY)) / treeScale
    private fun toTreeY(y: Float) = (y - ground) * cos(leanX) / treeScale

    /** Moves everything on by that much time, and draws it. */
    fun frame(seconds: Float) {
        val delta = seconds.coerceIn(0f, MAX_STEP)
        time += delta
        val follow = ease(FOLLOW_SPEED, delta)
        swayX += (pointerX / (width / 2) - swayX) * follow
        swayY += (pointerY / (height / 2) - swayY) * follow

        gl.beginFrame((width * pixelRatio).roundToInt(), (height * pixelRatio).roundToInt())
        if (tree != null && scroll < treeBottom) {
            frameTree(tree, delta)
            cubes.zone = zone
        } else {
            cubes.zone = null
        }
        cubes.advance(delta, count, nextCube, hasPointer, pointerX, pointerY)
        renderer.drawCubes(camera)
    }

    private fun frameTree(tree: CubeTree, delta: Float) {
        ground = height / 2 - treeBottom + scroll
        leanX = LEAN - swayY * TURN * 0.5f
        leanY = swayX * TURN
        zone.centerY = ground + tree.height * treeScale / 2
        Matrix.model(treeModel, 0f, ground, 0f, treeScale, leanX, leanY)
        val haveCubesMoved = tree.advance(delta, hasPointer, toTreeX(pointerX, pointerY), toTreeY(pointerY))
        renderer.drawTree(camera, treeModel, haveCubesMoved)
    }

    private fun newSource(): Source? {
        if (time < (if (tree == null) FIRST_CUBE_WITHOUT_TREE else FIRST_CUBE)) return null
        if (tree == null || scroll > treeBottom * 0.8f) return fromEdge()
        val tip = tree.randomTip()
        return Source(
            x = treeModel[0] * tip.x + treeModel[4] * tip.y,
            y = treeModel[1] * tip.x + treeModel[5] * tip.y + ground,
            color = tip.color,
            size = treeScale,
            angle = tip.angle + random.spread(0.6f),
        )
    }

    private fun fromEdge(): Source {
        val isRight = random.nextBoolean()
        return Source(
            x = (width / 2 + 20) * (if (isRight) 1 else -1),
            y = random.spread(height),
            color = COLORS[random.nextInt(COLORS.size)],
            size = 6f,
            angle = (if (isRight) PI.toFloat() else 0f) + random.spread(1f),
        )
    }

    fun dispose() = renderer.dispose()

    companion object {
        /** Sharper than this is not worth the work. */
        const val MAX_PIXEL_RATIO = 1.75f

        /** The height of what a camera with a 40 degree view sees, at a distance of 1. */
        private val VISIBLE = 2 * tan(20 * PI.toFloat() / 180)
        private const val FAR = 10_000f
        private const val MAX_STEP = 0.1f

        /** Share of the window's width that the tree may take. */
        private const val TREE_SHARE = 0.92f

        /** And of its box's height, since the top leans towards the eye. */
        private const val TREE_RISE = 0.93f

        /** The tree is seen a little from above, and turns a little with the pointer. */
        private const val LEAN = 0.13f
        private const val TURN = 0.08f
        private const val FOLLOW_SPEED = 3f

        /** Cubes in a small window and in a large one. */
        private const val MIN_CUBES = 30
        private const val MAX_CUBES = 80
        private const val CAPACITY = 200
        private const val PIXELS_PER_CUBE = 16_000f

        /** Cubes leave the tree once it has grown, in seconds. */
        private const val FIRST_CUBE = 2.2f
        private const val FIRST_CUBE_WITHOUT_TREE = 0.5f

        /** Cubes that a click on the tree shoots out. */
        private const val BURST = 45

        /** Other cubes keep away from the tree: the size of that ellipse by the tree's size, and pixels around it. */
        private const val ZONE_SHARE = 1.22f
        private const val ZONE_MARGIN = 14f
        private val COLORS = listOf(0x8F9678, 0x76844F, 0xA9AD92, 0x66704F).map { LinearColor.fromSrgb(it) }
    }
}
