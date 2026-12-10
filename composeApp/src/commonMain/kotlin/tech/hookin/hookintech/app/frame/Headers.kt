package tech.hookin.hookintech.app.frame

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalNavigator
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.IconView
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.content.Company
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Navigation
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.content.Target

private val HEIGHT = 64.dp

/** How much of a page's top lies under the header. */
@Composable
fun headerHeight() = HEIGHT + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

@Composable
fun SiteHeader(page: Page) = Column(Modifier.fillMaxWidth().background(Palette.background.copy(alpha = 0.92f))) {
    val isWide = LocalWindow.current.isWide
    Row(
        Modifier.fillMaxWidth().height(headerHeight()).padding(top = headerHeight() - HEIGHT).padding(horizontal = if (isWide) 24.dp else 12.dp),
        Arrangement.SpaceBetween,
        Alignment.CenterVertically,
    ) {
        PictureView(
            Picture("images/HookInTechImageWithoutText.png", "${Company.name} home"),
            Modifier.opens(Target.To(Page.Home)).size(if (isWide) 80.dp else 56.dp, 44.dp),
            ContentScale.Fit,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 4.dp)) {
            for (link in Navigation.header) {
                val isOpen = (link.target as? Target.To)?.page == page
                Words(
                    link.label,
                    if (isWide) Size.BASE else Size.SM,
                    if (isOpen) Palette.spring else Palette.moss,
                    Modifier.opens(link.target).padding(horizontal = 6.dp, vertical = 12.dp),
                    FontWeight.Medium,
                    isOneLine = true,
                )
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.edge))
}

/** Keeps the clock and the other white signs of the device readable on a bright page. */
@Composable
fun StatusBarShade() = Box(
    Modifier.fillMaxWidth().height(headerHeight() - HEIGHT).background(Palette.background.copy(alpha = 0.6f)),
)

/** The way back, at the top of a page with a look of its own. */
@Composable
fun BackHeader(color: Color, background: Color) = Box(
    Modifier.fillMaxWidth().padding(top = headerHeight() - HEIGHT).padding(16.dp),
    contentAlignment = Alignment.Center,
) {
    val navigator = LocalNavigator.current
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .clickable(role = Role.Button) { navigator.goBack() }
            .semantics { contentDescription = "Back" }
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) { IconView(Icon.House, 32.dp, color) }
}

/** The way back on a page without a header. */
@Composable
fun BackButton() = Box(Modifier.padding(top = headerHeight() - HEIGHT).padding(12.dp)) {
    val navigator = LocalNavigator.current
    RoundButton(Icon.ArrowLeft, "Back", background = Palette.background.copy(alpha = 0.7f)) { navigator.goBack() }
}
