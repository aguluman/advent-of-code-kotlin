package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day09Test {
    private val day = Day09()

    private val small = """
        |...#..
        |......
        |F...F.
        |L..7..
        |......
        |...#..
    """.trimMargin()

    private val large = """
        |..........
        |.|.F..|...
        |..|....-..
        |...L.F-..J
        |L...#...-.
        |.....-...|
        |..7#L..|..
        ||.........
        |..||..-.-.
        |..........
    """.trimMargin()

    @Test
    fun part1() {
        assertEquals(Answer(290521), day.part1(small))
        assertEquals(Answer(50104), day.part1("F-7\n|#|\nL-J"))
        assertEquals(Answer(1853455), day.part1(large))
    }

    @Test
    fun part2() {
        assertEquals(Answer(662985), day.part2(small))
        assertEquals(Answer(2663193), day.part2(large))
    }
}
