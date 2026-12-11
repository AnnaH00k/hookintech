package tech.hookin.hookintech.app.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.content.Picture

/** A picture behind a window in the page. It moves more slowly than the page. */
@Composable
fun ParallaxPicture(picture: Picture, modifier: Modifier) {
    val isStill = LocalStillness.current
    val windowHeight = with(LocalDensity.current) { LocalWindow.current.height.toPx() }
    var place by remember { mutableFloatStateOf(0f) }
    Box(modifier.clipToBounds().onGloballyPositioned { place = it.positionInRoot().y }) {
        PictureView(
            picture,
            Modifier.fillMaxSize().graphicsLayer {
                if (isStill) return@graphicsLayer
                scaleX = PARALLAX_SCALE
                scaleY = PARALLAX_SCALE
                val room = size.height * (PARALLAX_SCALE - 1) / 2
                translationY = (0.5f - place / windowHeight).coerceIn(-1f, 1f) * room
            },
        )
    }
}

private const val PARALLAX_SCALE = 1.3f

/** Two things on top of each other, and a handle to move the border between them. */
@Composable
fun BeforeAfter(label: String, modifier: Modifier, before: @Composable () -> Unit, after: @Composable () -> Unit) {
    var split by remember { mutableFloatStateOf(0.5f) }
    Box(
        modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ -> split = (change.position.x / size.width).coerceIn(0f, 1f) }
            }
            .pointerInput(Unit) { detectTapGestures { split = (it.x / size.width).coerceIn(0f, 1f) } }
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(split, 0f..1f)
                setProgress {
                    split = it.coerceIn(0f, 1f)
                    true
                }
            },
    ) {
        Box(Modifier.matchParentSize()) { before() }
        Box(
            Modifier.matchParentSize().drawWithContent {
                val x = size.width * split
                clipRect(left = x) { this@drawWithContent.drawContent() }
                drawLine(Palette.cream, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                drawCircle(Palette.cream, 22.dp.toPx(), Offset(x, size.height / 2))
                // An arrow to each side
                for (side in listOf(-1, 1)) for (end in listOf(-1, 1)) drawLine(
                    Palette.background,
                    Offset(x + side * 12.dp.toPx(), size.height / 2),
                    Offset(x + side * 6.dp.toPx(), size.height / 2 + end * 6.dp.toPx()),
                    2.dp.toPx(),
                )
            },
        ) { after() }
    }
}

/** Strips on top of each other. The chosen one is open and shows its text. */
@Composable
fun Accordion(
    passages: List<Passage>,
    color: (Int) -> Color,
    openHeight: Int,
    family: FontFamily? = null,
    picture: (Int) -> Picture? = { null },
) = Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    var open by remember { mutableIntStateOf(0) }
    val isStill = LocalStillness.current
    passages.forEachIndexed { index, passage ->
        val isOpen = open == index
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(color(index))
                .clickable(role = Role.Button) { open = index }
                .then(if (isStill) Modifier else Modifier.animateContentSize())
                .height(if (isOpen) openHeight.dp else 56.dp),
        ) {
            val image = picture(index)
            if (image != null) {
                PictureView(image, Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Palette.background.copy(alpha = 0.55f)))
            }
            Column(
                Modifier.align(if (isOpen) Alignment.BottomStart else Alignment.CenterStart).padding(horizontal = 20.dp, vertical = 12.dp),
                Arrangement.spacedBy(6.dp),
            ) {
                val size = if (isOpen) Size.XL2 else Size.LG
                if (family == null) Title(passage.title, size) else Title(passage.title, size, family = family)
                if (isOpen) Words(passage.text, color = Palette.cream, isRelaxed = true)
            }
        }
    }
}
