package tech.hookin.hookintech.content

object HookbookContent {
    const val TITLE = "Hookbook"
    const val SUBTITLE = "Where stories come to life"
    const val INTRO = "Every world starts as letters on an empty page. We're making a place to write them down."
    val status = "Coming up at ${Company.name}"

    const val DRAFT_TITLE = "First drafts are allowed to be bad."
    const val DRAFT_INTRO = "Pull the handle from the rough draft to the finished page. Hookbook is for all the evenings in between."
    const val DRAFT = "First draft"
    const val FINISHED = "Last draft"
    const val ROUGH =
        "It was very dark and foggy and Elin was scared, but she went to the castle anyway because she had to. The door was open (why??). She went in."
    const val POLISHED =
        "Fog had swallowed the road. Elin counted her steps aloud, so that at least one voice was with her. At four hundred and twelve, the castle breathed out, and its door swung open."

    const val CHAPTERS_TITLE = "One story, eight chapters"
    const val CHAPTERS_INTRO = "This is what we have in mind. Take a chapter from the shelf."

    const val LIBRARY = "And one day, a library to walk into"
    const val LIBRARY_INTRO = "Put on a headset and read in an old castle, in a forest, under water or in orbit."

    val world = Picture("images/visions/story-large.webp", "A castle in the fog, at the end of a stone path")

    val end = Link("Why creativity changes things", Page.Creativity)

    /** The features, as chapters. */
    val chapters = listOf(
        Passage("Mind Mapping", "See your story's journey from above, before you get lost in the middle."),
        Passage("Focus Mode", "Only you and the page. Everything else waits outside."),
        Passage("Scientific Checkups", "Could she really survive that fall? Find out before your readers do."),
        Passage("Collaboration", "Write with friends, in the same story and at the same time."),
        Passage("Creative Prompts", "A small push every day, against writer's block."),
        Passage("Story Templates", "Proven structures to lean on, and to break on purpose."),
        Passage("On the Web", "Your story opens in any browser."),
        Passage("In Your Pocket", "Catch the idea on the bus, with an app for iPhone and Android."),
    )
}
