package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day11Test {
    private val day = Day11()

    private val sample = """
        |acc = acc + 48 if acc < 460
        |acc = 1538 - acc
        |acc = 2109 - acc if acc > 1055
        |acc = acc + 513
        |acc = acc + -8 if acc > 1554
        |acc = 3937 - acc
        |acc = 4773 - acc if acc > 2385
        |acc = acc + 1 if acc > 2380
        |acc = 4765 - acc if acc < 2382
        |acc = acc + -1 if acc < 2384
        |acc = 4769 - acc if acc < 2385
        |acc = acc + -359
    """.trimMargin()

    @Test
    fun part1() {
        assertEquals(Answer(3545), day.part1(sample))
    }

    @Test
    fun part2() {
        assertEquals(Answer(40), day.part2(sample))
    }
}
