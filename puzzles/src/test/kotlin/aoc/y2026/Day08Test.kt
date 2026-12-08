package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {
    private val day = Day08()

    private fun pass(start: Int, length: Int) = """
        |Seed: abcde
        |Password start: $start
        |Password length: $length
    """.trimMargin()

    @Test
    fun part1() {
        assertEquals(Answer("dceacbed"), day.part1(pass(start = 60, length = 8)))
    }

    @Test
    fun part2() {
        assertEquals(Answer("edebcaac"), day.part2(pass(start = 60, length = 8)))
    }
}
