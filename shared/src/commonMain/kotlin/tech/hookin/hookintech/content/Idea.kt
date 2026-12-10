package tech.hookin.hookintech.content

class Idea(val name: String, val description: String, val audience: String, val page: Page? = null)

object Ideas {
    const val TITLE = "Meine Ideen"
    val columns = listOf("App Name", "Beschreibung", "Zielgruppe")

    val all = listOf(
        Idea(
            "FABapp",
            "Lern app für Fachangestellte für Bäderbetriebe",
            "Azubis, Meister, Ausbilder",
            Page.FabApp,
        ),
        Idea(
            "Studyvation",
            "Plattform zum Teilen von Lernmaterialien, AusbildungsHelfer, Studiumsbegleiter (Fortsetzung der FabApp), Webseite und App für effektives Lernen mit Studienorganisation, Statistiken und virtuellen Lernräumen",
            "Lernende aller Altersgruppen",
        ),
        Idea(
            "International Rights / Legal Framework",
            "A space to make sense of all the international rights, laws and treaties. Using AI to help people and companies navigate legal rights, norms, and definitions. Rights vary across countries, making it hard for global businesses to comply. https://www.legal-atlas.com/mapping-the-law.html",
            "Einzelpersonen & Unternehmen",
        ),
        Idea(
            "Hookbook",
            "Schreib-App mit Statistik, Zielsetzung, Recherche-Organisation, To-Do-Liste und KI-Optimierung",
            "Autoren",
        ),
        Idea("DesignatedDesigns", "Webseite mit Designvorlagen für CSS Frameworks", "Webdesigner"),
        Idea(
            "SphereMarketer",
            "Marketing-Automatisierungstool für Social Media Plattformen",
            "Social Media Manager und Marketer",
        ),
        Idea(
            "MediMemo/ DocDiary",
            "Pflege-App für Arztberichte, Pläne, Termine und mehr",
            "Pflegekräfte und Angehörige",
        ),
        Idea(
            "VR/AR Mind Mapper",
            "Interaktive Lernumgebung mit VR/AR und Mind Mapping per Handtracking",
            "Schüler und Studenten",
        ),
        Idea(
            "Zukunftsblick",
            "Sachbuch/ geschichte über Politik, Motivation und Vertrauen in Wissenschaft und Logik",
            "Allgemein",
        ),
        Idea(
            "Strong female Animation Series",
            "Animationsserie über intelligente Frauen",
            "Allgemein (mit Fokus auf junge Mädchen)",
        ),
        Idea(
            "Video: 100h of making games",
            "How to make games from normal to vr games",
            "developers and people interested in making games",
        ),
        Idea(
            "Video: 100h of making music",
            "How to make music that you really like and how to sell it",
            "People interested in making money & music",
        ),
        Idea(
            "Videos on development",
            "How to add a backend to your website, Website & App in one with Nextjs",
            "developers",
        ),
    )
}
