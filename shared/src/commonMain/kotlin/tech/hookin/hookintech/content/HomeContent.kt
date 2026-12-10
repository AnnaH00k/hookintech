package tech.hookin.hookintech.content

/** The texts and pictures of the home page that are not about projects or the team. */
object HomeContent {
    class LinkCard(val title: String, val description: String, val target: Target)
    class Experiment(val id: String, val name: String, val description: String, val image: Picture)

    const val START = "See what's growing"
    const val PROJECTS = "Projects"
    const val EXPLORE = "More to explore"
    const val LAB = "From the lab"
    const val TEAM = "Choose your developer"
    const val PHOTOS = "Workplace shenanigans"

    val links = listOf(
        LinkCard("Hookbook", "Writing Tool Idea", Target.To(Page.Hookbook)),
        LinkCard("World Change", "Making a difference", Target.To(Page.WorldChange)),
        LinkCard(
            "Photography",
            "Some of my shots for sale on 500px",
            Target.Outside("https://500px.com/p/annah00k"),
        ),
        LinkCard(
            "Amazon Storefront",
            "My Setup",
            Target.Outside("https://www.amazon.de/shop/hooked0ntech/list/XEYKC4SP7AYA?ref_=cm_sw_r_cp_ud_aipsflist_aipsfhooked0ntech_1ARB010TPA22B9J44HB7"),
        ),
    )

    val vrLibrary = Experiment(
        id = "vr-library",
        name = "VR Library",
        description = "An experiment in Unreal Engine: a reading room you enter with a headset and walk through with your bare hands. Behind a door waits the focus room, a desk where up to six screens show your real Windows desktop live.",
        image = Picture("images/vr/hall.webp", "The library hall seen from the gallery"),
    )

    /** Square photos. */
    val labPhotos = listOf(
        Photo("maddox-laptop", "Maddox, a black and white cat, asleep next to a laptop and a script"),
        Photo("rocko-desk", "Rocko, a black cat, lying on a lap in front of the keyboard"),
        Photo("teddy-play", "Teddy, a tabby cat, on the floor biting the string of a cat toy"),
        Photo("nap", "Anna and Rocko asleep next to a laptop and a pile of textbooks"),
    )
}

/** An image file of the site, and what it shows. */
data class Picture(val path: String, val alt: String)

/** A photo from the lab, small and large. */
class Photo(name: String, val alt: String) {
    val small = Picture("images/lab/$name.webp", alt)
    val large = Picture("images/lab/$name-large.webp", alt)
}
