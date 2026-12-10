package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.random.Random
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.HookbookContent
import tech.hookin.hookintech.content.HookbookContent.Feature
import tech.hookin.hookintech.content.HookbookContent.FeatureList
import tech.hookin.hookintech.content.HookbookContent.Motion
import tech.hookin.hookintech.web.ui.LineIconView
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

@Composable
fun HookbookPage() = Div({
    css("flex flex-col items-center justify-center min-h-screen p-8 bg-gradient-to-b from-[#1d150a] via-[#120e0b] to-[#1d150a]")
}) {
    Div({ css("max-w-6xl w-full space-y-20") }) {
        Div({ css("text-center space-y-6") }) {
            H1({ css("text-6xl font-serif font-bold text-[#b9afa1] tracking-wide drop-shadow-sm") }) {
                Text(HookbookContent.TITLE)
            }
            H2({ css("text-2xl font-serif text-[#b9afa1] italic") }) { Text(HookbookContent.SUBTITLE) }
            P({ css("text-lg text-[#b9afa1] max-w-2xl mx-auto") }) { Text(HookbookContent.INTRO) }
        }
        Section({ css("grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8") }) {
            for (feature in HookbookContent.features) FeatureCard(feature)
        }
        Library()
    }
}

private const val CARD =
    "bg-[#1d150a]/90 backdrop-blur-sm rounded-2xl shadow-[0_8px_30px_rgb(74,60,49,0.06)] border border-[#4A3C31] p-8 cursor-pointer transition-all hover:scale-105 hover:shadow-[0_18px_38px_rgba(139,115,85,0.35)] hover:border-[#8B7355] hover:bg-gradient-to-r hover:from-[#1d150a] hover:via-[#2d2016] hover:to-[#1d150a]"

private val Motion.classes
    get() = when (this) {
        Motion.GROW -> "duration-500"
        Motion.TILT_LEFT -> "hover:rotate-[-2deg] hover:translate-y-1"
        Motion.TILT_RIGHT -> "duration-700 hover:rotate-1 hover:-translate-y-2"
    }

@Composable
private fun FeatureCard(feature: Feature) = Div({
    css("$CARD ${feature.motion.classes} ${if (feature.isInteractive) "group" else ""}")
}) {
    Div({ css("flex items-center justify-center flex-col text-xl") }) {
        Div({ css("mb-4 text-[#4A3C31] transition-transform duration-300 group-hover:scale-110") }) {
            LineIconView(feature.icon, if (feature.hasSmallIcon) "w-10 h-10" else "w-12 h-12")
        }
        H3({ css("font-serif font-semibold text-[#b9afa1] group-hover:text-[#8B7355] transition-colors duration-300") }) {
            Text(feature.title)
        }
        P({ css("text-sm text-[#b9afa1] mt-2 text-center leading-relaxed transition-colors duration-300 group-hover:text-[#8B7355]") }) {
            Text(feature.description)
        }
    }
}

@Composable
private fun Library() = Section({
    css("relative overflow-hidden bg-gradient-to-br from-[#1d150a] via-[#4A3C31] to-[#1d150a] backdrop-blur-sm rounded-2xl p-10 shadow-[0_8px_30px_rgb(74,60,49,0.06)] border border-[#271d0f]")
}) {
    MagicalBackground()
    Div({ css("relative z-10") }) {
        H2({ css("text-3xl font-serif font-bold text-[#b9afa1] mb-8 text-center drop-shadow-[0_0_8px_rgba(245,240,232,0.2)] tracking-wide") }) {
            Text(HookbookContent.LIBRARY)
        }
        Div({ css("grid grid-cols-1 md:grid-cols-2 gap-10") }) {
            Shelf(HookbookContent.environments, "hover:rotate-1 hover:-translate-y-2")
            Shelf(HookbookContent.interactions, "hover:rotate-[-1deg] hover:translate-y-2")
        }
    }
}

@Composable
private fun Shelf(list: FeatureList, motion: String) = Div({
    css("bg-gradient-to-br from-[#1d150a]/95 to-[#2d2016]/95 backdrop-blur-md p-8 rounded-xl shadow-[0_8px_30px_rgba(0,0,0,0.3)] border border-[#4A3C31]/50 hover:border-[#F5F0E8]/20 transition-all duration-500 hover:shadow-[0_12px_40px_rgba(245,240,232,0.08)] hover:scale-105 cursor-pointer hover:bg-gradient-to-r hover:from-[#1d150a] hover:via-[#2d2016] hover:to-[#1d150a] $motion")
}) {
    H3({ css("text-2xl font-serif font-semibold text-[#b9afa1] mb-6 tracking-wide transition-colors duration-300 hover:text-[#F5F0E8]") }) {
        Text(list.title)
    }
    Ul({ css("space-y-4 text-[#b9afa1]") }) {
        for (item in list.items) Li({ css("flex items-center space-x-3") }) {
            Div({ css("text-[#4A3C31]") }) { LineIconView(list.icon, "w-6 h-6") }
            Span { Text(item) }
        }
    }
}

private const val STARS = 60

/** Stars, rays of light and the shadows of floating books. */
@Composable
private fun MagicalBackground() = Div({
    css("absolute inset-0 overflow-hidden")
    hideFromReaders()
}) {
    val stars = remember { List(STARS) { Star() } }
    for (star in stars) Div({
        css("absolute w-0.5 h-0.5 bg-[#F5F0E8] rounded-full animate-pulse")
        style {
            property("top", "${star.top}%")
            property("left", "${star.left}%")
            property("animation-delay", "${star.delay}s")
            property("opacity", "${star.opacity}")
        }
    })
    listOf(25.0, 100.0 / 3, 50.0).forEachIndexed { index, left ->
        Div({
            css("absolute top-0 w-px h-full bg-gradient-to-b from-transparent via-[#F5F0E8]/8 to-transparent animate-pulse")
            style {
                property("left", "$left%")
                property("animation-delay", "${index * 2}s")
            }
        })
    }
    listOf(8, 12, 16).forEachIndexed { index, top ->
        Div({
            css("absolute w-6 h-8 bg-gradient-to-b from-[#8B7355]/10 to-transparent rounded-sm animate-float opacity-25")
            style {
                property("top", "$top%")
                property("left", "${8 + index * 4}%")
                property("transform", "rotate(${12 - index * 6}deg)")
                property("animation-delay", "${index}s")
            }
        })
    }
}

private class Star {
    val top = Random.nextDouble(100.0)
    val left = Random.nextDouble(100.0)
    val delay = Random.nextDouble(4.0)
    val opacity = Random.nextDouble(0.1, 0.3)
}
