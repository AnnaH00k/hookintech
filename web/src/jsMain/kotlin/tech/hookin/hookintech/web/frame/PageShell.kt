package tech.hookin.hookintech.web.frame

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.web.scene.SpaceLayer
import tech.hookin.hookintech.web.ui.css

/** The frame of every quiet page: flying cubes, heading, content, footer. */
@Composable
fun PageShell(title: String, intro: String? = null, content: @Composable () -> Unit) =
    Div({ css("relative isolate flex min-h-screen flex-col bg-background text-moss") }) {
        CircuitBackground()
        SpaceLayer()
        Main({ css("relative z-10 mx-auto w-full max-w-6xl flex-1 px-6 pb-24 pt-32 sm:pt-40") }) {
            Header({ css("orb mb-12 sm:mb-16") }) {
                H1({ css("font-display text-4xl font-bold leading-tight text-cream text-balance break-words sm:text-6xl") }) {
                    Text(title)
                }
                if (intro != null) P({ css("mt-5 max-w-[60ch] text-lg leading-relaxed sm:text-xl") }) { Text(intro) }
            }
            content()
        }
        SiteFooter()
    }
