package aoc.y2026

import aoc.Answer
import kotlin.test.Test
import kotlin.test.assertEquals

class Day03Test {
    private val day = Day03()

    private fun map(vararg rows: String) = rows.joinToString("\n")

    @Test
    fun part1() {
        val expected = mapOf(
            map("#...#", ".....", ".....", ".....", "#...#") to 1,
            map(".#..#", ".....", ".....", ".#..#", ".....") to 1,
            map(".....", ".....", ".##..", ".##..", ".....") to 1,
            map("#.###", ".##.#", "##.##", ".#.#.", ".##.#") to 1,
            map("#..#", ".##.", ".##.", "#..#") to 2,
            map("#...#", ".....", "..#.#", ".....", "#.#.#") to 2,
            map("#...#..", ".......", "..#...#", ".......", "#...#..", ".......", "..#...#") to 2,
            map(".##..", ".##.#", ".....", "#.##.", "..##.") to 2,
            map("#.#.#", ".....", "#.#.#", ".....", "#.#.#") to 5,
            map("#####", "#####", "#####", "#####", "#####") to 30,
        )
        expected.forEach { [trees, squares] -> assertEquals(Answer(squares), day.part1(trees), trees) }
    }

    @Test
    fun part2() {
        val expected = mapOf(
            map("#...#", ".....", ".....", ".....", "#...#") to 1,
            map(".#...", "....#", ".....", "#....", "...#.") to 1,
            map("..#..", ".....", "#...#", ".....", "..#..") to 1,
            map("....#..", ".......", "#......", ".......", "......#", ".......", "..#....") to 1,
            map("#..#..#", ".......", ".......", "#..#..#", ".......", ".......", "#..#..#") to 6,
            map("..#....", "....#..", ".#....#", "...#...", "#....#.", "..#....", "....#..") to 6,
            map("#.###", ".##.#", "##.##", ".#.#.", ".##.#") to 5,
            map(*Array(7) { "#######" }) to 196,
        )
        expected.forEach { [trees, squares] -> assertEquals(Answer(squares), day.part2(trees), trees) }
    }
}
