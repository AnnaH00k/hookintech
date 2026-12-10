package tech.hookin.hookintech.content

class StudyProgram(val title: String, val impact: String, vararg universities: String) {
    val universities = universities.joinToString(" • ")
}

object Studies {
    const val TITLE = "Path to Innovation"
    const val INTRO = "Interdisciplinary Studies for Global Impact"
    const val UNIVERSITIES = "Top Universities:"
    const val BACK = "Back"
    const val CLOSING =
        "Every field of study contributes to human knowledge and progress. The most innovative solutions often emerge at the intersection of different disciplines."

    val programs = listOf(
        StudyProgram(
            "Informatik",
            "Foundation for digital innovation and automation",
            "TU Berlin", "RWTH Aachen", "TU München",
        ),
        StudyProgram(
            "Physik (B.Sc.)",
            "Fundamental research and energy solutions",
            "TU München", "RWTH Aachen", "KIT",
        ),
        StudyProgram(
            "Biotechnologie (B.Sc.)",
            "Biological solutions for global challenges",
            "TU München", "Uni Hohenheim", "RWTH Aachen",
        ),
        StudyProgram(
            "Astronomie/Astrophysik (B.Sc.)",
            "Space exploration and universal understanding",
            "Uni Heidelberg", "LMU München", "Uni Bonn",
        ),
        StudyProgram(
            "Medizinische Informatik (M.Sc.)",
            "Digital healthcare solutions",
            "Uni Heidelberg", "TU Braunschweig", "Uni Lübeck",
        ),
        StudyProgram(
            "Umweltwissenschaften (B.Sc.)",
            "Environmental protection and sustainability",
            "Uni Freiburg", "Uni Göttingen", "TU Dresden",
        ),
        StudyProgram(
            "Artificial Intelligence (M.Sc.)",
            "Advanced AI solutions for societal challenges",
            "KIT", "TU Berlin", "Uni Freiburg",
        ),
        StudyProgram(
            "Biologie (B.Sc.)",
            "Understanding life systems and medical foundations",
            "Uni Heidelberg", "LMU München", "Uni Freiburg",
        ),
        StudyProgram(
            "Quantentechnologie (M.Sc.)",
            "Next-generation computing and sensing",
            "TU München", "RWTH Aachen", "Uni Stuttgart",
        ),
        StudyProgram(
            "Medizin (Staatsexamen)",
            "Direct healthcare and medical innovation",
            "Charité Berlin", "LMU München", "Uni Heidelberg",
        ),
        StudyProgram(
            "Neurowissenschaften (M.Sc.)",
            "Understanding brain function and consciousness",
            "Charité Berlin", "Uni Tübingen", "LMU München",
        ),
    )
}
