package tech.hookin.hookintech.app.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.frame.PageShell
import tech.hookin.hookintech.app.home.SitePreview
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.LinkButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.content.Ideas
import tech.hookin.hookintech.content.Link
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Privacy
import tech.hookin.hookintech.content.Projects
import tech.hookin.hookintech.content.Target

@Composable
fun IdeasPage() = PageShell(Ideas.TITLE) {
    for (idea in Ideas.all) Column(
        Modifier.fillMaxWidth().drawBehind { drawRect(Palette.edge, size = size.copy(height = 1.dp.toPx())) }.padding(vertical = 20.dp),
        Arrangement.spacedBy(4.dp),
    ) {
        val page = idea.page
        Words(
            idea.name,
            Size.LG,
            if (page == null) Palette.cream else Palette.spring,
            if (page == null) Modifier else Modifier.opens(Target.To(page)),
            FontWeight.SemiBold,
        )
        Words(idea.description)
        Words(idea.audience, color = Palette.bark, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun DataSecurityPage() = PageShell(Privacy.TITLE) {
    Column(Modifier.widthIn(max = 640.dp), Arrangement.spacedBy(40.dp)) {
        for (passage in Privacy.passages) Column {
            Title(passage.title, Size.XL2)
            Words(passage.text, Size.LG, modifier = Modifier.padding(top = 12.dp), isRelaxed = true)
        }
        LinkButton(Link(Privacy.CONTACT, Target.email))
    }
}

@Composable
fun PageOverviewPage() = PageShell(PageOverview.title, PageOverview.INTRO) {
    Column(Modifier.drawBehind { drawRect(Palette.edge, size = size.copy(width = 2.dp.toPx())) }.padding(start = 22.dp)) {
        for (page in Page.listed) {
            Words(page.listName, Size.LG, Palette.cream, Modifier.opens(Target.To(page)).padding(vertical = 10.dp))
        }
    }
}

@Composable
fun ExternalProjectsPage() = PageShell(Page.ExternalProjects.title) {
    Grid(Projects.external, if (LocalWindow.current.isWide) 2 else 1, 32.dp) { project ->
        Column {
            SitePreview(project.preview)
            Title(project.name, Size.XL, modifier = Modifier.padding(top = 16.dp))
            Words(project.preview.description)
        }
    }
}
