package tech.hookin.hookintech.content

/** The parts of the home page that have an address, such as #projects. */
object Sections {
    const val PROJECTS = "projects"
    const val TEAM = "team"
}

/** The links around every page. */
object Navigation {
    class Contact(val label: String, val target: Target.Outside, val icon: Icon)

    val header = listOf(
        Link("Projects", Target.Section(Sections.PROJECTS)),
        Link("Team", Target.Section(Sections.TEAM)),
        Link("World Change", Page.WorldChange),
    )

    val footer = listOf(
        Link("Team", Target.Section(Sections.TEAM)),
        Link("World Change", Page.WorldChange),
        Link("All pages", Page.PageOverview),
        Link("Datasecurity", Page.DataSecurity),
    )

    val contacts = listOf(
        Contact("Email", Target.email, Icon.Envelope),
        Contact(
            "Instagram",
            Target.Outside("https://www.instagram.com/hookintech/?utm_source=ig_web_button_share_sheet"),
            Icon.Instagram,
        ),
        Contact("GitHub", Target.Outside("https://github.com/AnnaH00k"), Icon.GitHub),
        Contact(
            "LinkedIn",
            Target.Outside("https://www.linkedin.com/in/anna-h%C3%B6%C3%B6k-177931230/"),
            Icon.LinkedIn,
        ),
        Contact("TikTok", Target.Outside("https://www.tiktok.com/@hookintech?_t=ZN-8w3D15JSP14&_r=1"), Icon.TikTok),
        Contact("YouTube", Target.Outside("https://www.youtube.com/@hookintech"), Icon.YouTube),
    )
}
