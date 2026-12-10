package tech.hookin.hookintech.app.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.resources.Res
import tech.hookin.hookintech.app.resources.bricolage
import tech.hookin.hookintech.app.resources.inter

/** Sizes of text and the heights of its lines, named like those of the website. */
enum class Size(val letters: Int, val line: Int) {
    XS(12, 16),
    SM(14, 20),
    BASE(16, 24),
    LG(18, 28),
    XL(20, 28),
    XL2(24, 32),
    XL3(30, 36),
    XL4(36, 41),
    XL5(48, 50),
    XL6(60, 62),
}

private val bodyWeights =
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

@Composable
private fun bodyFont() = FontFamily(
    bodyWeights.map {
        Font(Res.font.inter, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

@Composable
private fun displayFont() = FontFamily(
    Font(
        Res.font.bricolage,
        FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight)),
    ),
)

@Composable
fun Words(
    text: String,
    size: Size = Size.BASE,
    color: Color = Palette.moss,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start,
    isItalic: Boolean = false,
    /** Lines farther apart, for longer texts. */
    isRelaxed: Boolean = false,
    family: FontFamily = bodyFont(),
    isOneLine: Boolean = false,
) = BasicText(
    text = text,
    modifier = modifier,
    maxLines = if (isOneLine) 1 else Int.MAX_VALUE,
    style = TextStyle(
        color = color,
        fontSize = size.letters.sp,
        lineHeight = if (isRelaxed) (size.letters * RELAXED).sp else size.line.sp,
        fontFamily = family,
        fontWeight = weight,
        fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
        textAlign = align,
    ),
)

private const val RELAXED = 1.625f

/** Large and bold. */
@Composable
fun Title(
    text: AnnotatedString,
    size: Size,
    color: Color = Palette.cream,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
    family: FontFamily = displayFont(),
) = BasicText(
    text = text,
    modifier = modifier.semantics { heading() },
    style = TextStyle(
        color = color,
        fontSize = size.letters.sp,
        lineHeight = size.line.sp,
        fontFamily = family,
        fontWeight = FontWeight.Bold,
        textAlign = align,
        lineBreak = LineBreak.Heading,
    ),
)

@Composable
fun Title(
    text: String,
    size: Size,
    color: Color = Palette.cream,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
    family: FontFamily = displayFont(),
) = Title(AnnotatedString(text), size, color, modifier, align, family)
