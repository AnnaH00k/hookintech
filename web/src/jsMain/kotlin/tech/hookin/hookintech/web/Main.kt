package tech.hookin.hookintech.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import kotlinx.browser.document
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.web.consent.Consent
import tech.hookin.hookintech.web.consent.ConsentBanner
import tech.hookin.hookintech.web.frame.BackHeader
import tech.hookin.hookintech.web.frame.SiteHeader
import tech.hookin.hookintech.web.home.HomePage
import tech.hookin.hookintech.web.pages.NotFoundPage

fun main() {
    Router.start()
    Consent.start()
    val root = document.getElementById("root") as HTMLElement
    // What stands there is the finished page for search engines. It makes room for the living one.
    root.innerHTML = ""
    renderComposable(root) { Site() }
    Router.showSection()
}

@Composable
private fun Site() {
    val page = Router.page
    LaunchedEffect(page) {
        Router.showTitle()
        Router.showSection()
    }
    if (!isPrerendering) ConsentBanner()
    Top(page)
    key(page) { Content(page) }
}

@Composable
private fun Top(page: Page?) = when (page) {
    Page.Hookbook, Page.FabApp -> Unit
    Page.HookedOnLife -> BackHeader("sm:fixed absolute", "text-[#C4B8AC] bg-[#7E674E]")
    Page.HookedOnPolitics -> BackHeader("absolute", "text-white bg-[#4e577e]")
    else -> SiteHeader()
}

@Composable
private fun Content(page: Page?) = when (page) {
    Page.Home -> HomePage()
    else -> NotFoundPage()
}
