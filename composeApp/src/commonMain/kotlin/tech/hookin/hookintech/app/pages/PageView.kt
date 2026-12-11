package tech.hookin.hookintech.app.pages

import androidx.compose.runtime.Composable
import tech.hookin.hookintech.app.home.HomePage
import tech.hookin.hookintech.content.Ideas
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Studies
import tech.hookin.hookintech.content.Visions

@Composable
fun PageView(page: Page) = when (page) {
    Page.Home -> HomePage()
    Page.DataSecurity -> DataSecurityPage()
    Page.ExternalProjects -> ExternalProjectsPage()
    Page.FabApp -> FabAppPage()
    Page.Hookbook -> HookbookPage()
    Page.Ideas -> IdeasPage()
    Page.PageOverview -> PageOverviewPage()
    Page.Studies -> StudiesPage()
    Page.Visions -> VisionsPage()
    Page.Knowledge, Page.Politichiv, Page.HookedOnLife, Page.Nature, Page.Energy, Page.Food, Page.Oceans, Page.Space,
    Page.Creativity,
    -> VisionPage(Visions.of(page)!!)
}
