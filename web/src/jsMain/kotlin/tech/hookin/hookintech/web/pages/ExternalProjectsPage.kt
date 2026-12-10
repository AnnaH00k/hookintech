package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Projects
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.home.SitePreview
import tech.hookin.hookintech.web.ui.css

/** Smaller projects, two in a row. */
@Composable
fun ExternalProjectsPage() = PageShell(Page.ExternalProjects.title) {
    Ul({ css("grid gap-x-8 gap-y-10 sm:grid-cols-2") }) {
        for (preview in Projects.external.map { it.preview }) Li {
            SitePreview(preview)
            H3({ css("mt-4 text-xl font-semibold text-cream") }) { Text(preview.name) }
            P({ css("text-moss") }) { Text(preview.description) }
        }
    }
}
