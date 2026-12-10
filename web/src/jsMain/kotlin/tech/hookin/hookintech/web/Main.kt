package tech.hookin.hookintech.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.web.consent.Consent
import tech.hookin.hookintech.web.consent.ConsentBanner
import tech.hookin.hookintech.web.frame.BackHeader
import tech.hookin.hookintech.web.frame.SiteHeader
import tech.hookin.hookintech.web.home.HomePage
import tech.hookin.hookintech.web.pages.DataSecurityPage
import tech.hookin.hookintech.web.pages.ExternalProjectsPage
import tech.hookin.hookintech.web.pages.FabAppPage
import tech.hookin.hookintech.web.pages.HookbookPage
import tech.hookin.hookintech.web.pages.HookedOnLifePage
import tech.hookin.hookintech.web.pages.HookedOnPoliticsPage
import tech.hookin.hookintech.web.pages.IdeasPage
import tech.hookin.hookintech.web.pages.NotFoundPage
import tech.hookin.hookintech.web.pages.PageOverviewPage
import tech.hookin.hookintech.web.pages.StudiesPage
import tech.hookin.hookintech.web.pages.WorldChangePage

fun main() {
    Router.start()
    Consent.start()
    replaceFinishedPage { renderComposable(it) { Site() } }
    if (isPrerendering) Head.listPages()
}

/** The finished page from the build makes room for the living one, without a visible change. */
private fun replaceFinishedPage(render: (HTMLElement) -> Unit) {
    val root = document.getElementById("root") as HTMLElement
    val scroll = window.scrollY
    val age = runningAnimations().maxOfOrNull { (it.currentTime as? Double) ?: 0.0 }
    root.innerHTML = ""
    render(root)
    window.scrollTo(0.0, scroll)
    // What was moving in already goes on, rather than starting over.
    if (age != null) runningAnimations().forEach { it.currentTime = age }
    Router.showSection()
}

private fun runningAnimations(): Array<dynamic> = document.asDynamic().getAnimations().unsafeCast<Array<dynamic>>()

@Composable
private fun Site() {
    val page = Router.page
    LaunchedEffect(page) {
        Head.describe(page)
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
    Page.DataSecurity -> DataSecurityPage()
    Page.ExternalProjects -> ExternalProjectsPage()
    Page.FabApp -> FabAppPage()
    Page.Hookbook -> HookbookPage()
    Page.HookedOnLife -> HookedOnLifePage()
    Page.HookedOnPolitics -> HookedOnPoliticsPage()
    Page.Ideas -> IdeasPage()
    Page.PageOverview -> PageOverviewPage()
    Page.Studies -> StudiesPage()
    Page.WorldChange -> WorldChangePage()
    null -> NotFoundPage()
}
