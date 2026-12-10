package tech.hookin.hookintech.app.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import tech.hookin.hookintech.app.LocalNavigator
import tech.hookin.hookintech.app.Navigator
import tech.hookin.hookintech.app.frame.PageFooter
import tech.hookin.hookintech.app.frame.SpacePage
import tech.hookin.hookintech.app.frame.headerHeight
import tech.hookin.hookintech.app.scene.SpaceInput
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Sections

@Composable
fun HomePage() {
    val navigator = LocalNavigator.current
    val scroll = rememberScrollState()
    val space = remember { SpaceInput() }
    val sections = remember { mutableStateMapOf(Navigator.TOP to 0f) }
    val header = with(LocalDensity.current) { headerHeight().toPx() }

    LaunchedEffect(navigator.section) {
        val id = navigator.section ?: return@LaunchedEffect
        val top = snapshotFlow { sections[id] }.filterNotNull().first()
        scroll.animateScrollTo((top - header).roundToInt().coerceAtLeast(0))
        navigator.sectionIsShown()
    }
    SpacePage(hasTree = true, scroll, space) {
        Hero(space)
        Box(Modifier.onGloballyPositioned { sections[Sections.PROJECTS] = it.positionInParent().y }) { ProjectWall() }
        RisingSection(HomeContent.EXPLORE) { LinkCards() }
        RisingSection(HomeContent.LAB) { LabCard() }
        Box(Modifier.onGloballyPositioned { sections[Sections.TEAM] = it.positionInParent().y }) { TeamSelect() }
        LabPhotos()
        PageFooter()
    }
}
