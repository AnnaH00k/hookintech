package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.content.PoliticsContent
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.css

@Composable
fun HookedOnPoliticsPage() = Main({ css("flex flex-col items-center min-h-screen justify-between py-20 bg-[#283150] w-full") }) {
    Welcome()
    Reasons()
    Concept()
    Steps()
}

@Composable
private fun Welcome() = Section({
    css("w-full min-h-[88vh] pb-12 flex flex-col items-center justify-center bg-gradient-to-b from-[#283150] to-[#4e577e]")
}) {
    Div({ css("w-full px-4 md:px-6 text-center") }) {
        Div({ css("space-y-4 w-full") }) {
            H1({ css("text-3xl font-bold tracking-tighter text-white sm:text-4xl md:text-5xl lg:text-6xl/none") }) {
                Text(PoliticsContent.TITLE)
            }
            P({ css("mx-auto max-w-[700px] text-white md:text-xl") }) { Text(PoliticsContent.INTRO) }
            A(href = "#", attrs = {
                css("inline-flex h-10 items-center justify-center rounded-md bg-[#283150] px-8 text-sm font-medium text-white shadow transition-colors hover:bg-[#283150]/90 focus-visible:outline-none focus-visible:ring-1")
            }) { Text(PoliticsContent.JOIN) }
        }
    }
}

@Composable
private fun Reasons() = Section({
    css("w-full flex items-center justify-center bg-gradient-to-b from-[#4e577e] to-[#283150] text-white")
}) {
    Div({ css("container px-4 md:px-6") }) {
        Div({ css("grid gap-8 lg:grid-cols-2") }) {
            Div({ css("flex flex-col items-center justify-center") }) {
                H2({ css("text-3xl font-bold tracking-tighter md:text-4xl lg:text-5xl") }) {
                    Text(PoliticsContent.reasons.title)
                }
                P({ css("mt-4 text-white md:text-xl lg:text-lg") }) { Text(PoliticsContent.reasons.text) }
            }
            Div({ css("grid gap-6 text-white") }) {
                for (problem in PoliticsContent.problems) Div({
                    css("rounded-lg bg-[#4e577e] p-6 shadow-[#283150] shadow-lg")
                }) {
                    H3({ css("text-xl font-bold") }) { Text(problem.title) }
                    P({ css("mt-2") }) { Text(problem.text) }
                }
            }
        }
    }
}

@Composable
private fun Concept() = Div({ css("flex flex-col items-center justify-center text-white") }) {
    Div({ css("max-w-4xl w-full px-4 py-20") }) {
        Div({ css("grid gap-8 md:grid-cols-2 lg:gap-12") }) {
            Div({ css("space-y-4") }) {
                H2({ css("text-4xl font-bold tracking-tight sm:text-5xl") }) { Text(PoliticsContent.concept.title) }
                P({ css("text-lg") }) { Text(PoliticsContent.concept.text) }
            }
            Div({ css("space-y-4") }) {
                H2({ css("text-2xl font-bold") }) { Text(PoliticsContent.FEATURES) }
                Ul({ css("space-y-2") }) {
                    for (feature in PoliticsContent.features) Li({ css("flex items-start gap-2") }) {
                        IconView(Icon.Check, 32)
                        Div {
                            H3({ css("font-bold") }) { Text(feature.title) }
                            P({ css("text-[#a8b1d7]") }) { Text(feature.text) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Steps() = Section({ css("pb-10 md:w-auto md:m-4 w-[90vw] text-white") }) {
    H2({ css("text-3xl font-semibold mb-3") }) { Text(PoliticsContent.implementation.title) }
    P({ css("text-lg mb-5") }) { Text(PoliticsContent.implementation.text) }
    Div({ css("relative pl-4 sm:pl-8") }) {
        Div({ css("absolute top-0 bottom-0 left-2 sm:left-4 w-0.5 bg-[#3b4a6b]") })
        val steps = PoliticsContent.steps
        for (step in steps) StepCard(step, if (step == steps.last()) "sm:pb-10" else "sm:mb-10")
    }
}

@Composable
private fun StepCard(step: Passage, distance: String) = Div({ css("mb-6 relative $distance") }) {
    Div({ css("absolute w-3 h-3 sm:w-4 sm:h-4 rounded-full bg-[#4e577e] left-[-6px] sm:left-[-10px] top-2.5") })
    Div({ css("bg-[#4e577e] p-4 sm:p-5 rounded-lg") }) {
        H3({ css("text-xl sm:text-2xl font-bold mb-2") }) { Text(step.title) }
        P({ css("text-base sm:text-lg") }) { Text(step.text) }
    }
}
