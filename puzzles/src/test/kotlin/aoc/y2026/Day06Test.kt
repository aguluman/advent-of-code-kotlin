package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {
    private val day = Day06(Anchors(light1 = 11 to 20, light2 = 10 to 22, light3 = 12 to 20), wanted = 7)

    private val sample = """
        |7-8
        |6-9,8
        |1-4,6
        |5-7,6,2
        |9-2,4
        |3-1
        |8-3
    """.trimMargin()

    @Test
    fun part1() {
        assertEquals(Answer(6), day.part1(sample))
    }

    @Test
    fun part2() {
        assertEquals(Answer("12,22"), day.part2(sample))
    }
}
