package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day05Test {
    private val day = Day05()

    private val sample = "[9] [*9] [/2] [1->9] [oct] [bksp]"

    @Test
    fun part1() {
        assertEquals(Answer(4268), day.part1(sample))
    }

    @Test
    fun part2() {
        assertEquals(Answer(35332647), day.part2(sample))
    }
}
