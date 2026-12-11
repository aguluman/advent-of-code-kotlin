package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day10Test {
    private val day = Day10()

    private val first = """
        |###################
        |#@#...#@....#@....#
        |#.#.#.#.###.#.#####
        |#...#.#.#.#.#.#...#
        |#.#####.#.#.#.#.#.#
        |#....S#...#S#...#S#
        |###################
    """.trimMargin()

    private val second = """
        |#########################
        |#@..#.#@....#@..#.#@....#
        |#.###.#.#####.#.#.#####.#
        |#.....#.#...#.#.#.#.#...#
        |#####.#.#.###.###.#.#.###
        |#....S#....S#....S#....S#
        |#########################
    """.trimMargin()

    private val third = """
        |#########################
        |#@..#...#@....#.#@......#
        |#.#.#.#.#.#####.#.#.#####
        |#.#...#.#.#.....#.#.....#
        |#.#######.#.###.#.#####.#
        |#...#...#.#...#.#.#...#.#
        |#.#.#.###.###.#.#.###.#.#
        |#.#....S#.....#S#...#..S#
        |#########################
    """.trimMargin()

    @Test
    fun part1() {
        assertEquals(Answer(48384), day.part1(listOf(first, second, third).joinToString("\n\n")))
    }

    @Test
    fun part2() {
        assertEquals(Answer(11424), day.part2(listOf(first, second, third).joinToString("\n\n")))
    }
}
