package tech.hookin.hookintech.app.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.LinkButton
import tech.hookin.hookintech.app.ui.MarkedWords
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Project

private const val GROW_MILLIS = 420

/** The large view of a project. */
@Composable
fun ProjectDialog(project: Project, close: () -> Unit) = Dialog(close, DialogProperties(usePlatformDefaultWidth = false)) {
    val window = LocalWindow.current
    val isStill = LocalStillness.current
    val growth = remember { Animatable(if (isStill) 1f else 0f) }
    LaunchedEffect(Unit) { growth.animateTo(1f, tween(GROW_MILLIS)) }
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .widthIn(max = 1280.dp)
            .fillMaxWidth(0.94f)
            .heightIn(max = window.height * 0.92f)
            .graphicsLayer {
                alpha = 0.4f + 0.6f * growth.value
                scaleX = 0.6f + 0.4f * growth.value
                scaleY = scaleX
            }
            .clip(shape)
            .background(Palette.background)
            .border(1.dp, Palette.edge, shape),
    ) {
        Box(Modifier.verticalScroll(rememberScrollState()).padding(20.dp).padding(top = 44.dp)) {
            if (window.isHuge) Row(horizontalArrangement = Arrangement.spacedBy(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(3f)) { SitePreview(project.preview) }
                Box(Modifier.weight(2f)) { Story(project) }
            } else Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                SitePreview(project.preview)
                Story(project)
            }
        }
        RoundButton(Icon.Close, "Close", Modifier.align(Alignment.TopEnd).padding(12.dp), Palette.background, onClick = close)
    }
}

@Composable
private fun Story(project: Project) = Column {
    Words(project.name, Size.LG, Palette.spring, weight = FontWeight.SemiBold)
    Title(project.headline, Size.XL4, modifier = Modifier.padding(top = 12.dp))
    if (project.story.isNotEmpty()) Words(project.story, Size.LG, modifier = Modifier.padding(top = 24.dp), isRelaxed = true)
    if (project.facts.isNotEmpty()) Column(Modifier.padding(top = 24.dp), Arrangement.spacedBy(12.dp)) {
        for (fact in project.facts) MarkedWords(fact, Palette.cream)
    }
    FlowRow(Modifier.padding(top = 32.dp), Arrangement.spacedBy(12.dp), Arrangement.spacedBy(12.dp)) {
        project.links.forEachIndexed { index, link -> LinkButton(link, isPrimary = index == 0) }
    }
}
