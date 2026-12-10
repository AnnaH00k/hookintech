package tech.hookin.hookintech.web.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.AttrsScope
import org.jetbrains.compose.web.dom.AttrBuilderContext
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.compose.web.dom.ElementBuilder
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.TagElement
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import kotlinx.browser.document
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.LineIcon
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.web.asset

private const val SVG = "http://www.w3.org/2000/svg"

/** Tailwind classes, as one string. */
fun AttrsScope<*>.css(classes: String) {
    attr("class", classes)
}

fun AttrsScope<*>.aria(name: String, value: String) {
    attr("aria-$name", value)
}

/** For decoration that a screen reader should skip. */
fun AttrsScope<*>.hideFromReaders() = aria("hidden", "true")

private val svgBuilders = HashMap<String, ElementBuilder<Element>>()

private fun svgBuilder(tag: String) = svgBuilders.getOrPut(tag) {
    val template = document.createElementNS(SVG, tag)
    object : ElementBuilder<Element> {
        override fun create(): Element = template.cloneNode().unsafeCast<Element>()
    }
}

/** An element inside of an SVG. */
@Composable
fun SvgTag(tag: String, attrs: AttrBuilderContext<Element>? = null, content: ContentBuilder<Element>? = null) =
    TagElement(svgBuilder(tag), attrs, content)

@Composable
fun Svg(classes: String, viewBox: String, attrs: AttrBuilderContext<Element> = {}, content: ContentBuilder<Element>) =
    SvgTag("svg", {
        css(classes)
        attr("viewBox", viewBox)
        attrs()
    }, content)

@Composable
fun SvgPath(path: String, attrs: AttrBuilderContext<Element> = {}) = SvgTag("path", {
    attr("d", path)
    attrs()
})

@Composable
fun SvgCircle(x: Number, y: Number, radius: Number, attrs: AttrBuilderContext<Element> = {}) = SvgTag("circle", {
    attr("cx", "$x")
    attr("cy", "$y")
    attr("r", "$radius")
    attrs()
})

@Composable
fun IconView(icon: Icon, size: Int, classes: String = "") =
    Svg(classes, "0 0 ${Icon.SIZE} ${Icon.SIZE}", {
        attr("width", "$size")
        attr("height", "$size")
        attr("fill", "currentColor")
        hideFromReaders()
    }) {
        SvgPath(icon.path)
    }

@Composable
fun LineIconView(icon: LineIcon, classes: String) = Svg(classes, "0 0 ${LineIcon.SIZE} ${LineIcon.SIZE}", {
    attr("fill", "none")
    attr("stroke", "currentColor")
    attr("stroke-width", "${LineIcon.WIDTH}")
    attr("stroke-linecap", "round")
    attr("stroke-linejoin", "round")
    hideFromReaders()
}) {
    SvgPath(icon.path)
}

/** A picture of the site. It loads once it comes near, unless it [isUrgent]. */
@Composable
fun PictureView(picture: Picture, width: Int, height: Int, classes: String, isUrgent: Boolean = false) =
    Img(src = asset(picture.path), alt = picture.alt) {
        attr("width", "$width")
        attr("height", "$height")
        attr("decoding", "async")
        if (!isUrgent) attr("loading", "lazy")
        css(classes)
    }

typealias Attributes = AttrBuilderContext<HTMLElement>
typealias Inside = ContentBuilder<HTMLElement>

// Elements that Compose HTML does not have.
@Composable
fun Dialog(attrs: Attributes = {}, content: Inside) = TagElement<HTMLElement>("dialog", attrs, content)

@Composable
fun Dl(attrs: Attributes = {}, content: Inside) = TagElement<HTMLElement>("dl", attrs, content)

@Composable
fun Dt(attrs: Attributes = {}, content: Inside) = TagElement<HTMLElement>("dt", attrs, content)

@Composable
fun Dd(attrs: Attributes = {}, content: Inside) = TagElement<HTMLElement>("dd", attrs, content)

@Composable
fun Noscript(content: Inside) = TagElement<HTMLElement>("noscript", {}, content)

fun HTMLElement.showModal() {
    if (asDynamic().open != true) asDynamic().showModal()
}

fun HTMLElement.closeModal() {
    asDynamic().close()
}
