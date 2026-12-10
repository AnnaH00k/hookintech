package tech.hookin.hookintech.app

import androidx.compose.ui.graphics.Color

object Palette {
    val background = Color(0xFF0A1109)
    val raised = Color(0xFF1A2310)
    val panel = Color(0xFF141D0D)
    val edge = Color(0xFF2F3D1C)
    val greeny = Color(0xFF7C9838)
    val bark = Color(0xFF8E967E)
    val cream = Color(0xFFD7E0C5)
    val moss = Color(0xFFB5BFA0)
    val spring = Color(0xFFA9C25F)
    val shimmer = Color(0xFF90EE90)

    /** For OpenGL. */
    val ground = with(background) { floatArrayOf(red, green, blue, alpha) }
}
