package tech.hookin.hookintech.content

/** Something that the company strives for, told in three acts. */
class Vision(
    /** Its place on the overview, and the name of its pictures. */
    val id: String,
    val page: Page,
    val name: String,
    val headline: String,
    val summary: String,
    /** What [picture] shows. */
    pictured: String,
    val credit: Credit,
    val preserve: String,
    val enhance: String,
    val explore: String,
    val startingPoints: List<String>,
    val projects: List<VisionProject> = emptyList(),
    val link: Link? = null,
) {
    /** Upright and small. */
    val picture = Picture("images/visions/$id.webp", pictured)

    /** Wide and large. */
    val largePicture = Picture("images/visions/$id-large.webp", pictured)

    /** What to say in each of [Visions.acts]. */
    val acts get() = listOf(preserve, enhance, explore)
}

class VisionProject(val name: String, val description: String, val isToCome: Boolean = true, val link: Link? = null)

/** Who took a photo, and where it is from. */
class Credit(val name: String, val address: String)

/** A picture on the shelf that can be pulled out. */
class Book(val title: String, picture: String, pictured: String, val text: String) {
    val picture = Picture("images/visions/$picture.webp", pictured)
}

object Visions {
    class Act(val name: String, val description: String)

    const val TITLE = "Keep what's good. Grow what's next."
    const val INTRO =
        "The world is full of things worth keeping. These are the places where we'd like to help: protect what works, improve what could work better, and try what nobody has tried yet."
    const val OPEN = "Open this vision"
    const val STARTING_POINTS = "Starting points"
    const val PROJECTS = "Growing here"
    const val ALL_PROJECTS = "Ideas on their way"
    const val ALL_PROJECTS_INTRO = "Visions stay dreams until someone starts. Here is where we start."
    const val TO_COME = "To come"
    const val NEXT = "Next vision"
    const val CREDITS = "Photo credits"

    val acts = listOf(
        Act("Preserve", "what already works."),
        Act("Enhance", "what could work better."),
        Act("Explore", "what nobody has tried yet."),
    )

    val all = listOf(
        Vision(
            id = "knowledge",
            page = Page.Knowledge,
            name = "Knowledge",
            headline = "Let everyone in.",
            summary = "What people have found out over centuries should be within reach of anyone who wants to know.",
            pictured = "A spiral staircase between the tall shelves of an old library",
            credit = unsplash("Gunnar Ridderström", "uqsBwD7mSME"),
            preserve = "Libraries, good teachers, and everyone who shares what they know for free.",
            enhance = "Learning material that is easy to find and fits the person who needs it.",
            explore = "Ideas you can walk around in, and move with your own hands.",
            startingPoints = listOf(
                "Open Education Resources",
                "Digital Libraries",
                "Skill-Sharing Platforms",
                "Global Learning Networks",
            ),
            projects = listOf(
                VisionProject(
                    "Azubiothek",
                    "A library of learning apps, one for every apprenticeship in Germany.",
                    isToCome = false,
                    link = Link("Visit azubiothek.app", "https://azubiothek.app"),
                ),
                VisionProject(
                    "VR/AR Mindmapper",
                    "Spread your thoughts out in the room around you, and sort them by hand.",
                ),
            ),
            link = Link("Find a field of study", Page.Studies),
        ),
        Vision(
            id = "politics",
            page = Page.Politichiv,
            name = "Politichiv",
            headline = "Decisions that show their sources.",
            summary = "An archive for politics: what was decided, why, and what the evidence said.",
            pictured = "The mirrored cone inside the glass dome of the Reichstag building in Berlin",
            credit = unsplash("Christian Lue", "iAXgp5Qs9E8"),
            preserve = "Democracy, and every voice in it.",
            enhance = "Open data, clear reasons, and a view beyond the next election.",
            explore = "What if a party followed the evidence, wherever it leads?",
            startingPoints = listOf(
                "Evidence-Based Policy Making",
                "Digital Democracy",
                "Transparent Governance",
                "Scientific Advisory Systems",
            ),
            projects = listOf(
                VisionProject(
                    "International Rights",
                    "The laws and treaties of different countries, explained for people and companies.",
                ),
            ),
        ),
        Vision(
            id = "health",
            page = Page.HookedOnLife,
            name = "HookedOnLife",
            headline = "A home that grows old with you.",
            summary = "Health, care and a place to live well, for all of us, and at every age.",
            pictured = "The hands of two people, one resting on the other",
            credit = unsplash("Narissa de Villiers", "nh6gux2AW-I"),
            preserve = "Family, neighbors, and the wisdom of the people who raised us.",
            enhance = "Homes without barriers, and care that comes in time.",
            explore = "Buildings that look after the people inside.",
            startingPoints = listOf(
                "AI-Powered Healthcare",
                "Preventive Medicine",
                "Mental Health Support",
                "Universal Healthcare Access",
            ),
            projects = listOf(
                VisionProject(
                    "DocDiary",
                    "Doctors' reports, care plans and appointments in one place, for families and carers.",
                ),
            ),
        ),
        Vision(
            id = "nature-living",
            page = Page.Nature,
            name = "Natural Living",
            headline = "Build with the landscape.",
            summary = "Homes that belong where they stand, and give back some of what they take.",
            pictured = "A small wooden cabin at the foot of tall firs, with clouds in the mountains",
            credit = unsplash("Luca Bravo", "F7w65l7ZuU4"),
            preserve = "Forests, meadows, and the silence in between.",
            enhance = "Towns with more shade, more soil and shorter ways.",
            explore = "Communities that grow, power and repair what they need themselves.",
            startingPoints = listOf(
                "Eco-Housing Solutions",
                "Self-Sufficient Communities",
                "Urban Farming Integration",
                "Renewable Living Systems",
            ),
        ),
        Vision(
            id = "energy-revolution",
            page = Page.Energy,
            name = "Energy",
            headline = "Power that returns every morning.",
            summary = "Sun and wind arrive for free. The task is to catch, keep and share them.",
            pictured = "Wind turbines on a hill at sunset",
            credit = unsplash("Filipe Resmini", "ag9_bCMbxY8"),
            preserve = "Light at the flick of a switch, for everyone who has it.",
            enhance = "Grids that waste less and storage that lasts through the night.",
            explore = "Neighborhoods that are their own power station.",
            startingPoints = listOf(
                "Solar Infrastructure",
                "Wind Power Networks",
                "Energy Storage Tech",
                "Smart Grid Systems",
            ),
        ),
        Vision(
            id = "food-innovation",
            page = Page.Food,
            name = "Food",
            headline = "Fresh from around the corner.",
            summary = "Healthy food for everyone, grown close to the people who eat it.",
            pictured = "Rows of lettuce in a large greenhouse",
            credit = unsplash("wei", "eoj6t-cMtNs"),
            preserve = "Good soil, old varieties, and recipes handed down.",
            enhance = "The way from field to plate: shorter, and with less thrown away.",
            explore = "Fields that stand on top of each other, in the middle of the city.",
            startingPoints = listOf(
                "Vertical Farming",
                "Lab-Grown Proteins",
                "Smart Distribution",
                "Zero Waste Systems",
            ),
        ),
        Vision(
            id = "ocean-preservation",
            page = Page.Oceans,
            name = "Oceans",
            headline = "Look after the blue part.",
            summary = "Most of our planet is water. It deserves more than what we throw into it.",
            pictured = "Fish between coral reefs in clear blue water",
            credit = unsplash("Francesco Ungaro", "_gAGmdWmqFI"),
            preserve = "Reefs, currents, and everything that lives in them.",
            enhance = "Fishing that leaves enough, and rivers that arrive clean.",
            explore = "Machines that tidy up quietly, and reefs that grow back.",
            startingPoints = listOf(
                "Plastic Cleanup Tech",
                "Marine Protection",
                "Sustainable Fishing",
                "Coral Restoration",
            ),
        ),
        Vision(
            id = "space-sustainability",
            page = Page.Space,
            name = "Space",
            headline = "Leave the sky clear.",
            summary = "From up there we see best what is worth protecting down here.",
            pictured = "The thin blue line of Earth's atmosphere at sunrise, seen from orbit",
            credit = Credit("NASA", "https://images.nasa.gov/details/iss071e439624"),
            preserve = "A night sky full of stars, and the only planet we know with tea.",
            enhance = "Satellites that warn of storms, fires and drought earlier.",
            explore = "Ways to collect the debris, and to fly without leaving more.",
            startingPoints = listOf(
                "Debris Cleanup",
                "Green Propulsion",
                "Space Solar Power",
                "Earth Monitoring",
            ),
        ),
        Vision(
            id = "creativity",
            page = Page.Creativity,
            name = "Creativity",
            headline = "Every change was imagined first.",
            summary = "Stories, pictures and play show us a future before it exists. That makes them a good place to start.",
            pictured = "A blank notebook next to brushes and a box of watercolors",
            credit = unsplash("Tim Arterbury", "VkwRmha1_tI"),
            preserve = "Books, songs and drawings that still move us long after they were made.",
            enhance = "Tools that get out of the way, so the idea can come out.",
            explore = "Stories with heroines we haven't met yet.",
            startingPoints = listOf("Storytelling", "Animation", "Design Concepts", "Virtual Worlds"),
            projects = listOf(
                VisionProject(
                    "Hookbook",
                    "A writing app that keeps your story, your research and your courage together.",
                    link = Link("Open Hookbook", Page.Hookbook),
                ),
                VisionProject(
                    "Strong Female Animation Series",
                    "An animated series about clever women, for girls who are about to become some.",
                ),
                VisionProject(
                    "Designated Designs",
                    "Ready-made packages for Kotlin Multiplatform, and a showroom of design concepts, so you know what to ask an AI for.",
                ),
            ),
        ),
    )

    /** The photos of the overview and the pages. */
    val credits = all.map { it.name to it.credit } + listOf(
        "The globe" to Credit("NASA", "https://images.nasa.gov/details/GSFC_20171208_Archive_e001788"),
        "The power plant" to unsplash("Tim van der Kuip", "ELbnYDoxido"),
        "The open book" to unsplash("Aaron Burden", "Wc54olvG9lk"),
        "The potters" to unsplash("Vitaly Gariev", "Et_IqYSNv2A"),
        "Europe at night" to Credit("NASA", "https://images.nasa.gov/details/GSFC_20171208_Archive_e001591"),
        "Hookbook's castle" to unsplash("Cederic Vandenberghe", "21DP3hytVHw"),
    )

    /** The books on the shelf of the page about knowledge: the starting points, in their order. */
    val shelf = listOf(
        Book("Open Education Resources", "shelf-open", "An open book in a ray of light", "Good lessons that anyone may use, change and pass on."),
        Book("Digital Libraries", "shelf-libraries", "A spiral staircase between the tall shelves of an old library", "Whole libraries, open at midnight, on a phone with a cracked screen."),
        Book("Skill-Sharing Platforms", "shelf-skills", "Two pairs of hands shaping a bowl on a potter's wheel", "Someone near you can do it. They only need to know that you want to learn it."),
        Book("Global Learning Networks", "shelf-network", "The lights of Europe and Africa at night, seen from space", "Classrooms that reach across borders, time zones and languages."),
    )

    /** In the order of the parts of [tech.hookin.hookintech.visions.Models.farm]. */
    val farm = listOf(
        Passage("The roof catches the sun", "Solar panels on top run the lamps and pumps below."),
        Passage("Light for every floor", "Lamps give the plants the colors they need, in any weather and at any time of the year."),
        Passage("Leaves in layers", "Salad and herbs grow on top of each other, so a small plot feeds a street."),
        Passage("Water goes in circles", "What the roots don't drink flows back, and starts again."),
        Passage("The market downstairs", "Harvested in the morning, sold at noon. The longest way is the stairs."),
    )
    const val FARM = "A field, stacked"
    const val FARM_INTRO = "This is how we imagine a farm in the middle of the city. Scroll to lift it apart."

    const val FARM_END = "And tonight, it's dinner."

    /** What the two pictures of the energy page show. They are not the same place. */
    const val ENERGY_BEFORE = "Coal, in the Netherlands"
    const val ENERGY_AFTER = "Wind, on a hill at sunset"
    const val ENERGY_SLIDER = "From coal to wind"
    val coal = Picture("images/visions/coal-large.webp", "A coal power plant under dark clouds, with a wind turbine in front of it")

    fun of(page: Page): Vision? = all.find { it.page == page }

    fun after(vision: Vision): Vision = all[(all.indexOf(vision) + 1) % all.size]

    private fun unsplash(name: String, photo: String) = Credit("$name, Unsplash", "https://unsplash.com/photos/$photo")
}
