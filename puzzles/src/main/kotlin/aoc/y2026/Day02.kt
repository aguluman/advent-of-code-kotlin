package aoc.y2026

import aoc.Answer
import aoc.Day

class Day02 : Day {
    override fun part1(input: String): Answer =
        Answer(program(input).fold(Journey.Start, Journey::moveTo).travelled)

    override fun part2(input: String): Answer =
        Answer(furthestRearrangement(program(input)).travelled)
}

private fun program(input: String): List<Color> = input.trim().map(Color::of)

private data class Journey(val at: Color, val travelled: Long) {
    fun distanceTo(next: Color): Int = (next.ordinal - at.ordinal - 1).mod(Color.entries.size) + 1

    fun moveTo(next: Color) = Journey(next, travelled + distanceTo(next))

    companion object {
        val Start = Journey(Color.Red, 0)
    }
}

private fun furthestRearrangement(program: List<Color>): Journey =
    program.indices.fold(Journey.Start to program.groupingBy { it }.eachCount()) { [journey, left], _ ->
        val next = left.keys.maxBy(journey::distanceTo)
        val remaining = left.getValue(next) - 1
        journey.moveTo(next) to if (remaining == 0) left - next else left + (next to remaining)
    }.first
