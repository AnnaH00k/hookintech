package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.frame.PlainPage
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.content.FabAppContent
import tech.hookin.hookintech.content.Link

private val BLUE = Color(0xFF141C3C)
private val DARK = Color(0xFF04091E)
private val BEIGE = Color(0xFFD1D3CA)
private val SERIF = FontFamily.Serif

@Composable
fun FabAppPage() = PlainPage(BEIGE) {
    val isLarge = LocalWindow.current.isLarge
    FlowRow(
        Modifier.fillMaxWidth().padding(top = headerHeight()).padding(16.dp),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        Arrangement.spacedBy(8.dp),
    ) {
        for (entry in FabAppContent.menu) Words(entry, Size.XL, BLUE, Modifier.padding(8.dp), FontWeight.Light, family = SERIF)
        BlueButton(FabAppContent.download)
    }
    Column(
        Modifier.fillMaxWidth().background(BLUE).padding(horizontal = 24.dp, vertical = 80.dp),
        Arrangement.spacedBy(24.dp),
        Alignment.CenterHorizontally,
    ) {
        Title(FabAppContent.BENEFITS, Size.XL4, BEIGE, align = TextAlign.Center, family = SERIF)
        Grid(FabAppContent.benefits, if (isLarge) 3 else 1, 24.dp, Modifier.widthIn(max = if (isLarge) 1152.dp else 384.dp)) {
            BenefitCard(it)
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(40.dp).navigationBarsPadding(),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterHorizontally,
    ) {
        Title(FabAppContent.TITLE, Size.XL4, BLUE, family = SERIF)
        Column(Modifier.widthIn(max = 896.dp)) {
            for (line in FabAppContent.about) Words(line, Size.LG, BLUE, weight = FontWeight.SemiBold)
        }
        Words(FabAppContent.QUESTIONS, Size.LG, BLUE, weight = FontWeight.Light, align = TextAlign.Center)
        BlueButton(FabAppContent.contact)
    }
}

@Composable
private fun BenefitCard(benefit: FabAppContent.Benefit) = Column(
    Modifier.clip(RoundedCornerShape(8.dp)).background(DARK).padding(16.dp),
    Arrangement.spacedBy(16.dp),
) {
    PictureView(benefit.picture, Modifier.fillMaxWidth().aspectRatio(478f / 639).clip(RoundedCornerShape(8.dp)))
    Words(benefit.text, color = BEIGE, weight = FontWeight.SemiBold)
}

@Composable
private fun BlueButton(link: Link) = Words(
    link.label,
    Size.LG,
    BEIGE,
    Modifier.clip(RoundedCornerShape(8.dp)).background(BLUE).opens(link.target).padding(horizontal = 16.dp, vertical = 8.dp),
    FontWeight.SemiBold,
    family = SERIF,
)
