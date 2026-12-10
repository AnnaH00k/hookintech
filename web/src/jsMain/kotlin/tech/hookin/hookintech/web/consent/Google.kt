package tech.hookin.hookintech.web.consent

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLScriptElement
import kotlin.js.Date

/** Google Analytics and the ads. Only [Consent] may load them. */
internal object Google {
    private const val ANALYTICS_ID = "G-H9SD5NE89T"
    private const val ADS_ID = "ca-pub-8710642569603774"
    private var isLoaded = false

    fun load() {
        if (isLoaded) return
        isLoaded = true
        // Analytics wants JavaScript's "arguments" itself, and ignores arrays.
        js("window.dataLayer = window.dataLayer || []; window.gtag = function () { window.dataLayer.push(arguments); };")
        val gtag = window.asDynamic().gtag
        gtag("js", Date())
        gtag("config", ANALYTICS_ID)
        addScript("https://www.googletagmanager.com/gtag/js?id=$ANALYTICS_ID")
        addScript("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=$ADS_ID") {
            crossOrigin = "anonymous"
        }
    }

    private fun addScript(address: String, setUp: HTMLScriptElement.() -> Unit = {}) {
        val script = document.createElement("script") as HTMLScriptElement
        script.async = true
        script.setUp()
        script.src = address
        document.head?.appendChild(script)
    }

    /** Deletes the cookies that Google has set for this site. */
    fun forget() {
        val domain = window.location.hostname.removePrefix("www.")
        document.cookie.split(';')
            .map { it.substringBefore('=').trim() }
            .filter { it.startsWith("_ga") || it.startsWith("__g") }
            .forEach { name ->
                document.cookie = "$name=; path=/; max-age=0"
                document.cookie = "$name=; path=/; domain=.$domain; max-age=0"
            }
    }
}
