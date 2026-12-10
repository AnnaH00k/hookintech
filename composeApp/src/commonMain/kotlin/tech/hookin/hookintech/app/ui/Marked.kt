package tech.hookin.hookintech.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.Palette

private val LINE = 2.dp

/** A line down the left side. */
fun Modifier.marked(gap: Dp = 16.dp): Modifier =
    drawBehind { drawRect(Palette.greeny, size = size.copy(width = LINE.toPx())) }.padding(start = LINE + gap)

@Composable
fun MarkedWords(text: String, color: Color = Palette.moss, gap: Dp = 16.dp) =
    Words(text, color = color, modifier = Modifier.marked(gap))
