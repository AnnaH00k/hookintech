package tech.hookin.hookintech.web

import kotlinx.browser.document
import kotlinx.browser.window

/** The folder of the web server that the site lives in, with slashes around it. */
private val base: String = document.documentElement?.getAttribute("data-base") ?: "/"

/** The address of a file of the site. */
fun asset(path: String): String = base + path.removePrefix("/")

/** The address of the page that is open, without the [base]. */
fun currentPath(): String = window.location.pathname.removePrefix(base.dropLast(1)).removeSuffix(".html")

fun matches(query: String): Boolean = window.matchMedia(query).matches

/** The visitor does not want things to move. */
val prefersStillness get() = matches("(prefers-reduced-motion: reduce)")

/** The build opens every page once, to save it as finished HTML. */
val isPrerendering: Boolean get() = window.asDynamic().isPrerendering == true
