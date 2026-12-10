package tech.hookin.hookintech.content

/** Every page of the site. [path] is its address, without a slash. */
enum class Page(
    val path: String,
    val title: String,
    /** Other pages exist, but are not in the overview. */
    val isListed: Boolean = true,
) {
    Home("", "apps, websites and virtual worlds"),
    DataSecurity("datasecurity", "Datasecurity"),
    Hookbook("hookbook", "Hookbook"),
    HookedOnLife("hooked0nlife", "Hooked0nLife"),
    HookedOnPolitics("hooked0npolitics", "Hooked0nPolitics"),
    Ideas("ideas", "Meine Ideen"),
    PageOverview("pageOverview", "All pages"),
    Studies("studys", "Path to Innovation"),
    WorldChange("worldChange", "World Change"),
    FabApp("fabapp", "FABapp", isListed = false),
    ExternalProjects("externalProjects", "External Projects", isListed = false);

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
