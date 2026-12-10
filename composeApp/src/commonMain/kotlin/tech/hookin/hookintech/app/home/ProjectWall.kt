package tech.hookin.hookintech.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.CarouselMotion
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.movingOrb
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.app.ui.watchVisibility
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Project
import tech.hookin.hookintech.content.Projects

/** All projects in a moving carousel. A tap opens the large view. */
@Composable
fun ProjectWall() {
    val moves = !LocalStillness.current
    var isInView by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf<Project?>(null) }

    Column(
        Modifier.fillMaxWidth().watchVisibility { isInView = it }.padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.orb(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Title(HomeContent.PROJECTS, if (LocalWindow.current.isWide) Size.XL5 else Size.XL3)
            if (moves) RoundButton(
                if (isPaused) Icon.Play else Icon.Pause,
                if (isPaused) "Move the projects" else "Pause the projects",
                color = Palette.moss,
            ) { isPaused = !isPaused }
        }
        if (moves) MovingTiles(isInView, isRunning = isInView && !isPaused && opened == null) { opened = it }
        else StillTiles { opened = it }
    }
    opened?.let { ProjectDialog(it) { opened = null } }
}

private class Tiles(val width: Dp, val gap: Dp)

/** As wide as on the website: at least a third of the window, so one is always free to come in again. */
@Composable
private fun tiles(): Tiles {
    val window = LocalWindow.current.width
    return Tiles(maxOf(window * 0.34f, minOf(320.dp, window * 0.82f)), (window * 0.02f).coerceIn(16.dp, 48.dp))
}

/** A row to scroll sideways. */
@Composable
private fun StillTiles(open: (Project) -> Unit) = Row(
    Modifier.horizontalScroll(rememberScrollState()).padding(16.dp, 24.dp),
    Arrangement.spacedBy(tiles().gap),
) {
    for (project in Projects.all) Tile(project, hasVideo = false, isPlaying = false, Modifier.width(tiles().width)) { open(project) }
}

@Composable
private fun MovingTiles(isInView: Boolean, isRunning: Boolean, open: (Project) -> Unit) {
    val density = LocalDensity.current
    val tiles = tiles()
    val window = with(density) { LocalWindow.current.width.toPx() }
    val tileWidth = with(density) { tiles.width.toPx() }
    val step = tileWidth + with(density) { tiles.gap.toPx() }
    val motion = remember { CarouselMotion(Projects.all.size) }
    remember(window, tileWidth, step) { motion.measure(window, tileWidth, step) }

    /** Counts frames, so that the tiles are drawn anew. */
    var frame by remember { mutableIntStateOf(0) }
    var isHeld by remember { mutableStateOf(false) }

    /** The tiles in the window. Only those have videos, as a phone can play just a few at once. */
    var seen by remember { mutableStateOf(emptySet<Int>()) }

    LaunchedEffect(isInView, isRunning, window) {
        if (!isInView) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) withFrameNanos { now ->
            if (!isHeld) motion.advance((now - last) / 1e9f, isHalted = !isRunning)
            last = now
            frame++
            val inWindow = Projects.all.indices.filterTo(HashSet()) { motion.place(it) in -tileWidth..window }
            if (inWindow != seen) seen = inWindow
        }
    }

    var lastDrag by remember { mutableStateOf(0L) }
    var now by remember { mutableStateOf(0L) }
    Box(
        Modifier
            .fillMaxWidth()
            .clipToBounds()
            .pointerInput(motion) {
                awaitPointerEventScope {
                    while (true) now = awaitPointerEvent(PointerEventPass.Initial).changes.first().uptimeMillis
                }
            }
            .pointerInput(motion) {
                detectHorizontalDragGestures(
                    onDragStart = { isHeld = true },
                    onDragEnd = {
                        isHeld = false
                        if (now - lastDrag > CarouselMotion.THROW_MILLIS) motion.stop()
                    },
                    onDragCancel = { isHeld = false },
                ) { change, amount ->
                    val millis = (change.uptimeMillis - change.previousUptimeMillis).coerceAtLeast(MIN_DRAG_MILLIS)
                    motion.drag(-amount, -amount / millis * 1000)
                    lastDrag = change.uptimeMillis
                }
            }
            .padding(vertical = 24.dp),
    ) {
        Projects.all.forEachIndexed { index, project ->
            val place = Modifier.width(tiles.width).graphicsLayer {
                // Reading it makes this run before every frame.
                frame
                val side = motion.side(index)
                val size = CarouselMotion.EYE / (CarouselMotion.EYE - CarouselMotion.depth(side))
                translationX = motion.place(index)
                rotationY = CarouselMotion.turn(side)
                scaleX = size
                scaleY = size
                cameraDistance = CarouselMotion.EYE * density.density / POINTS_PER_INCH
            }
            Tile(project, hasVideo = index in seen, isPlaying = isRunning, place) { open(project) }
        }
    }
}

private const val MIN_DRAG_MILLIS = 4L

/** Compose measures the distance of the eye in inches of 72 pixels. */
private const val POINTS_PER_INCH = 72f

@Composable
private fun Tile(project: Project, hasVideo: Boolean, isPlaying: Boolean, modifier: Modifier, open: () -> Unit) =
    Column(modifier.clickable(role = Role.Button, onClick = open)) {
        val shape = RoundedCornerShape(8.dp)
        Box(Modifier.fillMaxWidth().aspectRatio(1.6f).clip(shape).background(Palette.raised)) {
            SiteScreen(project.preview, hasVideo, isPlaying)
            Box(Modifier.fillMaxSize().border(1.dp, Palette.edge, shape))
        }
        Column(Modifier.movingOrb().padding(top = 12.dp)) {
            Title(project.name, if (LocalWindow.current.isWide) Size.XL else Size.LG)
            Words(project.preview.description, Size.SM)
        }
    }
