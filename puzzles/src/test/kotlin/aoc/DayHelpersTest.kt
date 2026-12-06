package aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class DayHelpersTest {

    @Test
    fun trimmedLinesIgnoresTheFinalNewline() {
        assertEquals(listOf("a", "b"), "a\nb\n".trimmedLines())
    }

    @Test
    fun blocksSplitsOnBlankLines() {
        assertEquals(listOf("a\nb", "c"), "a\nb\n\nc\n".blocks())
    }

    @Test
    fun intsKeepsSigns() {
        assertEquals(listOf(3, -7, 12), "x 3, -7 and 12".ints())
        assertEquals(listOf(3L, -7L, 12L), "x 3, -7 and 12".longs())
    }

    @Test
    fun wordsSplitsOnAnyWhitespace() {
        assertEquals(listOf("one", "two", "three"), " one\ttwo\nthree ".words())
    }

    @Test
    fun answerOverloadsKeepTheirType() {
        assertEquals("7", Answer(7).toString())
        assertEquals("7", Answer(7L).toString())
        assertEquals("seven", Answer("seven").toString())
        assertEquals(Answer.Num(7), Answer(7))
        assertEquals(Answer.Text("seven"), Answer("seven"))
    }
}
