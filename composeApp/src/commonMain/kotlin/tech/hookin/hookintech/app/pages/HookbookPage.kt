package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.IconView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.HookbookContent

private val DARK = Color(0xFF1D150A)
private val BROWN = Color(0xFF4A3C31)
private val TEXT = Color(0xFFB9AFA1)
private val LIGHT = Color(0xFFF5F0E8)
private val SERIF = FontFamily.Serif

@Composable
fun HookbookPage() = PlainPage(DARK) {
    val window = LocalWindow.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(DARK, Color(0xFF120E0B), DARK)))
            .padding(top = headerHeight(), start = 32.dp, end = 32.dp, bottom = 48.dp),
        Arrangement.spacedBy(80.dp),
        Alignment.CenterHorizontally,
    ) {
        Column(Modifier.padding(top = 16.dp), Arrangement.spacedBy(24.dp), Alignment.CenterHorizontally) {
            Title(HookbookContent.TITLE, Size.XL6, TEXT, family = SERIF)
            Words(HookbookContent.SUBTITLE, Size.XL2, TEXT, align = TextAlign.Center, isItalic = true, family = SERIF)
            Words(HookbookContent.INTRO, Size.LG, TEXT, align = TextAlign.Center)
        }
        Grid(
            HookbookContent.features,
            columns = if (window.isHuge) 4 else if (window.isLarge) 2 else 1,
            gap = 32.dp,
            Modifier.widthIn(max = 1152.dp),
        ) { FeatureCard(it) }
        Library()
    }
}

@Composable
private fun FeatureCard(feature: HookbookContent.Feature) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(DARK.copy(alpha = 0.9f)).border(1.dp, BROWN, shape).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconView(feature.icon, if (feature.hasSmallIcon) 40.dp else 48.dp, BROWN)
        Words(feature.title, Size.XL, TEXT, Modifier.padding(top = 16.dp), FontWeight.SemiBold, TextAlign.Center, family = SERIF)
        Words(feature.description, Size.SM, TEXT, Modifier.padding(top = 8.dp), align = TextAlign.Center, isRelaxed = true)
    }
}

@Composable
private fun Library() {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .widthIn(max = 1152.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(DARK, BROWN, DARK)))
            .border(1.dp, Color(0xFF271D0F), shape),
    ) {
        Stars(Modifier.matchParentSize())
        Column(
            Modifier.padding(if (LocalWindow.current.isWide) 40.dp else 20.dp),
            Arrangement.spacedBy(32.dp),
            Alignment.CenterHorizontally,
        ) {
            Title(HookbookContent.LIBRARY, Size.XL3, TEXT, align = TextAlign.Center, family = SERIF)
            val shelves = listOf(HookbookContent.environments, HookbookContent.interactions)
            Grid(shelves, if (LocalWindow.current.isLarge) 2 else 1, 40.dp) { Shelf(it) }
        }
    }
}

@Composable
private fun Shelf(list: HookbookContent.FeatureList) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(DARK, Color(0xFF2D2016))), alpha = 0.95f)
            .border(1.dp, BROWN.copy(alpha = 0.5f), shape)
            .padding(32.dp),
        Arrangement.spacedBy(16.dp),
    ) {
        Title(list.title, Size.XL2, TEXT, Modifier.padding(bottom = 8.dp), family = SERIF)
        for (item in list.items) Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconView(list.icon, 24.dp, BROWN)
            Words(item, color = TEXT)
        }
    }
}

private const val STARS = 60

private class Star {
    val x = Random.nextFloat()
    val y = Random.nextFloat()
    val opacity = 0.1f + Random.nextFloat() * 0.2f
}

@Composable
private fun Stars(modifier: Modifier) {
    val stars = remember { List(STARS) { Star() } }
    Canvas(modifier) {
        for (star in stars) {
            drawCircle(LIGHT, 1.dp.toPx(), Offset(star.x * size.width, star.y * size.height), star.opacity)
        }
    }
}
