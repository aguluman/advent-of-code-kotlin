package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day01Test {
    private val day = Day01()

    private val sample = listOf(57, 57, 55, 57, 76, 78, 57, 45, 43, 78, 43, 76, 43, 78, 57, 45, 57, 76, 43, 43, 76)
        .joinToString("\n")

    @Test
    fun part1() {
        assertEquals(Answer(186276), day.part1(sample))
    }

    @Test
    fun part2() {
        assertEquals(Answer(193050), day.part2(sample))
    }
}
