package tech.hookin.hookintech.app.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import kotlin.concurrent.Volatile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import tech.hookin.hookintech.app.ui.loadPixels
import tech.hookin.hookintech.content.Developer
import tech.hookin.hookintech.content.Team
import tech.hookin.hookintech.graphics.Gl
import tech.hookin.hookintech.roster.Portrait
import tech.hookin.hookintech.roster.RosterScene

/** The square in which the front portrait stands, in dp. */
data class StageBox(val left: Float, val top: Float, val width: Float)

/** What the page tells the portraits. The main thread writes, the one that draws reads. */
class RosterInput {
    @Volatile
    var selected = 0

    @Volatile
    var pointer: Point? = null

    @Volatile
    var stage: StageBox? = null

    /** Once the portraits are out of view, they gather anew for the next time. */
    @Volatile
    var mustRestart = false

    @Volatile
    var portraits = List<Portrait?>(Team.developers.size) { null }
}

/** Portraits take a while to build, so they are kept. */
private val finishedPortraits = arrayOfNulls<Portrait>(Team.developers.size)

/** Pause before the next portrait, so that the device can do other things. */
private const val BREAK_MILLIS = 120L

/** The turntable of portraits, over the whole section, so that particles can fly through it. */
@Composable
fun RosterLayer(input: RosterInput, isRunning: Boolean, modifier: Modifier) {
    LaunchedEffect(input) {
        val first = input.selected
        for (step in Team.developers.indices) {
            val index = (first + step) % Team.developers.size
            val portrait = finishedPortraits[index] ?: buildPortrait(Team.developers[index])
            finishedPortraits[index] = portrait
            input.portraits = input.portraits.toMutableList().also { it[index] = portrait }
        }
    }
    GlSurface(modifier, RosterScene.PIXEL_RATIO, isGround = false, isRunning = isRunning) { RosterDrawing(it, input) }
}

private suspend fun buildPortrait(developer: Developer): Portrait {
    val picture = loadPixels(developer.portrait)
    val depth = loadPixels(developer.depth)
    return withContext(Dispatchers.Default) { Portrait(picture, depth, developer.style) }.also { delay(BREAK_MILLIS) }
}

private class RosterDrawing(gl: Gl, private val input: RosterInput) : GlScene {
    private val scene = RosterScene(gl, Team.developers.size, input.selected)
    private val shown = arrayOfNulls<Portrait>(Team.developers.size)
    private var stage: StageBox? = null
    private var width = 1f
    private var height = 1f
    private var pixelRatio = 1f

    override fun resize(width: Float, height: Float, pixelRatio: Float) {
        this.width = width
        this.height = height
        this.pixelRatio = pixelRatio
        // It has to be laid out again.
        stage = null
    }

    override fun frame(seconds: Float) {
        val newStage = input.stage ?: return
        if (newStage != stage) with(newStage) { scene.layOut(this@RosterDrawing.width, height, pixelRatio, left, top, width) }
        stage = newStage
        addPortraits()
        scene.select(input.selected)
        if (input.mustRestart) scene.restart()
        input.mustRestart = false
        val pointer = input.pointer
        if (pointer == null) scene.losePointer() else scene.movePointer(pointer.x, pointer.y)
        scene.frame(seconds)
    }

    /** Adds those that were built since. One per frame, as each takes a moment. */
    private fun addPortraits() {
        val portraits = input.portraits
        val index = portraits.indices.find { portraits[it] != null && shown[it] == null } ?: return
        shown[index] = portraits[index]
        scene.add(index, portraits[index]!!)
    }

    override fun dispose() = scene.dispose()
}
