package tech.hookin.hookintech.app.frame

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.scene.SpaceInput
import tech.hookin.hookintech.app.scene.SpaceLayer
import tech.hookin.hookintech.app.scene.followPointer
import tech.hookin.hookintech.app.ui.LocalOrbs
import tech.hookin.hookintech.app.ui.Orbs
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.drawOrbs
import tech.hookin.hookintech.app.ui.orb

/** A page that scrolls in front of flying cubes. */
@Composable
fun SpacePage(
    hasTree: Boolean = false,
    scroll: ScrollState = rememberScrollState(),
    space: SpaceInput = remember { SpaceInput() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current.density
    val orbs = remember { Orbs() }
    LaunchedEffect(scroll, density) { snapshotFlow { scroll.value }.collect { space.scroll = it / density } }
    Box(Modifier.fillMaxSize().background(Palette.background).followPointer { space.pointer = it }) {
        SpaceLayer(space, hasTree)
        CompositionLocalProvider(LocalOrbs provides orbs) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll).drawOrbs(orbs), content = content)
        }
    }
}

/** The frame of every quiet page: flying cubes, heading, content, footer. */
@Composable
fun PageShell(title: String, intro: String? = null, content: @Composable () -> Unit) {
    val window = LocalWindow.current
    SpacePage {
        Column(
            Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 1152.dp)
                .heightIn(min = window.height)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = headerHeight() + (if (window.isWide) 96.dp else 64.dp), bottom = 96.dp),
        ) {
            Column(Modifier.padding(bottom = if (window.isWide) 64.dp else 48.dp).orb()) {
                Title(title, if (window.isWide) Size.XL6 else Size.XL4)
                if (intro != null) {
                    Words(intro, if (window.isWide) Size.XL else Size.LG, modifier = Modifier.padding(top = 20.dp), isRelaxed = true)
                }
            }
            content()
        }
        PageFooter()
    }
}
