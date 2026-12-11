package tech.hookin.hookintech.content

object LifeContent {
    const val DEDICATION = "For Andreas & Gertrud Höök"
    const val MOTTO = "Improving lives, honoring legacies."
    const val INTRO =
        "This vision began with our founder's grandparents, and with the question of how their children would like to grow old. Nothing of it is built yet. This is what we'd like to build."
    const val MODEL = "One home, taken apart"
    const val MODEL_INTRO = "Scroll to lift the roof and look at what makes a home easier to live in."
    const val MODEL_END = "Put back together, it's simply home."
    const val GOALS = "What we are working towards"
    const val ACCESS = "A good home has to be affordable"
    const val ACCESS_INTRO = "The cleverest house helps nobody who can't pay for it. These are ways we'd like to try."

    val goals = listOf(
        "Sustainable buildings that use AI with care",
        "Help with food delivery, healthcare and elder care",
        "A voice assistant against boredom, and for a clear head",
        "Farming and green spaces close to where people live",
        "Bungalows that people with limited mobility run by themselves",
        "A better life in old age, in honor of Andreas and Gertrud Höök",
        "Room for self-care and a sustainable everyday life",
        "Affordable, comfortable living for all",
    )

    /** In the order of the parts of [tech.hookin.hookintech.visions.Models.bungalow]. */
    val features = listOf(
        Passage("Wide Doorways", "Every door lets a wheelchair through, with room to spare for the elbows."),
        Passage("Adjustable Countertops", "The kitchen rises and sinks, so that everyone can cook, standing or sitting."),
        Passage("Accessible Bathrooms", "Grab bars where hands look for them, and space to turn around."),
        Passage("Automated Lighting", "A word is enough, and the way to the kitchen is bright at three in the morning."),
        Passage("Wheelchair-Friendly Flooring", "Smooth and level from the front door to the garden. No step anywhere."),
        Passage("Accessible Outdoor Spaces", "A garden with light, wide paths and a bench where neighbors stop by."),
        Passage("Smart Home Controls", "The house learns what its people like, and keeps quiet about it."),
        Passage("Health Monitoring", "It notices when something is wrong, and calls for help in time."),
        Passage("Virtual Companionship", "Someone to talk to, who remembers the appointment and the name of the actor."),
    )

    class Measures(val title: String, val items: List<String>)

    val measures = listOf(
        Measures(
            "Share the cost",
            listOf(
                "Prices that depend on income",
                "Subsidies and grants from governments and foundations",
                "Low-interest loans for sustainable housing",
                "Partnerships between public and private owners",
            ),
        ),
        Measures(
            "Share the work",
            listOf(
                "Community-supported agriculture for fresh, affordable food",
                "Volunteers and neighbors who look after each other",
                "Crowdfunding for what makes a home accessible",
                "Investors who care about people and the planet",
            ),
        ),
        Measures(
            "Build it well",
            listOf(
                "Universal design, so that nobody is left out",
                "Sustainable energy and efficient plans that save money",
                "Tax credits for sustainable building",
            ),
        ),
    )
}
