package tech.hookin.hookintech.content

/** Every page of the site. [path] is its address, without a slash. */
enum class Page(
    val path: String,
    val title: String,
    /** What search engines show below the title. */
    val description: String,
    /** Other pages exist, but are not in the overview. */
    val isListed: Boolean = true,
    /** Addresses it had before. They still lead here. */
    val formerPaths: List<String> = emptyList(),
) {
    Home("", "apps, websites and virtual worlds", Company.DESCRIPTION),
    DataSecurity("datasecurity", "Datasecurity", "How ${Company.name} handles personal information."),
    Hookbook(
        "hookbook",
        "Hookbook",
        "Hookbook: a place to write stories, and to bring worlds to life. Coming up at ${Company.name}.",
    ),
    HookedOnLife(
        "hookedonlife",
        "HookedOnLife",
        "A vision of sustainable, accessible and affordable living for all, especially as we age.",
        formerPaths = listOf("hooked0nlife"),
    ),
    Politichiv(
        "politichiv",
        "Politichiv",
        "${PoliticsContent.INTRO}.",
        formerPaths = listOf("hooked0npolitics"),
    ),
    Knowledge("knowledge", "Knowledge", "A vision of knowledge within everyone's reach."),
    Nature("nature", "Natural Living", "A vision of homes that belong in their landscape."),
    Energy("energy", "Energy", "A vision of power from sun and wind, shared by everyone."),
    Food("food", "Food", "A vision of healthy food, grown close to the people who eat it."),
    Oceans("oceans", "Oceans", "A vision of clean seas and reefs that grow back."),
    Space("space", "Space", "A vision of a clear sky, and of space technology that helps the Earth."),
    Creativity("creativity", "Creativity", "How stories, pictures and play help to make the world better."),
    Ideas("ideas", "Meine Ideen", "Ideen für Apps, Webseiten, Videos und Geschichten von ${Company.name}."),
    PageOverview("pageOverview", "All pages", "Every page of ${Company.name} in one list."),
    Studies("studys", "Path to Innovation", "Study programs that help to change the world, and where to find them."),
    Visions(
        "visions",
        "Visions",
        "Keep what's good, grow what's next: what we strive for, from knowledge to oceans and space.",
        formerPaths = listOf("worldChange"),
    ),
    FabApp(
        "fabapp",
        "FABapp",
        "Die Lern App für alle Fachangestellten für Bäderbetriebe.",
        isListed = false,
    ),
    ExternalProjects(
        "externalProjects",
        "External Projects",
        "Projects of ${Company.name} with a website of their own.",
        isListed = false,
    );

    /** Its name in the page overview. */
    val listName get() = path.ifEmpty { "home" }

    companion object {
        val listed = entries.filter { it.isListed }

        fun ofPath(path: String): Page? = path.trim('/').let { name ->
            entries.find { it.path == name || name in it.formerPaths }
        }
    }
}

/** Where a link leads. */
sealed interface Target {
    data class To(val page: Page) : Target

    /** A part of the home page. */
    data class Section(val id: String) : Target

    /** Another website, or an email address. */
    data class Outside(val address: String) : Target

    companion object {
        val email = Outside("mailto:${Company.EMAIL}")
    }
}

/** A link with its words. */
data class Link(val label: String, val target: Target) {
    constructor(label: String, page: Page) : this(label, Target.To(page))
    constructor(label: String, address: String) : this(label, Target.Outside(address))
}
