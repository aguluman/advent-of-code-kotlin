package aoc.cli

import aoc.Part
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CommandTest {

    private val day = DayId.of(2026, 1)!!

    @Test
    fun runDefaultsToBothParts() {
        assertEquals(
            Command.parse(listOf("run", "2026", "01")),
            Command.Run(day, listOf(Part.One, Part.Two)),
        )
    }

    @Test
    fun runAcceptsOnePart() {
        assertEquals(Command.parse(listOf("run", "2026", "1", "2")), Command.Run(day, listOf(Part.Two)))
    }

    @Test
    fun fetchTakesNoParts() {
        assertEquals(Command.parse(listOf("fetch", "2026", "01")), Command.Fetch(day))
        assertNull(Command.parse(listOf("fetch", "2026", "01", "1")))
    }

    @Test
    fun submitNeedsExactlyOnePart() {
        assertEquals(Command.parse(listOf("submit", "2026", "01", "1")), Command.Submit(day, Part.One))
        assertNull(Command.parse(listOf("submit", "2026", "01")))
        assertNull(Command.parse(listOf("submit", "2026", "01", "1", "2")))
    }

    @Test
    fun listTakesNoArguments() {
        assertEquals(Command.ListDays, Command.parse(listOf("list")))
        assertNull(Command.parse(listOf("list", "2026")))
    }

    @Test
    fun rejectsMalformedInput() {
        assertNull(Command.parse(emptyList()))
        assertNull(Command.parse(listOf("run")))
        assertNull(Command.parse(listOf("run", "2026", "26")))
        assertNull(Command.parse(listOf("run", "2026", "00")))
        assertNull(Command.parse(listOf("run", "2014", "1")))
        assertNull(Command.parse(listOf("run", "2026", "1", "3")))
        assertNull(Command.parse(listOf("nope", "2026", "1")))
    }

    @Test
    fun paddedDayIsTwoDigits() {
        assertEquals("03", DayId.of(2026, 3)!!.padded)
        assertEquals("25", DayId.of(2026, 25)!!.padded)
    }
}
