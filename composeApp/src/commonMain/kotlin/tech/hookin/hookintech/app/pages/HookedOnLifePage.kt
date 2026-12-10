package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.IconView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.LifeContent
import tech.hookin.hookintech.content.LineIcon
import tech.hookin.hookintech.content.Passage

private val SAND = Color(0xFFC4B8AC)
private val LIGHT = Color(0xFFD1C8BD)
private val BROWN = Color(0xFF7E674E)
private val DARK = Color(0xFF1E0C08)

@Composable
fun HookedOnLifePage() = PlainPage(SAND) {
    Column(
        Modifier
            .padding(top = headerHeight() + 16.dp)
            .widthIn(max = 928.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LIGHT)
            .padding(horizontal = 16.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Heading(LifeContent.TITLE, Size.XL4)
        Words(LifeContent.INTRO, Size.LG, DARK, Modifier.padding(bottom = 32.dp), align = TextAlign.Center)
        Words(LifeContent.MOTTO, Size.SM, BROWN, align = TextAlign.Center, isItalic = true)
    }
    Block {
        Heading(LifeContent.GOALS)
        CheckList(LifeContent.goals)
    }
    val window = LocalWindow.current
    Grid(
        LifeContent.features,
        columns = if (window.isHuge) 3 else if (window.isLarge) 2 else 1,
        gap = 24.dp,
        Modifier.padding(horizontal = 16.dp, vertical = 32.dp).widthIn(max = 1280.dp),
    ) { FeatureCard(it) }
    Block {
        Heading(LifeContent.ACCESS)
        Words(LifeContent.ACCESS_INTRO, Size.LG, DARK, Modifier.padding(bottom = 32.dp), align = TextAlign.Center)
        CheckList(LifeContent.measures)
    }
    Box(Modifier.height(48.dp))
}

@Composable
private fun Block(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.padding(horizontal = 16.dp, vertical = 32.dp).widthIn(max = 896.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    content = content,
)

@Composable
private fun Heading(text: String, size: Size = Size.XL3) = Words(
    text,
    size,
    BROWN,
    Modifier.padding(bottom = 24.dp).semantics { heading() },
    FontWeight.Bold,
    TextAlign.Center,
)

@Composable
private fun CheckList(items: List<String>) = Grid(items, if (LocalWindow.current.isLarge) 2 else 1, 24.dp) { item ->
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconView(LineIcon.Check, 24.dp, BROWN)
        Words(item, Size.LG, DARK)
    }
}

@Composable
private fun FeatureCard(feature: Passage) = Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(LIGHT).padding(24.dp),
) {
    Words(feature.title, Size.XL, DARK, Modifier.semantics { heading() }, FontWeight.SemiBold)
    Words(feature.text, color = DARK, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
    Words(
        LifeContent.MORE,
        Size.SM,
        Color(0xFFF3EFEC).copy(alpha = 0.6f),
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(DARK.copy(alpha = 0.3f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        FontWeight.Medium,
    )
}
