package tech.hookin.hookintech.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalNavigator
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Link
import tech.hookin.hookintech.content.Target

@Composable
fun Modifier.opens(target: Target): Modifier {
    val navigator = LocalNavigator.current
    return clickable(role = Role.Button) { navigator.open(target) }
}

/** The most important button, filled, or another one, outlined. */
@Composable
fun LinkButton(link: Link, isPrimary: Boolean = false) {
    val colors =
        if (isPrimary) Modifier.background(Palette.cream)
        else Modifier.background(Palette.background).border(1.dp, Palette.greeny, CircleShape)
    Box(
        Modifier
            .clip(CircleShape)
            .then(colors)
            .opens(link.target)
            .heightIn(min = 48.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        val color = if (isPrimary) Palette.background else Palette.cream
        Words(link.label, color = color, weight = FontWeight.SemiBold)
    }
}

@Composable
fun RoundButton(
    icon: Icon,
    label: String,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    color: Color = Palette.cream,
    border: Color = Color.Transparent,
    size: Dp = 44.dp,
    onClick: () -> Unit,
) = Box(
    modifier
        .size(size)
        .clip(CircleShape)
        .background(background)
        .border(1.dp, border, CircleShape)
        .clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = label },
    contentAlignment = Alignment.Center,
) {
    IconView(icon, size / 2, color)
}

/** Things in rows of [columns], all equally wide. */
@Composable
fun <T> Grid(items: List<T>, columns: Int, gap: Dp, modifier: Modifier = Modifier, item: @Composable (T) -> Unit) =
    Column(modifier, Arrangement.spacedBy(gap)) {
        for (row in items.chunked(columns)) Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            for (thing in row) Box(Modifier.weight(1f)) { item(thing) }
            repeat(columns - row.size) { Box(Modifier.weight(1f)) }
        }
    }
