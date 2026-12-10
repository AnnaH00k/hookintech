package tech.hookin.hookintech.content

/** Rename the company here. Web address, store IDs and social handles have their own places. */
object Company {
    class NamePart(val text: String, val isBright: Boolean = false)

    /** The name in parts, for the two-coloured logo text. */
    val nameParts = listOf(
        NamePart("Hook"),
        NamePart("I", isBright = true),
        NamePart("n"),
        NamePart("T", isBright = true),
        NamePart("ech"),
    )
    val name = nameParts.joinToString("") { it.text }

    const val TAGLINE = "Where ideas take root and grow into apps, websites and virtual worlds."
    const val DESCRIPTION = "$TAGLINE Meet Azubiothek, Challengor and the four developers behind them."
    const val EMAIL = "hookintech@gmail.com"
    const val ADDRESS = "https://hookintech.com"
}
