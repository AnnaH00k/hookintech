package tech.hookin.hookintech.web

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import tech.hookin.hookintech.web.consent.Consent
import tech.hookin.hookintech.web.consent.parseAnswer

class ConsentTest {
    @Test
    fun readsTheAnswer() {
        assertEquals(Consent.Answer.Yes, parseAnswer("other=1; cookies=true", "cookies"))
        assertEquals(Consent.Answer.No, parseAnswer("cookies=false; other=1", "cookies"))
    }

    @Test
    fun knowsWhenThereIsNone() {
        assertNull(parseAnswer("", "cookies"))
        assertNull(parseAnswer("mycookies=true", "cookies"))
        assertNull(parseAnswer("cookies=perhaps", "cookies"))
    }
}
