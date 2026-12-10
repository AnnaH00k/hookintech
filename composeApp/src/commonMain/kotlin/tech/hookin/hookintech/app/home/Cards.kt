package tech.hookin.hookintech.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.content.HomeContent

/** The part of the window in which the entrance happens. */
private const val ENTRANCE = 0.6f

/** A plain section of the home page that rises from the board. */
@Composable
fun RisingSection(heading: String, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val isStill = LocalStillness.current
    val window = with(density) { LocalWindow.current.height.toPx() }
    val isWide = LocalWindow.current.isWide

    /** 0 to 1: how far it has come in. */
    var entrance by remember { mutableFloatStateOf(1f) }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = if (isWide) 96.dp else 64.dp)
            .onGloballyPositioned {
                val distance = ((window - it.positionInWindow().y) / (window * ENTRANCE)).coerceIn(0f, 1f)
                val left = 1 - distance
                entrance = if (isStill) 1f else 1 - left * left * left
            },
    ) {
        Column(
            Modifier.fillMaxWidth().graphicsLayer {
                val away = 1 - entrance
                translationY = away * 80 * density.density
                rotationX = away * 18
                cameraDistance = 1400 * density.density / 72
            },
        ) {
            Box(Modifier.padding(bottom = 32.dp).orb()) { Title(heading, if (isWide) Size.XL5 else Size.XL4) }
            content()
        }
    }
}

@Composable
fun LinkCards() = Grid(HomeContent.links, if (LocalWindow.current.isHuge) 4 else if (LocalWindow.current.isWide) 2 else 1, 16.dp) { link ->
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Palette.panel)
            .border(1.dp, Palette.edge, shape)
            .opens(link.target)
            .padding(24.dp),
    ) {
        Words(link.title, Size.LG, Palette.cream, weight = FontWeight.SemiBold)
        Words(link.description, modifier = Modifier.padding(top = 4.dp))
    }
}

/** The VR library, as the small experiment it is. */
@Composable
fun LabCard() {
    val library = HomeContent.vrLibrary
    val shape = RoundedCornerShape(12.dp)
    val modifier = Modifier.fillMaxWidth().clip(shape).background(Palette.panel).border(1.dp, Palette.edge, shape)
    if (LocalWindow.current.isWide) Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        PictureView(library.image, Modifier.weight(1f).aspectRatio(1.6f))
        LabWords(Modifier.weight(2f).padding(24.dp))
    } else Column(modifier) {
        PictureView(library.image, Modifier.fillMaxWidth().aspectRatio(16f / 9))
        LabWords(Modifier.padding(24.dp))
    }
}

@Composable
private fun LabWords(modifier: Modifier) = Column(modifier) {
    Words(HomeContent.vrLibrary.name, Size.LG, Palette.cream, weight = FontWeight.SemiBold)
    Words(HomeContent.vrLibrary.description, modifier = Modifier.padding(top = 4.dp))
}
