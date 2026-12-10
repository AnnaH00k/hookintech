package tech.hookin.hookintech.web.scene

import kotlin.js.Promise
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Developer
import tech.hookin.hookintech.roster.Portrait
import tech.hookin.hookintech.roster.RosterScene

/** Building a portrait takes a moment, so the page gets a break before each one. */
private const val BREAK_MILLIS = 120

/**
 * The turntable of portraits, drawn over the whole [area], so that particles can fly through it.
 * The front portrait stands in [stage].
 */
internal class Portraits(
    private val team: List<Developer>,
    private val stage: HTMLElement,
    private val area: HTMLElement,
    private var selected: Int,
    private val onReady: () -> Unit,
) {
    private val cleanup = Cleanup()
    private var scene: RosterScene? = null
    private var isGone = false

    init {
        load(selected).then { first -> if (!isGone) start(first) }
    }

    private fun load(index: Int): Promise<Portrait> {
        val developer = team[index]
        return Promise.all(arrayOf(loadPixels(developer.portrait), loadPixels(developer.depth)))
            .then { (picture, depth) -> Portrait(picture, depth, developer.style) }
    }

    private fun start(first: Portrait) {
        val canvas = document.createElement("canvas") as HTMLCanvasElement
        val gl = canvas.openGl(isSmooth = false) ?: return
        val firstIndex = selected
        val roster = RosterScene(gl, team.size, firstIndex)
        roster.add(firstIndex, first)
        scene = roster
        canvas.style.position = "absolute"
        canvas.style.asDynamic().pointerEvents = "none"
        stage.appendChild(canvas)
        cleanup.add {
            roster.dispose()
            canvas.discard()
        }

        val layOut = { layOut(canvas, roster) }
        layOut()
        cleanup.watchSize(stage, area, handle = layOut)
        followPointer(canvas, roster)

        val loop = FrameLoop(roster::frame)
        cleanup.add { loop.isRunning = false }
        cleanup.watchVisibility(canvas) { isVisible ->
            loop.isRunning = isVisible
            if (!isVisible) roster.restart()
        }
        onReady()
        loadOthers(roster, firstIndex)
    }

    private fun layOut(canvas: HTMLCanvasElement, roster: RosterScene) {
        val box = stage.getBoundingClientRect()
        val origin = area.getBoundingClientRect()
        val left = (box.left - origin.left).toFloat()
        val top = (box.top - origin.top).toFloat()
        val width = area.clientWidth.toFloat()
        val height = area.clientHeight.toFloat()
        canvas.resize(width, height, RosterScene.PIXEL_RATIO)
        canvas.style.left = "${-left}px"
        canvas.style.top = "${-top}px"
        roster.layOut(width, height, RosterScene.PIXEL_RATIO, left, top, box.width.toFloat())
    }

    private fun followPointer(canvas: HTMLCanvasElement, roster: RosterScene) {
        for (type in listOf("pointermove", "pointerdown")) cleanup.listen(window, type) {
            it as PointerEvent
            val box = canvas.getBoundingClientRect()
            roster.movePointer((it.clientX - box.left).toFloat(), (it.clientY - box.top).toFloat())
        }
        for (type in listOf("pointerup", "pointercancel")) cleanup.listen(window, type) {
            if ((it as PointerEvent).pointerType != "mouse") roster.losePointer()
        }
        cleanup.listen(document.documentElement!!, "pointerleave") { roster.losePointer() }
    }

    private fun loadOthers(roster: RosterScene, first: Int, step: Int = 1) {
        if (step >= team.size) return
        val index = (first + step) % team.size
        window.setTimeout({
            if (!isGone) load(index).then { portrait ->
                if (!isGone) {
                    roster.add(index, portrait)
                    loadOthers(roster, first, step + 1)
                }
            }
        }, BREAK_MILLIS)
        // The table may have been turned while the first portrait was loading.
        roster.select(selected)
    }

    fun select(index: Int) {
        selected = index
        scene?.select(index)
    }

    fun dispose() {
        isGone = true
        cleanup.run()
    }
}
