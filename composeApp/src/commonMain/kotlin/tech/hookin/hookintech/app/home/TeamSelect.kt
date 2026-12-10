package tech.hookin.hookintech.app.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as Extent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.scene.RosterInput
import tech.hookin.hookintech.app.scene.RosterLayer
import tech.hookin.hookintech.app.scene.StageBox
import tech.hookin.hookintech.app.scene.followPointer
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.app.ui.shimmer
import tech.hookin.hookintech.app.ui.shimmerBrush
import tech.hookin.hookintech.app.ui.watchVisibility
import tech.hookin.hookintech.content.Developer
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.content.Team

/** Pick a developer like a character in a game. */
@Composable
fun TeamSelect() {
    val team = Team.developers
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var isInView by remember { mutableStateOf(false) }
    val roster = remember { RosterInput() }
    val places = remember { Places(roster) }
    val density = LocalDensity.current.density
    val window = LocalWindow.current
    val isStill = LocalStillness.current
    val developer = team[selected]
    SideEffect { roster.selected = selected }

    Box(
        Modifier
            .fillMaxWidth()
            .watchVisibility {
                if (isInView && !it) roster.mustRestart = true
                isInView = it
            }
            .onGloballyPositioned {
                places.section = it.positionInRoot()
                places.update(density)
            }
            .followPointer { roster.pointer = it },
    ) {
        if (!isStill) RosterLayer(roster, isInView, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
            Arrangement.spacedBy(24.dp),
            Alignment.CenterHorizontally,
        ) {
            Title(HomeContent.TEAM, if (window.isWide) Size.XL5 else Size.XL3, modifier = Modifier.orb(), align = TextAlign.Center)
            val stage: @Composable (Modifier) -> Unit = {
                Stage(
                    developer,
                    Modifier.onGloballyPositioned { place ->
                        places.stage = place.positionInRoot()
                        places.stageWidth = place.size.width.toFloat()
                        places.update(density)
                    },
                    it,
                    turn = { step -> selected = (selected + step).mod(team.size) },
                )
            }
            if (window.isHuge) Row(Modifier.widthIn(max = 1280.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Who(developer, Alignment.Start, TextAlign.Start) }
                stage(Modifier.width(stageHeight() + 288.dp))
                Box(Modifier.weight(1f), Alignment.CenterEnd) {
                    Box(Modifier.widthIn(max = 384.dp)) { Abilities(developer) }
                }
            } else {
                stage(Modifier.fillMaxWidth())
                Who(developer)
                Box(Modifier.widthIn(max = 384.dp)) { Abilities(developer) }
            }
            Box(Modifier.padding(top = 24.dp).widthIn(max = 1280.dp).fillMaxWidth()) { DeveloperFile(developer) }
        }
    }
}

/** Finds out where in its section the stage is, as the portraits are drawn over the whole section. */
private class Places(private val roster: RosterInput) {
    var section = Offset.Zero
    var stage = Offset.Zero
    var stageWidth = 0f

    fun update(density: Float) {
        if (stageWidth == 0f) return
        val place = stage - section
        roster.stage = StageBox(
            (place.x / density).roundToInt().toFloat(),
            (place.y / density).roundToInt().toFloat(),
            stageWidth / density,
        )
    }
}

@Composable
private fun stageHeight() = maxOf(LocalWindow.current.height * 0.33f, 260.dp)

@Composable
private fun Stage(developer: Developer, square: Modifier, modifier: Modifier, turn: (Int) -> Unit) = Box(
    modifier.height(stageHeight()),
    contentAlignment = Alignment.Center,
) {
    Box(square.fillMaxHeight().aspectRatio(1f).semantics { contentDescription = developer.alt }) {
        if (LocalStillness.current) {
            PictureView(Picture(developer.portrait, developer.alt), Modifier.align(Alignment.Center).fillMaxSize(0.88f), ContentScale.Fit)
        }
        Pedestal(Modifier.align(Alignment.BottomCenter).offset(y = 12.dp).fillMaxWidth(0.92f).aspectRatio(4f))
    }
    Arrow("Previous developer", Icon.CaretLeft, Modifier.align(Alignment.BottomStart)) { turn(-1) }
    Arrow("Next developer", Icon.CaretRight, Modifier.align(Alignment.BottomEnd)) { turn(1) }
}

@Composable
private fun Arrow(label: String, icon: Icon, modifier: Modifier, turn: () -> Unit) =
    RoundButton(icon, label, modifier, border = Palette.greeny, size = 48.dp, onClick = turn)

/** The circuit board the portrait stands on. A soft band of light glides over it. */
@Composable
private fun Pedestal(modifier: Modifier) {
    val light = shimmer()
    Canvas(modifier) {
        // Drawn on a board of 400 by 100.
        val unit = size.width / 400
        val edge = Brush.linearGradient(listOf(Palette.edge, Palette.edge))
        ring(190, 44, unit, edge, Stroke(unit))
        ring(150, 33, unit, edge, Stroke(unit * 3, pathEffect = PathEffect.dashPathEffect(floatArrayOf(unit * 2, unit * 5))))
        ring(112, 23, unit, edge, Stroke(unit))
        val shine = shimmerBrush(light.value, size.width)
        ring(190, 44, unit, shine, Stroke(unit))
        ring(112, 23, unit, shine, Stroke(unit))
    }
}

private fun DrawScope.ring(radiusX: Int, radiusY: Int, unit: Float, brush: Brush, line: Stroke) = drawOval(
    brush,
    Offset((200 - radiusX) * unit, (50 - radiusY) * unit),
    Extent(radiusX * 2 * unit, radiusY * 2 * unit),
    style = line,
)

@Composable
private fun Who(
    developer: Developer,
    alignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    align: TextAlign = TextAlign.Center,
) = Column(Modifier.orb(), horizontalAlignment = alignment) {
    Words(developer.role, color = Palette.spring, weight = FontWeight.SemiBold)
    Title(developer.name, Size.XL4)
    Words(developer.line, modifier = Modifier.padding(top = 8.dp), align = align)
}
