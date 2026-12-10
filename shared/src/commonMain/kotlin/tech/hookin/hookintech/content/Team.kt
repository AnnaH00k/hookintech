package tech.hookin.hookintech.content

import tech.hookin.hookintech.roster.PortraitStyle

/** [value] goes from 0 to 10, or further to go past the end of the bar. */
class Stat(val label: String, val value: Int) {
    companion object {
        const val FULL = 10
    }
}

class SpecialMove(val name: String, val description: String = "")

class Developer(
    val id: String,
    val name: String,
    val role: String,
    val line: String,
    val alt: String,
    val move: SpecialMove,
    val stats: List<Stat>,
    /** What else is known about them. Without it, the tech stack is shown. */
    val record: List<String> = emptyList(),
    val style: PortraitStyle = PortraitStyle(),
) {
    val portrait = "images/points/$id.png"

    /** Bright parts of this picture are near. */
    val depth = "images/points/$id-depth.png"
}

class Skill(val title: String, val details: List<String>)

object Team {
    val developers = listOf(
        Developer(
            id = "anna",
            name = "Anna Höök",
            role = "Lead Developer",
            line = "Builds apps, websites and virtual worlds. Fuelled by cheese and mate.",
            alt = "Portrait of Anna Höök made of particles",
            move = SpecialMove("Sleeps Anywhere, Any Time"),
            stats = listOf(Stat("Power napping", 10), Stat("Cheese intake", 11), Stat("Waking up", 1)),
        ),
        Developer(
            id = "maddox",
            name = "Maddox",
            role = "Senior Developer",
            line = "Professor and mentor.",
            alt = "Portrait of Maddox, a black and white cat looking past you, made of particles",
            move = SpecialMove(
                "Analysing Walls",
                "Unlocks the secrets of the universe by staring at the cellar wall. Will not say what they are.",
            ),
            stats = listOf(Stat("Cellar wall reviews", 10), Stat("Mentoring", 10), Stat("Faithfulness", 10)),
            record = listOf(
                "Gets the most steps in by walking in and out of doors.",
                "Will play cards with you.",
                "Faithful ghost companion. Never misses a late shift.",
            ),
            style = PortraitStyle(isFine = true),
        ),
        Developer(
            id = "rocko",
            name = "Rocko",
            role = "Release Manager",
            line = "Always on time. With Rocko around, sleeping past 8 am is impossible.",
            alt = "Portrait of Rocko, a black cat in the middle of a yawn, made of particles",
            move = SpecialMove("The Yawn", "Will do anything if food is involved."),
            stats = listOf(Stat("Calm", 10), Stat("Volume", 9), Stat("Punctuality", 10)),
            record = listOf(
                "Wakes the whole team before 8 am. No exceptions.",
                "Keeps the release calendar warm by lying on it.",
                "Don't leave your snacks lying around. Rocko might eat them all.",
            ),
            style = PortraitStyle(isDark = true),
        ),
        Developer(
            id = "teddy",
            name = "Teddy",
            role = "Head of Ergonomics",
            line = "Eats stinky bugs for breakfast.",
            alt = "Portrait of Teddy, a tabby cat slouching like a person on a sofa, made of particles",
            move = SpecialMove("The Slouch", "Sits down like a person. Nobody gets that seat back today."),
            stats = listOf(Stat("Comfort", 10), Stat("Cable management", 1), Stat("Posture", 0)),
            record = listOf(
                "Fixes stinky bugs by eating them for breakfast.",
                "Sits on others during 3 am coding sessions.",
                "Found the charging cable and kept it.",
            ),
            style = PortraitStyle(isDark = true),
        ),
    )

    val skills = listOf(
        Skill("Native app development", listOf("Kotlin Multiplatform, Java, Swift")),
        Skill("Web development", listOf("HTML, CSS, TypeScript", "React, Next.js, Tailwind CSS")),
        Skill("Media creation", listOf("Canva, Adobe, Figma, Da Vinci Resolve")),
        Skill("VR development", listOf("Unreal Engine 5 with C++", "Hand tracking, Meta Quest 2")),
    )
}
