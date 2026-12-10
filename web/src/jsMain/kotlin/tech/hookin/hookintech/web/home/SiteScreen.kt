package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Source
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Video
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLVideoElement
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Preview
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.asset
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css

/** Share of the video that must be in view before it plays. */
private const val IN_VIEW = 0.35

/** A website as a silent, slowly scrolling video. Fills its parent. */
@Composable
internal fun SiteScreen(preview: Preview, onVideo: (HTMLVideoElement, Cleanup) -> Unit) = Video({
    css("absolute inset-0 h-full w-full object-cover")
    attr("poster", asset(preview.poster))
    attr("preload", "none")
    attr("muted", "")
    attr("loop", "")
    attr("playsinline", "")
    ref { video ->
        val cleanup = Cleanup()
        video.muted = true
        onVideo(video, cleanup)
        onDispose { cleanup.run() }
    }
}) {
    Source({
        attr("src", asset(preview.webm))
        attr("type", "video/webm")
    })
    Source({
        attr("src", asset(preview.mp4))
        attr("type", "video/mp4")
    })
}

/** Plays it, unless the browser refuses. */
fun HTMLVideoElement.start() {
    asDynamic().play().catch { }
}

/**
 * With several videos on a page, Chrome slows everything down to their 30 frames per second.
 * So a canvas shows the frames, and the video itself is hidden.
 */
internal fun showOnCanvas(video: HTMLVideoElement, canvas: HTMLCanvasElement, cleanup: Cleanup) {
    val context = canvas.getContext("2d") as? CanvasRenderingContext2D ?: return
    val frames = video.asDynamic()
    if (frames.requestVideoFrameCallback == undefined) return
    var request: dynamic = null
    fun draw() {
        if (canvas.width != video.videoWidth) {
            canvas.width = video.videoWidth
            canvas.height = video.videoHeight
        }
        context.drawImage(video, 0.0, 0.0)
        video.style.visibility = "hidden"
        request = frames.requestVideoFrameCallback { draw() }
    }
    request = frames.requestVideoFrameCallback { draw() }
    cleanup.add {
        frames.cancelVideoFrameCallback(request)
        video.style.visibility = ""
    }
}

/** A website in a browser frame. Its video plays while it is in view. A click opens the site. */
@Composable
fun SitePreview(preview: Preview) {
    var video by remember { mutableStateOf<HTMLVideoElement?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isInView by remember { mutableStateOf(false) }
    // What the visitor chose with the button beats everything else.
    var mayPlay by remember { mutableStateOf(!prefersStillness) }

    LaunchedEffect(video, isInView, mayPlay) {
        video?.run { if (isInView && mayPlay) start() else pause() }
    }

    Div({ css("trace-card rounded-xl border border-edge bg-lighterBackground shadow-2xl shadow-black transition-colors hover:border-greeny") }) {
        LinkTo(
            Target.Outside(preview.url),
            "block focus-visible:outline focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-cream",
            { aria("label", "Open ${preview.name}") },
        ) {
            Span({ css("block truncate px-4 py-2 text-center text-sm text-moss") }) { Text(preview.address) }
            Span({ css("relative block aspect-[16/10]") }) {
                SiteScreen(preview) { element, cleanup ->
                    video = element
                    cleanup.listen(element, "play") { isPlaying = true }
                    cleanup.listen(element, "pause") { isPlaying = false }
                    cleanup.watchVisibility(element, IN_VIEW) { isInView = it }
                }
            }
        }
        Button({
            attr("type", "button")
            aria("label", "${if (isPlaying) "Pause" else "Play"} the ${preview.name} video")
            css("absolute bottom-3 right-3 grid h-11 w-11 place-items-center rounded-full bg-background/80 text-cream transition-colors hover:bg-background focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream")
            onClick { mayPlay = !isPlaying }
        }) { IconView(if (isPlaying) Icon.Pause else Icon.Play, 20) }
    }
}
