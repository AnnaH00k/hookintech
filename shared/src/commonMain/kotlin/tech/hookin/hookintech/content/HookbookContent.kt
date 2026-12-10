package tech.hookin.hookintech.content

object HookbookContent {
    /** How a card moves under the pointer. */
    enum class Motion { GROW, TILT_LEFT, TILT_RIGHT }

    class Feature(
        val title: String,
        val description: String,
        val icon: LineIcon,
        val motion: Motion = Motion.GROW,
        /** Its words light up too. */
        val isInteractive: Boolean = false,
        val hasSmallIcon: Boolean = false,
    )

    class FeatureList(val title: String, val icon: LineIcon, val items: List<String>)

    const val TITLE = "HookBook"
    const val SUBTITLE = "Where Stories Come to Life"
    const val INTRO = "Your creative sanctuary for crafting compelling narratives"
    const val LIBRARY = "Enchanted VR Library"

    val features = listOf(
        Feature("Mind Mapping", "Visualize your story's journey", LineIcon.Layers, Motion.TILT_LEFT, isInteractive = true),
        Feature("Focus Mode", "Distraction-free writing environment", LineIcon.Clock, isInteractive = true),
        Feature("Scientific Checkups", "Ensure your story's accuracy", LineIcon.Layers, Motion.TILT_RIGHT, isInteractive = true),
        Feature("Collaboration", "Write and edit together", LineIcon.Users, isInteractive = true),
        Feature(
            "Creative Prompts",
            "Daily inspiration to spark your imagination and overcome writer's block",
            LineIcon.Star,
            hasSmallIcon = true,
        ),
        Feature(
            "Story Templates",
            "Pre-designed structures to help you craft compelling narratives",
            LineIcon.Template,
            Motion.TILT_LEFT,
            hasSmallIcon = true,
        ),
        Feature("Web Platform", "Access your work from any browser", LineIcon.House),
        Feature("Mobile Apps", "Write on the go with our iOS and Android apps", LineIcon.Phone, Motion.TILT_RIGHT),
    )

    val environments = FeatureList(
        "Magical Reading Environments",
        LineIcon.Building,
        listOf(
            "Ancient castle libraries with floating books",
            "Enchanted forest reading nooks",
            "Underwater reading chambers",
            "Space station observatories",
        ),
    )

    val interactions = FeatureList(
        "Interactive Features",
        LineIcon.Star,
        listOf(
            "Word mapping with magical visualizations",
            "Gesture-based navigation",
            "Dynamic lighting and atmosphere",
            "Multi-user collaborative spaces",
        ),
    )
}
