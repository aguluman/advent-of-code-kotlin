package aoc.cli

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiTest {

    private fun page(text: String) = "<html><body><article><p>$text</p></article></body></html>"

    @Test
    fun readsTheRightAnswer() {
        val verdict = parseAnswerPage(page("That's the right answer! You are one gold star away."))
        assertTrue(verdict is Verdict.Correct)
    }

    @Test
    fun readsAWrongAnswer() {
        val verdict = parseAnswerPage(page("That's not the right answer. Try again."))
        assertTrue(verdict is Verdict.Wrong)
    }

    @Test
    fun readsAnAlreadySolvedLevel() {
        val verdict = parseAnswerPage(page("Did you already complete it? Your puzzle answer was 42."))
        assertTrue(verdict is Verdict.AlreadySolved)
    }

    @Test
    fun everythingElseIsRefused() {
        val verdict = parseAnswerPage(page("You gave an answer too recently. You have 4m 12s left to wait."))
        assertTrue(verdict is Verdict.Refused)
        assertEquals("You gave an answer too recently. You have 4m 12s left to wait.", verdict.message)
    }

    @Test
    fun articleTextStripsTagsAndDecodesEntities() {
        assertEquals(
            "one & two < three",
            articleText("<article><p>one &amp; <em>two</em> &lt; three</p></article>"),
        )
    }

    @Test
    fun excerptIsSingleLineAndShort() {
        assertEquals("a b", excerpt("<p>a\n\n  b</p>"))
        assertEquals("a …", excerpt("<p>a\n\n  b</p>", limit = 2))
    }
}
