package tech.hookin.hookintech

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import tech.hookin.hookintech.content.Designs
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Project
import tech.hookin.hookintech.content.Projects
import tech.hookin.hookintech.content.Team
import tech.hookin.hookintech.content.Visions

class ContentTest {
    @Test
    fun theOverviewCountsEveryListedPage() = assertEquals("Overview of all 16 Pages", PageOverview.title)

    @Test
    fun findsPagesByTheirAddress() {
        for (page in Page.entries) assertEquals(page, Page.ofPath("/${page.path}"))
        assertNull(Page.ofPath("/hooked0nstudys"))
    }

    @Test
    fun noTwoPlacesShareAnAddress() {
        val ids = Projects.all.map(Project::id) + Team.developers.map { it.id } + Visions.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val paths = Page.entries.flatMap { it.formerPaths + it.path }
        assertEquals(paths.size, paths.toSet().size)
    }

    @Test
    fun formerAddressesStillLeadSomewhere() {
        assertEquals(Page.Visions, Page.ofPath("/worldChange"))
        assertEquals(Page.HookedOnLife, Page.ofPath("/hooked0nlife"))
        assertEquals(Page.Politichiv, Page.ofPath("/hooked0npolitics"))
    }

    @Test
    fun everyVisionHasAPageOfItsOwn() {
        assertEquals(Visions.all.size, Visions.all.map { it.page }.toSet().size)
        for (vision in Visions.all) assertTrue(vision.acts.all { it.isNotBlank() } && vision.startingPoints.size == 4)
    }

    @Test
    fun everyDesignIsShownOnAPage() {
        assertEquals(8, Designs.all.size)
        assertTrue(Designs.all.all { Designs.of(it.page) == it })
    }

    @Test
    fun otherIdeasStayOnTheirPage() {
        val words = Visions.all.joinToString { vision ->
            listOf(vision.name, vision.summary, vision.explore, vision.projects.joinToString { it.name + it.description }).joinToString()
        }
        val promised = Visions.all.flatMap { it.projects }.map { it.name }.toSet()
        val expected = setOf(
            "Azubiothek", "VR/AR Mindmapper", "International Rights", "DocDiary", "Hookbook",
            "Strong Female Animation Series", "Designated Designs",
        )
        assertEquals(expected, promised)
        assertTrue("Studyvation" !in words)
    }

    @Test
    fun everyPageDescribesItself() = assertTrue(Page.entries.all { it.title.isNotBlank() && it.description.isNotBlank() })
}
