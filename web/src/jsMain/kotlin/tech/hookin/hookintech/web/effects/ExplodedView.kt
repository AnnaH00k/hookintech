package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.visions.ExplodedScene
import tech.hookin.hookintech.visions.Model
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.scene.discard
import tech.hookin.hookintech.web.scene.openGl
import tech.hookin.hookintech.web.scene.resize
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** How far to scroll for each part, in hundredths of the window. */
private const val STEP = 50

/** At these shares of the way the model is apart, and whole again. */
private const val APART = 0.12
private const val LAST = 0.92

/** Windows at least this wide have room for the model beside the words. */
private const val WIDE = 1024
private const val HEADER = 64f

/** A model that comes apart while scrolling, with a passage about each of its parts. */
@Composable
fun ExplodedView(model: Model, title: String, intro: String, end: String, passages: List<Passage>) =
    if (prefersStillness) StillParts(title, passages) else LivingParts(model, title, intro, end, passages)

@Composable
private fun LivingParts(model: Model, title: String, intro: String, end: String, passages: List<Passage>) = Section({
    css("relative")
    style { property("height", "${200 + passages.size * STEP}vh") }
}) {
    // -1 stands for the heading, and one more than the last part for the end.
    var part by remember { mutableStateOf(-1) }
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        Div({
            css("absolute inset-0")
            hideFromReaders()
            ref { container ->
                val cleanup = Cleanup()
                val section = container.section()
                section.followScroll(cleanup) {
                    part = if (it < APART) -1
                    else ((it - APART) / (LAST - APART) * passages.size).toInt().coerceAtMost(passages.size)
                }
                startModel(container, section, model, { if (part < passages.size) part else -1 }, cleanup)
                onDispose { cleanup.run() }
            }
        })
        Div({ css("pointer-events-none absolute inset-x-0 bottom-0 mx-auto flex h-[38vh] max-w-7xl px-6 lg:inset-y-0 lg:h-auto") }) {
            Div({ css("relative w-full lg:w-[40%]") }) {
                Div({ css("exploded-words ${if (part < 0) "is-shown" else ""}") }) {
                    H2({ css("font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-6xl") }) { Text(title) }
                    P({ css("mt-4 max-w-[36ch] text-lg leading-relaxed sm:text-xl") }) { Text(intro) }
                }
                P({ css("exploded-words ${if (part == passages.size) "is-shown" else ""} font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-6xl") }) {
                    Text(end)
                }
                Ol {
                    passages.forEachIndexed { index, passage ->
                        Li({ css("exploded-words ${if (part == index) "is-shown" else ""}") }) {
                            H3({ css("font-display text-3xl font-bold leading-tight text-cream text-balance sm:text-5xl") }) { Text(passage.title) }
                            P({ css("mt-3 max-w-[36ch] text-lg leading-relaxed sm:mt-5 sm:text-xl") }) { Text(passage.text) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StillParts(title: String, passages: List<Passage>) = Section({ css("mx-auto max-w-7xl px-6 py-24") }) {
    H2({ css("font-display text-4xl font-bold text-cream sm:text-6xl") }) { Text(title) }
    Ol({ css("mt-10 grid gap-x-12 gap-y-8 sm:grid-cols-2 lg:grid-cols-3") }) {
        for (passage in passages) Li({ css("border-t border-edge pt-5") }) {
            H3({ css("font-display text-2xl font-bold text-cream") }) { Text(passage.title) }
            P({ css("mt-2 text-lg leading-relaxed") }) { Text(passage.text) }
        }
    }
}

private fun startModel(container: HTMLElement, section: HTMLElement, model: Model, part: () -> Int, cleanup: Cleanup) {
    val canvas = document.createElement("canvas") as HTMLCanvasElement
    val gl = canvas.openGl(isSmooth = true) ?: return
    val scene = ExplodedScene(gl, model)
    container.appendChild(canvas)
    cleanup.add {
        scene.dispose()
        canvas.discard()
    }

    fun layOut() {
        val pixelRatio = window.devicePixelRatio.toFloat().coerceAtMost(ExplodedScene.MAX_PIXEL_RATIO)
        val width = container.clientWidth.toFloat()
        val height = container.clientHeight.toFloat()
        canvas.resize(width, height, pixelRatio)
        scene.resize(width, height, pixelRatio)
        if (width >= WIDE) scene.place(width * 0.4f, HEADER, width * 0.58f, height - HEADER)
        else scene.place(0f, HEADER, width, height * 0.62f - HEADER)
    }
    layOut()
    cleanup.watchSize(container) { layOut() }
    cleanup.listen(window, "pointermove") {
        it as PointerEvent
        scene.leanX = it.clientX.toFloat() / window.innerWidth * 2 - 1
        scene.leanY = it.clientY.toFloat() / window.innerHeight * 2 - 1
    }

    val loop = FrameLoop { seconds ->
        val progress = section.scrollProgress()
        scene.spread = if (progress < LAST) (progress / APART).coerceAtMost(1.0).toFloat() else 0f
        scene.part = part()
        scene.frame(seconds)
    }
    cleanup.watchVisibility(section) { loop.isRunning = it }
    cleanup.add { loop.isRunning = false }
}
