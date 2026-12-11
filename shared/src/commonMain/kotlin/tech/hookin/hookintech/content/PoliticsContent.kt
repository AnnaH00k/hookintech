package tech.hookin.hookintech.content

object PoliticsContent {
    const val INTRO = "A thought experiment: a political party based on scientific principles"
    const val JOIN = "Join the thought experiment"
    const val JOIN_INTRO = "What would your party look into first? Write to us, we'd like to know."

    /** A drawer of the archive, full of files. */
    class Drawer(val title: String, val text: String, val files: List<Passage>)

    val drawers = listOf(
        Drawer(
            "Why politics needs an archive",
            "Politicians often have to decide on hard questions without the evidence at hand. And afterwards, it's hard to find out why they decided as they did.",
            listOf(
                Passage(
                    "Slow systems",
                    "Delays, outdated habits and slow change hold many governments back. Scientific methods could help to find out what works, and drop what doesn't.",
                ),
                Passage(
                    "Corruption and accountability",
                    "Where every decision comes with its reasons and sources, it's harder to hide the wrong ones.",
                ),
                Passage(
                    "Short-term thinking",
                    "Elections come every few years. The big questions take decades. An archive remembers longer than a term of office.",
                ),
            ),
        ),
        Drawer(
            "How such a party could work",
            "This is a thought experiment. It asks what would change if a party followed scientific principles in everything it does.",
            listOf(
                Passage("Evidence first", "Research and data come before opinion, and everyone can read them."),
                Passage("Technology that serves", "Digital tools make government and public services easier to use."),
                Passage("Open doors", "Every step of a decision is public, from the first draft to the vote."),
                Passage("The long view", "Sustainable answers win over quick ones."),
                Passage("Every voice", "People of all kinds take part, not only the loudest."),
            ),
        ),
    )

    const val STEPS = "Five steps to get there"

    val steps = listOf(
        Passage("Form a scientific council", "Experts from many fields give advice on the questions that matter most."),
        Passage("Educate leaders", "Everyone who leads knows the foundations of science and technology."),
        Passage("Open public platforms", "Data is shared where everyone can see it, question it and add to it."),
        Passage("Write lasting policies", "Frameworks for the long term, built on what science knows."),
        Passage("Work together", "Public offices and companies solve problems side by side."),
    )
}
