package tech.hookin.hookintech

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Project
import tech.hookin.hookintech.content.Projects
import tech.hookin.hookintech.content.Team
import tech.hookin.hookintech.content.WorldChange

class ContentTest {
    @Test
    fun theOverviewCountsEveryListedPage() = assertEquals("Overview of all 9 Pages", PageOverview.title)

    @Test
    fun findsPagesByTheirAddress() {
        for (page in Page.entries) assertEquals(page, Page.ofPath("/${page.path}"))
        assertNull(Page.ofPath("/hooked0nstudys"))
    }

    @Test
    fun noTwoPlacesShareAnAddress() {
        val ids = Projects.all.map(Project::id) + Team.developers.map { it.id } + WorldChange.initiatives.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(Page.entries.size, Page.entries.map { it.path }.toSet().size)
    }

    @Test
    fun everyPageDescribesItself() = assertTrue(Page.entries.all { it.title.isNotBlank() && it.description.isNotBlank() })
}
