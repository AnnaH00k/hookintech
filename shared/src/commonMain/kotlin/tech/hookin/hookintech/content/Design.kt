package tech.hookin.hookintech.content

/** A design concept that one of our pages shows, and the words that ask an AI for it. */
class Design(val name: String, val page: Page, val picture: Picture, val description: String, val prompt: String)

object Designs {
    /** Where the showroom is on the page about creativity. */
    const val ID = "showroom"
    const val TITLE = "Know its name, and you can ask for it."
    const val INTRO =
        "“Make it look special” gets you what everybody gets. Design concepts have names. Here is a first taste of Designated Designs: the concepts from these pages, with words to ask an AI for them."
    const val ASK = "Ask for it like this"
    const val SEE = "See it"

    /** Comes before the name of the concept that a page shows. */
    const val SHOWN = "Design concept"

    val all = listOf(
        design(
            "Dither explosion", Page.Space, "space-sustainability",
            "A picture made of dots bursts into dust, or comes together from it.",
            "Draw the globe as dots with an ordered 4 by 4 dither. While I scroll, scatter the dots in all directions.",
        ),
        design(
            "Spiral gallery", Page.Visions, "creativity",
            "Pictures wind around an invisible column that turns as you scroll.",
            "Arrange the cards on a 3D helix. Scrolling turns it, and the card in front faces me.",
        ),
        design(
            "Exploded view", Page.HookedOnLife, "health",
            "A thing comes apart in the air, so that every piece can be seen and explained.",
            "Take the 3D model apart along the vertical axis while I scroll. Highlight one part after the other, with a short text beside it.",
        ),
        design(
            "ASCII animation", Page.Politichiv, "politics",
            "Flickering letters find their places until they form a picture.",
            "Render the photo as ASCII characters. Start with random ones, and let them settle from the middle outwards.",
        ),
        design(
            "Image accordion", Page.Knowledge, "knowledge",
            "Narrow strips of pictures stand side by side. The one you choose opens wide.",
            "Show four photos as vertical strips in a row. The chosen one grows and shows its text, the others make room.",
        ),
        design(
            "3D parallax", Page.Nature, "nature-living",
            "Near things move faster than far ones, so a flat page gets depth.",
            "Build the scene in layers. When I scroll, the front layers part quickly, and the far ones hardly move.",
        ),
        design(
            "Before/after hero", Page.Energy, "energy-revolution",
            "Two pictures lie on top of each other, and a handle moves the border between them.",
            "Make a full-width hero of two photos with a draggable divider. It must work by keyboard too.",
        ),
        design(
            "Liquid distortion", Page.Oceans, "ocean-preservation",
            "The picture behaves like water under your pointer.",
            "Put the photo into a WebGL shader and bend it with ripples that start where the pointer moves.",
        ),
    )

    fun of(page: Page): Design? = all.find { it.page == page }

    // The photos of the pages show well what there is to see.
    private fun design(name: String, page: Page, picture: String, description: String, prompt: String) =
        Design(name, page, Picture("images/visions/$picture.webp", ""), description, prompt)
}
