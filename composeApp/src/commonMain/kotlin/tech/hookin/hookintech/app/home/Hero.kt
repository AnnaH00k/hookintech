package tech.hookin.hookintech.app.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.scene.Point
import tech.hookin.hookintech.app.scene.SpaceInput
import tech.hookin.hookintech.app.scene.TreeBox
import tech.hookin.hookintech.app.ui.LinkButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.app.ui.pathOf
import tech.hookin.hookintech.content.Company
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Link
import tech.hookin.hookintech.content.Sections
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.TreeArt

@Composable
fun Hero(space: SpaceInput) {
    val window = LocalWindow.current
    val density = LocalDensity.current.density
    // On a low window, the tree would end up under the header.
    val top = if (window.height < LOW) headerHeight() else PADDING
    Column(
        Modifier.fillMaxWidth().heightIn(min = window.height).padding(horizontal = SIDE.dp).padding(top = top, bottom = PADDING),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        // The tree stands in this box.
        Box(
            Modifier
                .fillMaxWidth()
                .height(minOf(window.height * 0.27f, window.width * 0.38f))
                .onGloballyPositioned {
                    val bottom = it.positionInParent().y + it.size.height + top.value * density
                    space.tree = TreeBox(it.size.width / density, it.size.height / density, bottom / density)
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val treeTop = space.tree?.run { bottom - height } ?: 0f
                        space.hit = Point(tap.x / density + SIDE, tap.y / density + treeTop - space.scroll)
                    }
                },
        ) { if (LocalStillness.current) StillTree() }
        Column(Modifier.padding(top = 12.dp).orb(), horizontalAlignment = Alignment.CenterHorizontally) {
            Title(
                buildAnnotatedString {
                    for (part in Company.nameParts) {
                        withStyle(SpanStyle(if (part.isBright) Palette.cream else Palette.bark)) { append(part.text) }
                    }
                },
                if (window.isWide) Size.XL5 else Size.XL3,
            )
            Words(
                Company.TAGLINE,
                if (window.isWide) Size.XL else Size.LG,
                modifier = Modifier.padding(top = 8.dp).widthIn(max = 380.dp),
                align = TextAlign.Center,
            )
            Box(Modifier.padding(top = 20.dp)) {
                LinkButton(Link(HomeContent.START, Target.Section(Sections.PROJECTS)), isPrimary = true)
            }
        }
    }
}

/** The space beside and above the hero. */
private const val SIDE = 24f
private val PADDING = 64.dp
private val LOW = 480.dp

/** The logo's tree, for those who want no movement. */
@Composable
private fun StillTree() {
    val path = remember { pathOf(TreeArt.OUTLINE).apply { fillType = PathFillType.EvenOdd } }
    Canvas(Modifier.fillMaxSize()) {
        val share = minOf(size.width / TreeArt.WIDTH, size.height / TreeArt.HEIGHT)
        translate((size.width - TreeArt.WIDTH * share) / 2, (size.height - TreeArt.HEIGHT * share) / 2) {
            scale(share, pivot = Offset.Zero) { drawPath(path, Palette.bark) }
        }
    }
}
