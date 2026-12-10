package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.IconView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.content.PoliticsContent

private val DARK = Color(0xFF283150)
private val BLUE = Color(0xFF4E577E)
private val LINE = Color(0xFF3B4A6B)
private val SOFT = Color(0xFFA8B1D7)

@Composable
fun HookedOnPoliticsPage() = PlainPage(DARK) {
    Welcome()
    Reasons()
    Concept()
    Steps()
}

@Composable
private fun Welcome() {
    val window = LocalWindow.current
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = window.height * 0.94f)
            .background(Brush.verticalGradient(listOf(DARK, BLUE)))
            .padding(horizontal = 16.dp),
        Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        Alignment.CenterHorizontally,
    ) {
        Heading(PoliticsContent.TITLE, if (window.isLarge) Size.XL5 else Size.XL3, TextAlign.Center)
        Words(
            PoliticsContent.INTRO,
            if (window.isLarge) Size.XL else Size.BASE,
            Color.White,
            Modifier.widthIn(max = 700.dp),
            align = TextAlign.Center,
        )
        Words(
            PoliticsContent.JOIN,
            Size.SM,
            Color.White,
            Modifier.clip(RoundedCornerShape(6.dp)).background(DARK).padding(horizontal = 32.dp, vertical = 10.dp),
            FontWeight.Medium,
        )
    }
}

@Composable
private fun Reasons() = Box(
    Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(BLUE, DARK))).padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
) {
    val isLarge = LocalWindow.current.isLarge
    TwoParts(
        Modifier.widthIn(max = 1280.dp),
        {
            Heading(PoliticsContent.reasons.title, if (isLarge) Size.XL4 else Size.XL3)
            Words(PoliticsContent.reasons.text, color = Color.White, modifier = Modifier.padding(top = 16.dp))
        },
        {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                for (problem in PoliticsContent.problems) Card(problem)
            }
        },
    )
}

@Composable
private fun Concept() = Box(Modifier.widthIn(max = 896.dp).padding(horizontal = 16.dp, vertical = 80.dp)) {
    TwoParts(
        Modifier,
        {
            Heading(PoliticsContent.concept.title, Size.XL4)
            Words(PoliticsContent.concept.text, Size.LG, Color.White, Modifier.padding(top = 16.dp))
        },
        {
            Heading(PoliticsContent.FEATURES, Size.XL2)
            for (feature in PoliticsContent.features) Row(
                Modifier.padding(top = 12.dp),
                Arrangement.spacedBy(8.dp),
            ) {
                IconView(Icon.Check, 32.dp, Color.White)
                Column {
                    Words(feature.title, color = Color.White, weight = FontWeight.Bold)
                    Words(feature.text, color = SOFT)
                }
            }
        },
    )
}

@Composable
private fun Steps() = Column(Modifier.padding(16.dp).padding(bottom = 40.dp).widthIn(max = 896.dp)) {
    Heading(PoliticsContent.implementation.title, Size.XL3)
    Words(PoliticsContent.implementation.text, Size.LG, Color.White, Modifier.padding(top = 12.dp, bottom = 20.dp))
    Column(
        Modifier.drawBehind { drawRect(LINE, Offset(8.dp.toPx(), 0f), size.copy(width = 2.dp.toPx())) },
        Arrangement.spacedBy(24.dp),
    ) {
        for (step in PoliticsContent.steps) Box(
            Modifier
                .drawBehind { drawCircle(BLUE, 6.dp.toPx(), Offset(9.dp.toPx(), 16.dp.toPx())) }
                .padding(start = 24.dp),
        ) { Card(step) }
    }
}

/** Side by side on large screens, one below the other on small ones. */
@Composable
private fun TwoParts(modifier: Modifier, one: @Composable () -> Unit, other: @Composable () -> Unit) =
    Grid(listOf(one, other), if (LocalWindow.current.isLarge) 2 else 1, 32.dp, modifier) { part -> Column { part() } }

@Composable
private fun Card(passage: Passage) = Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BLUE).padding(24.dp),
    Arrangement.spacedBy(8.dp),
) {
    Heading(passage.title, Size.XL)
    Words(passage.text, color = Color.White)
}

@Composable
private fun Heading(text: String, size: Size, align: TextAlign = TextAlign.Start) =
    Words(text, size, Color.White, Modifier.semantics { heading() }, FontWeight.Bold, align)
