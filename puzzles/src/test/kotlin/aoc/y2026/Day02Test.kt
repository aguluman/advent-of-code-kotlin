package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day02Test {
    private val day = Day02()

    @Test
    fun part1() {
        mapOf("obbvb" to 16, "roygbv" to 11, "vbgyor" to 30, "vvvvvv" to 35).forEach { [program, distance] ->
            assertEquals(Answer(distance), day.part1(program), program)
        }
    }

    @Test
    fun part2() {
        mapOf("rybryb" to 32, "vrvbvg" to 33, "groovyyoyo" to 55, "roygbvroygbvroygbv" to 103).forEach { [program, distance] ->
            assertEquals(Answer(distance), day.part2(program), program)
        }
    }
}
