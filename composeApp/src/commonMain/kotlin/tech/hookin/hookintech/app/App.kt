package tech.hookin.hookintech.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import tech.hookin.hookintech.app.frame.BackButton
import tech.hookin.hookintech.app.frame.BackHeader
import tech.hookin.hookintech.app.frame.SiteHeader
import tech.hookin.hookintech.app.frame.StatusBarShade
import tech.hookin.hookintech.app.pages.PageView
import tech.hookin.hookintech.content.Page

private const val FADE_MILLIS = 200

@Composable
fun App() {
    val controller = rememberNavController()
    val browser = LocalUriHandler.current
    // A device may have no app for an address, such as one for mails.
    val navigator = remember { Navigator(controller) { runCatching { browser.openUri(it) } } }
    BoxWithConstraints(Modifier.fillMaxSize().background(Palette.background)) {
        CompositionLocalProvider(
            LocalWindow provides Window(maxWidth, maxHeight),
            LocalNavigator provides navigator,
            LocalStillness provides prefersStillness(),
        ) {
            NavHost(
                controller,
                startDestination = Page.Home.name,
                enterTransition = { fadeIn(tween(FADE_MILLIS)) },
                exitTransition = { fadeOut(tween(FADE_MILLIS)) },
            ) {
                for (page in Page.entries) composable(page.name) { PageView(page) }
            }
            val entry by controller.currentBackStackEntryAsState()
            Top(Page.entries.find { it.name == entry?.destination?.route } ?: Page.Home)
        }
    }
}

/** What stays at the top of a page while the rest scrolls. */
@Composable
private fun Top(page: Page) {
    if (page in brightPages) StatusBarShade()
    when (page) {
        Page.Hookbook, Page.FabApp -> BackButton()
        Page.HookedOnLife -> BackHeader(Color(0xFFC4B8AC), Color(0xFF7E674E))
        Page.HookedOnPolitics -> BackHeader(Color.White, Color(0xFF4E577E))
        else -> SiteHeader(page)
    }
}

private val brightPages = setOf(Page.FabApp, Page.HookedOnLife)
