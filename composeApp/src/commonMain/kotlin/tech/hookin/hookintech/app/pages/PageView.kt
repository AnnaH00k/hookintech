package tech.hookin.hookintech.app.pages

import androidx.compose.runtime.Composable
import tech.hookin.hookintech.app.home.HomePage
import tech.hookin.hookintech.content.Ideas
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Studies
import tech.hookin.hookintech.content.WorldChange

@Composable
fun PageView(page: Page) = when (page) {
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
}
