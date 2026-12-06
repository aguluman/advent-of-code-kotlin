package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines

class Day04 : Day {
    override fun part1(input: String): Answer =
        Answer(input.trimmedLines().sumOf { shortestProgram(barcode(it)) })

    override fun part2(input: String): Answer =
        Answer(shortestProgram(barcode(input.filterNot(Char::isWhitespace))))
}

private typealias Barcode = List<Color?>

private fun barcode(text: String): Barcode = text.map { if (it == '?') null else Color.of(it) }

private fun shortestProgram(barcode: Barcode): Int =
    (1..barcode.size).firstOrNull { repeatsEvery(barcode, it) } ?: 1

private fun repeatsEvery(barcode: Barcode, period: Int): Boolean {
    val program = arrayOfNulls<Color>(period)
    return barcode.indices.all { index ->
        val known = barcode[index] ?: return@all true
        val slot = index % period
        (program[slot] ?: known.also { program[slot] = it }) == known
    }
}
