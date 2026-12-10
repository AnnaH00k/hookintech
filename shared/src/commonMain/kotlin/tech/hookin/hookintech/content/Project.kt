package tech.hookin.hookintech.content

/** A website, shown as a silent video. Pictures and videos come from scripts/record-previews.mjs. */
class Preview(
    val name: String,
    val description: String,
    val url: String,
    /** Address shown in the browser frame. */
    val address: String,
    file: String,
) {
    val poster = "videos/$file.webp"
    val webm = "videos/$file.webm"
    val mp4 = "videos/$file.mp4"
}

class Project(
    val id: String,
    val preview: Preview,
    val headline: String = preview.description,
    val story: String = "",
    val facts: List<String> = emptyList(),
    val links: List<Link> = listOf(Link("Visit ${preview.name}", preview.url)),
) {
    val name get() = preview.name
}

object Projects {
    private const val FABAPP_ON_GOOGLE_PLAY = "https://play.google.com/store/apps/details?id=tech.hookin.fabapp"

    private val azubiothek = Project(
        id = "azubiothek",
        preview = Preview(
            name = "Azubiothek",
            description = "Learning apps for 324 apprenticeships",
            url = "https://azubiothek.app",
            address = "azubiothek.app",
            file = "azubiothek",
        ),
        headline = "A library for every apprenticeship.",
        story = "Germany recognises 324 training occupations, from pool attendant to car mechatronics. Azubiothek gives each one its own learning app. They all share one core, so one improvement reaches every app.",
        facts = listOf(
            "324 apps from one Kotlin Multiplatform codebase, for Android and iPhone",
            "FABapp, for pool attendants, is the first with verified content. The others are in progress.",
        ),
        links = listOf(
            Link("Visit azubiothek.app", "https://azubiothek.app"),
            Link("FABapp on Google Play", FABAPP_ON_GOOGLE_PLAY),
        ),
    )

    private val challengor = Project(
        id = "challengor",
        preview = Preview(
            name = "Challengor",
            description = "Challenge app for phone, desktop and web",
            url = "https://challengor.app",
            address = "challengor.app",
            file = "challengor",
        ),
        headline = "Take on a challenge. Stick with it.",
        story = "Big goals get lost between busy days. Challengor breaks them into daily check-ins, streaks, a focus timer and a photo diary, so you can look back and see how far you came.",
        facts = listOf(
            "One codebase for Android, iPhone, desktop and web",
            "Try the real app with demo data. Tick something off, nothing is saved.",
        ),
        links = listOf(
            Link("Visit challengor.app", "https://challengor.app"),
            Link("Try the demo", "https://challengor.app/app/?demo"),
            Link("Google Play", "https://play.google.com/store/apps/details?id=tech.hookin.challengor"),
            Link("App Store", "https://apps.apple.com/app/id6841293252"),
        ),
    )

    private val fabApp = Project(
        id = "fabapp",
        preview = Preview(
            name = "FABapp",
            description = "Learning app for pool attendants",
            url = "https://annah00k.github.io/fabapp-website/",
            address = "annah00k.github.io/fabapp-website",
            file = "fabapp",
        ),
        headline = "Ready for the pool attendant exam.",
        story = "Pool attendants in Germany train for a final exam in four subjects. FABapp has question sets for all of them. Answer in your own words or pick from a list, then check the solution and its sources.",
        facts = listOf(
            "Covers rescue and swimming, pool operations, pool technology, and economics and social studies",
            "Make your own question sets and share them",
        ),
        links = listOf(
            Link("Visit the FABapp website", "https://annah00k.github.io/fabapp-website/"),
            Link("Google Play", FABAPP_ON_GOOGLE_PLAY),
            Link("App Store", "https://apps.apple.com/us/app/fabapp/id6759299495"),
        ),
    )

    private val co2Zone = Project(
        id = "co2-zone",
        preview = Preview(
            name = "CO2 Zone",
            description = "University project demo",
            url = "https://annah00k.github.io/co2-zone/en",
            address = "annah00k.github.io/co2-zone",
            file = "co2-zone",
        ),
    )

    private val countingSite = Project(
        id = "counting-site",
        preview = Preview(
            name = "Counting Site",
            description = "Simple counter for work",
            url = "https://annah00k.github.io/CountingSite/",
            address = "annah00k.github.io/CountingSite",
            file = "counting-site",
        ),
    )

    /** Everything in the carousel of the home page. */
    val all = listOf(azubiothek, challengor, fabApp, co2Zone, countingSite)

    /** Those on the page about external projects. */
    val external = listOf(co2Zone)
}
