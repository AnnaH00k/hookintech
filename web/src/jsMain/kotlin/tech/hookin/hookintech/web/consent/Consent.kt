package tech.hookin.hookintech.web.consent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import kotlinx.browser.window

/** Whether the visitor lets Google in. Until they say yes, nothing of Google's is loaded. */
object Consent {
    enum class Answer(val word: String) { Yes("true"), No("false") }

    private const val COOKIE = "myAwesomeCookieConsent1"
    private const val YEAR_IN_SECONDS = 365 * 24 * 60 * 60

    var answer by mutableStateOf(parseAnswer(document.cookie, COOKIE))
        private set

    /** The question is on the screen. */
    var isAsking by mutableStateOf(answer == null)
        private set

    fun start() {
        if (answer == Answer.Yes) Google.load()
    }

    fun ask() {
        isAsking = true
    }

    fun give(newAnswer: Answer) {
        val hadGoogle = answer == Answer.Yes
        document.cookie = "$COOKIE=${newAnswer.word}; path=/; max-age=$YEAR_IN_SECONDS; samesite=lax"
        answer = newAnswer
        isAsking = false
        when {
            newAnswer == Answer.Yes && !hadGoogle -> Google.load()
            newAnswer == Answer.No && hadGoogle -> {
                Google.forget()
                // Scripts that already run only go away with the page.
                window.location.reload()
            }
        }
    }
}

internal fun parseAnswer(cookies: String, name: String): Consent.Answer? {
    val word = cookies.split(';').map { it.trim() }.find { it.startsWith("$name=") }?.substringAfter('=')
    return Consent.Answer.entries.find { it.word == word }
}
