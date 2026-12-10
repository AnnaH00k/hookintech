package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Photo
import tech.hookin.hookintech.web.ui.Dialog
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.closeModal
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.showModal

/** A row of small photos. A click shows one of them large. */
@Composable
fun LabPhotos() {
    var dialog by remember { mutableStateOf<HTMLElement?>(null) }
    var opened by remember { mutableStateOf<Photo?>(null) }

    Section({ css("px-6 py-16") }) {
        H2({ css("orb mx-auto w-fit text-center font-display text-2xl font-bold text-cream sm:text-3xl") }) {
            Text(HomeContent.PHOTOS)
        }
        Ul({ css("mx-auto mt-6 grid max-w-xs grid-cols-2 gap-3 sm:max-w-2xl sm:grid-cols-4") }) {
            for (photo in HomeContent.labPhotos) Li {
                Button({
                    attr("type", "button")
                    aria("haspopup", "dialog")
                    css("block w-full cursor-zoom-in rounded-lg brightness-[.85] transition-[filter] hover:brightness-100 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cream")
                    onClick {
                        opened = photo
                        dialog?.showModal()
                    }
                }) { PictureView(photo.small, 560, 560, "aspect-square w-full rounded-lg object-cover") }
            }
        }
        // A click anywhere closes it, as does the Escape key.
        Dialog({
            opened?.let { aria("label", it.alt) }
            css("m-auto w-[min(92vw,88svh,1000px)] max-w-none cursor-zoom-out overflow-hidden rounded-xl bg-transparent p-0 backdrop:bg-background/90")
            ref {
                dialog = it
                onDispose { dialog = null }
            }
            addEventListener("click") { dialog?.closeModal() }
        }) {
            opened?.let {
                key(it) { PictureView(it.large, 1200, 1200, "aspect-square w-full", isUrgent = true) }
            }
            Button({
                attr("type", "button")
                aria("label", "Close")
                css("absolute right-3 top-3 grid h-11 w-11 place-items-center rounded-full bg-background/80 text-cream transition-colors hover:bg-background focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream")
            }) { IconView(Icon.Close, 22) }
        }
    }
}
