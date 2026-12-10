package tech.hookin.hookintech.content

object FabAppContent {
    /** A picture with the words below it. The website shows it from [image], the app brings it along as [picture]. */
    class Benefit(val image: String, file: String, val alt: String, val text: String) {
        val picture = Picture("images/fabapp/$file.png", alt)
    }

    val menu = listOf("Home", "App Info", "Kontakt", "Events", "Datenschutz")
    val download =
        Link("FABapp Herunterladen", "https://play.google.com/store/apps/details?id=tech.hookin.fabapp")

    const val BENEFITS = "Was zeichnet die FABapp aus?"
    val benefits = listOf(
        Benefit(
            picture("176012209/5abb4b49-6ad2-4f94-946c-6628f3d17065.png"),
            "test",
            "Knowledge test illustration",
            "Ob noch in der Ausbildung, schon fertig ausgebildet oder einfach aus Interesse. Hier kann jeder sein Wissen auffrischen.",
        ),
        Benefit(
            picture("176012206/12999da0-7079-4549-96ff-98fbba55ca1c.png"),
            "growth",
            "Growth illustration",
            "Wähle aus vorgegebenen und Eigenen Fragenkatalogen. Hier kann dein Potenzial sich frei entfalten.",
        ),
        Benefit(
            picture("176012207/50559c2d-72c3-4870-8f4c-64bbdd27e9b4.png"),
            "motivation",
            "Motivation illustration",
            "In der Endübersicht überprüfst du deine Leistungen. Kommentare motivieren dich stets weiter zu lernen. Finde deine Motivation!",
        ),
    )

    const val TITLE = "FABapp"
    val about = listOf(
        "Eine Lern App für alle Fachangestellten für Bäderbetriebe.",
        "Vor allem begleitend zur Ausbildung können Sie sich Ideal mit der App auf die Abschlussprüfung vorbereiten.",
        "Mit Multiple Choice Fragen überprüfen Sie ihr Wissen in den 4 Prüfungsfächern:",
        "1. Retten, Erstversorgen, Schwimmen",
        "2. Badebetrieb",
        "3. Bädertechnik",
        "4. Wirtschafts- und Sozialkunde.",
    )
    const val QUESTIONS = "Gibt es noch Fragen? ich helfe ihnen gerne weiter!"
    val contact = Link("Kontakt", Target.email)

    private fun picture(file: String) =
        "https://storage.e.jimdo.com/cdn-cgi/image/quality=85,fit=scale-down,format=auto,trim=0;0;0;0,width=478,height=640/image/$file"
}
