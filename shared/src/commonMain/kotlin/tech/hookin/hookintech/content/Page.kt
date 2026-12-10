package tech.hookin.hookintech.content

/** Every page of the site. [path] is its address, without a slash. */
enum class Page(
    val path: String,
    val title: String,
    /** What search engines show below the title. */
    val description: String,
    /** Other pages exist, but are not in the overview. */
    val isListed: Boolean = true,
) {
    Home("", "apps, websites and virtual worlds", Company.DESCRIPTION),
    DataSecurity("datasecurity", "Datasecurity", "How ${Company.name} handles personal information."),
    Hookbook(
        "hookbook",
        "Hookbook",
        "HookBook: your creative sanctuary for crafting compelling narratives.",
    ),
    HookedOnLife(
        "hooked0nlife",
        "Hooked0nLife",
        "A vision of sustainable, accessible and affordable living for all, especially as we age.",
    ),
    HookedOnPolitics("hooked0npolitics", "Hooked0nPolitics", "${PoliticsContent.INTRO}."),
    Ideas("ideas", "Meine Ideen", "Ideen für Apps, Webseiten, Videos und Geschichten von ${Company.name}."),
    PageOverview("pageOverview", "All pages", "Every page of ${Company.name} in one list."),
    Studies("studys", "Path to Innovation", "Study programs that help to change the world, and where to find them."),
    WorldChange(
        "worldChange",
        "World Change",
        "Making a positive impact through technology and innovation, from knowledge to oceans and space.",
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

        fun ofPath(path: String): Page? = entries.find { it.path == path.trim('/') }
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
