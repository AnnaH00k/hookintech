package tech.hookin.hookintech.app.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as Extent
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.MarkedWords
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.marked
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.content.Developer
import tech.hookin.hookintech.content.Stat
import tech.hookin.hookintech.content.Team

/** Special move and stats. */
@Composable
fun Abilities(developer: Developer) = Column(Modifier.fillMaxWidth().orb()) {
    Words("Special move")
    Title(developer.move.name, Size.XL2)
    Column(Modifier.padding(top = 12.dp), Arrangement.spacedBy(6.dp)) {
        for (stat in developer.stats) key(developer.id, stat.label) { StatBar(stat) }
    }
}

/** The pads light up one after the other. */
@Composable
private fun StatBar(stat: Stat) = Row(
    Modifier.fillMaxWidth(),
    Arrangement.spacedBy(16.dp),
    Alignment.CenterVertically,
) {
    val isStill = LocalStillness.current
    val lit = remember { Animatable(if (isStill) stat.value.toFloat() else 0f) }
    LaunchedEffect(Unit) {
        val end = stat.value.toFloat()
        lit.animateTo(end, tween((end * 50).roundToInt(), delayMillis = 200, easing = LinearEasing))
    }
    Words(stat.label, modifier = Modifier.weight(1f))
    Canvas(Modifier.semantics { contentDescription = "${stat.value} of ${Stat.FULL}" }.size((Stat.FULL * 13 - 3).dp, 16.dp)) {
        // Pads past the last one hang over, so all bars start in line.
        for (pad in 0 until maxOf(Stat.FULL, stat.value)) {
            val color = lerp(Palette.edge, Palette.spring, (lit.value - pad).coerceIn(0f, 1f))
            drawRoundRect(
                color,
                Offset(pad * 13.dp.toPx(), 0f),
                Extent(10.dp.toPx(), size.height),
                CornerRadius(2.dp.toPx()),
            )
        }
    }
}

/** More about the chosen developer. */
@Composable
fun DeveloperFile(developer: Developer) {
    val columns = if (LocalWindow.current.isLarge) 2 else 1
    if (developer.record.isEmpty()) return TechStack()
    Grid(listOf(true, false), columns, 40.dp, Modifier.orb()) { isMove ->
        if (isMove) Column {
            Heading(developer.move.name)
            Words(developer.move.description, Size.LG, isRelaxed = true)
        } else Column {
            Heading("${developer.name} at work")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (entry in developer.record) MarkedWords(entry)
            }
        }
    }
}

@Composable
private fun TechStack() = Column(Modifier.orb()) {
    val window = LocalWindow.current
    Heading("Tech stack")
    Grid(Team.skills, if (window.isHuge) 4 else if (window.isWide) 2 else 1, 20.dp) { skill ->
        Column(Modifier.marked()) {
            Words(skill.title, color = Palette.cream, weight = FontWeight.SemiBold)
            for (detail in skill.details) Words(detail)
        }
    }
}

@Composable
private fun Heading(text: String) = Title(text, Size.XL2, modifier = Modifier.padding(bottom = 16.dp))
