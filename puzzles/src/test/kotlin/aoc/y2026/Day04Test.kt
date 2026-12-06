package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day04Test {
    private val day = Day04()

    @Test
    fun part1() {
        val sample = """
            |rgbrgbrgbr
            |?rv
            |o??v???y
            |??bg?v??
            |??b?????
            |???
        """.trimMargin()
        assertEquals(Answer(16), day.part1(sample))
    }

    @Test
    fun part2() {
        val sample = """
            |rro??
            |?g
            |?g???
            |??r?????
            |??g?
            |??
            |yy?v?o
            |???v
            |b?g??
            |?y??v?or
            |????r?o
            |??
            |?????
            |?r??v?r
        """.trimMargin()
        assertEquals(Answer(16), day.part2(sample))
    }
}
