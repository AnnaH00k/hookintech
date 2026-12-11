package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.frame.PageFooter
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.ui.Accordion
import tech.hookin.hookintech.app.ui.BeforeAfter
import tech.hookin.hookintech.app.ui.LinkButton
import tech.hookin.hookintech.app.ui.ParallaxPicture
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.HookbookContent

private val DARK = Color(0xFF1D150A)
private val TEXT = Color(0xFFCBBFAE)
private val LIGHT = Color(0xFFF0E4D0)
private val ROUGH = Color(0xFFD8C8AB)
private val PAPER = Color(0xFFF5F0E8)
private val INK = Color(0xFF2D2016)
private val SERIF = FontFamily.Serif

/** The colors of the books on the shelf. */
private val COVERS = listOf(Color(0xFF4A3C31), Color(0xFF5C3D22), Color(0xFF4D4526))

/** It looks like an old book, unlike the other pages. */
@Composable
fun HookbookPage() = PlainPage(DARK) {
    Welcome()
    Column(
        Modifier.widthIn(max = 960.dp).padding(horizontal = 24.dp, vertical = 64.dp),
        Arrangement.spacedBy(72.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Title(HookbookContent.DRAFT_TITLE, Size.XL3, LIGHT, family = SERIF)
            Words(HookbookContent.DRAFT_INTRO, Size.LG, TEXT, isRelaxed = true)
            Drafts()
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Title(HookbookContent.CHAPTERS_TITLE, Size.XL3, LIGHT, family = SERIF)
            Words(HookbookContent.CHAPTERS_INTRO, Size.LG, TEXT, isRelaxed = true)
            Accordion(HookbookContent.chapters, { COVERS[it % COVERS.size] }, openHeight = 200, family = SERIF)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Title(HookbookContent.LIBRARY, Size.XL2, LIGHT, family = SERIF)
            Words(HookbookContent.LIBRARY_INTRO, color = TEXT, isRelaxed = true)
            LinkButton(HookbookContent.end)
        }
    }
    PageFooter()
}

@Composable
private fun Welcome() = Box(Modifier.fillMaxWidth().height(LocalWindow.current.height * 0.9f)) {
    ParallaxPicture(HookbookContent.world, Modifier.matchParentSize())
    Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, DARK))))
    Column(Modifier.align(Alignment.BottomStart).padding(24.dp).padding(bottom = 24.dp), Arrangement.spacedBy(8.dp)) {
        Words(HookbookContent.status, color = LIGHT)
        Title(HookbookContent.TITLE, Size.XL6, LIGHT, family = SERIF)
        Words(HookbookContent.SUBTITLE, Size.XL2, LIGHT, isItalic = true, family = SERIF)
        Words(HookbookContent.INTRO, Size.LG, LIGHT, Modifier.padding(top = 8.dp), isRelaxed = true)
    }
}

@Composable
private fun Drafts() = BeforeAfter(
    HookbookContent.DRAFT_INTRO,
    Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(16.dp)),
    before = {
        Column(Modifier.fillMaxSize().background(ROUGH).padding(24.dp), Arrangement.spacedBy(12.dp)) {
            Words(HookbookContent.DRAFT, Size.SM, INK, weight = FontWeight.Bold)
            Words(HookbookContent.ROUGH, Size.LG, INK, isItalic = true, isRelaxed = true, family = FontFamily.Cursive)
        }
    },
    after = {
        Column(Modifier.fillMaxSize().background(PAPER).padding(24.dp), Arrangement.spacedBy(12.dp)) {
            Words(HookbookContent.FINISHED, Size.SM, INK, Modifier.fillMaxWidth(), FontWeight.Bold, TextAlign.End)
            Words(HookbookContent.POLISHED, Size.LG, INK, isRelaxed = true, family = SERIF)
        }
    },
)
