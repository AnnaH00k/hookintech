package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.content.Studies
import tech.hookin.hookintech.content.StudyProgram

private val LINE = Color(0xFF2A3828)
private val CARD = Color(0xFF151C14)
private val TEXT = Color(0xFFA0A2A0)
private val faint = TEXT.copy(alpha = 0.8f)

/** Study programs along a line down the page. On wide screens they stand on both sides of it. */
@Composable
fun StudiesPage() = PlainPage(Palette.background) {
    val isLarge = LocalWindow.current.isLarge
    Column(
        Modifier.padding(top = headerHeight() + 40.dp, start = 16.dp, end = 16.dp, bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Words(Studies.TITLE, Size.XL4, TEXT, Modifier.semantics { heading() }, FontWeight.Bold, TextAlign.Center)
        Words(Studies.INTRO, color = faint, modifier = Modifier.padding(top = 8.dp, bottom = 48.dp), align = TextAlign.Center)
        Column(
            Modifier
                .widthIn(max = 1024.dp)
                .fillMaxWidth()
                .drawBehind {
                    val x = if (isLarge) size.width / 2 - 1.dp.toPx() else 0f
                    drawRect(LINE, Offset(x, 0f), size.copy(width = 2.dp.toPx()))
                },
        ) {
            Studies.programs.forEachIndexed { index, program -> Stop(program, isLarge, isLeft = isLarge && index % 2 == 0) }
        }
        Words(
            Studies.CLOSING,
            color = faint,
            modifier = Modifier.padding(top = 32.dp).widthIn(max = 672.dp),
            align = TextAlign.Center,
            isItalic = true,
        )
    }
}

@Composable
private fun Stop(program: StudyProgram, isLarge: Boolean, isLeft: Boolean) = Row(
    Modifier.fillMaxWidth().padding(vertical = 32.dp),
    if (isLeft || !isLarge) Arrangement.Start else Arrangement.End,
    Alignment.CenterVertically,
) {
    if (!isLeft && !isLarge) Branch()
    Row(Modifier.fillMaxWidth(if (isLarge) 0.5f else 1f), verticalAlignment = Alignment.CenterVertically) {
        if (!isLeft && isLarge) Branch()
        val shape = RoundedCornerShape(8.dp)
        Column(
            Modifier.weight(1f).clip(shape).background(CARD).border(1.dp, LINE.copy(alpha = 0.3f), shape).padding(24.dp),
        ) {
            Words(program.title, Size.XL, TEXT, weight = FontWeight.Bold)
            Words(program.impact, Size.SM, faint, Modifier.padding(top = 12.dp, bottom = 16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(LINE.copy(alpha = 0.3f)))
            Words(Studies.UNIVERSITIES, Size.XS, TEXT.copy(alpha = 0.6f), Modifier.padding(top = 12.dp))
            Words(program.universities, Size.SM, faint)
        }
        if (isLeft) Branch()
    }
}

/** The way from the line to a card. */
@Composable
private fun Branch() = Box(Modifier.size(32.dp, 2.dp).background(LINE))
