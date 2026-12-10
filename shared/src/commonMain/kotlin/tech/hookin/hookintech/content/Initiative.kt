package tech.hookin.hookintech.content

/** A way to change the world. */
class Initiative(
    val id: String,
    val title: String,
    val description: String,
    val icon: Icon,
    val startingPoints: List<String>,
    val link: Link? = null,
)

object WorldChange {
    const val TITLE = "Change the World for the Better"
    const val INTRO = "Exploring ways to make a positive impact through technology and innovation"
    const val STARTING_POINTS = "Starting points"

    val initiatives = listOf(
        Initiative(
            id = "knowledge",
            title = "Knowledge Access",
            description = "Making education and information freely accessible to everyone, everywhere.",
            icon = Icon.GraduationCap,
            startingPoints = listOf(
                "Open Education Resources",
                "Digital Libraries",
                "Skill-Sharing Platforms",
                "Global Learning Networks",
            ),
        ),
        Initiative(
            id = "politics",
            title = "Scientific Politics",
            description = "Transforming governance through evidence-based decision making and technological innovation.",
            icon = Icon.Scales,
            startingPoints = listOf(
                "Evidence-Based Policy Making",
                "Digital Democracy",
                "Transparent Governance",
                "Scientific Advisory Systems",
            ),
            link = Link("Explore Hooked0nPolitics", Page.HookedOnPolitics),
        ),
        Initiative(
            id = "health",
            title = "Health & Wellbeing",
            description = "Advancing healthcare accessibility and promoting holistic wellness through technology.",
            icon = Icon.Heart,
            startingPoints = listOf(
                "AI-Powered Healthcare",
                "Preventive Medicine",
                "Mental Health Support",
                "Universal Healthcare Access",
            ),
            link = Link("Explore Hooked0nLife", Page.HookedOnLife),
        ),
        Initiative(
            id = "nature-living",
            title = "Natural Integration",
            description = "Creating sustainable living spaces that harmoniously blend with nature and promote independence.",
            icon = Icon.Tree,
            startingPoints = listOf(
                "Eco-Housing Solutions",
                "Self-Sufficient Communities",
                "Urban Farming Integration",
                "Renewable Living Systems",
            ),
        ),
        Initiative(
            id = "energy-revolution",
            title = "Energy Revolution",
            description = "Transforming global energy systems through renewable sources and innovative storage solutions.",
            icon = Icon.Lightning,
            startingPoints = listOf(
                "Solar Infrastructure",
                "Wind Power Networks",
                "Energy Storage Tech",
                "Smart Grid Systems",
            ),
        ),
        Initiative(
            id = "food-innovation",
            title = "Food Innovation",
            description = "Revolutionizing food production and distribution to ensure sustainable, healthy nutrition for all.",
            icon = Icon.Carrot,
            startingPoints = listOf(
                "Vertical Farming",
                "Lab-Grown Proteins",
                "Smart Distribution",
                "Zero Waste Systems",
            ),
        ),
        Initiative(
            id = "ocean-preservation",
            title = "Ocean Preservation",
            description = "Protecting and restoring ocean ecosystems through technology and innovation.",
            icon = Icon.Fish,
            startingPoints = listOf(
                "Plastic Cleanup Tech",
                "Marine Protection",
                "Sustainable Fishing",
                "Coral Restoration",
            ),
        ),
        Initiative(
            id = "space-sustainability",
            title = "Space Sustainability",
            description = "Developing sustainable space exploration and utilizing space technology for Earth's benefit.",
            icon = Icon.Rocket,
            startingPoints = listOf(
                "Debris Cleanup",
                "Green Propulsion",
                "Space Solar Power",
                "Earth Monitoring",
            ),
        ),
    )
}
