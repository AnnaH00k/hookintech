package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Main
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.web.frame.CircuitBackground
import tech.hookin.hookintech.web.frame.SiteFooter
import tech.hookin.hookintech.web.scene.SpaceLayer
import tech.hookin.hookintech.web.ui.css

@Composable
fun HomePage() = Div({ css("relative isolate bg-background") }) {
    CircuitBackground()
    SpaceLayer(hasTree = true)
    Main({ css("relative z-10 overflow-x-clip") }) {
        Hero()
        ProjectWall()
        RisingSection(HomeContent.EXPLORE) { LinkCards() }
        RisingSection(HomeContent.LAB) { LabCard() }
        TeamSelect()
        LabPhotos()
    }
    SiteFooter()
}
