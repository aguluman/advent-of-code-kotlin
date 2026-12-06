package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.longs

class Day01 : Day {
    override fun part1(input: String): Answer = Answer(productOfThree(input, Commonness.Most))

    override fun part2(input: String): Answer = Answer(productOfThree(input, Commonness.Least))
}

private enum class Commonness { Most, Least }

private fun productOfThree(input: String, commonness: Commonness): Long {
    val ranked = input.longs().groupingBy { it }.eachCount().entries
        .sortedBy { it.value }
        .let { if (commonness == Commonness.Most) it.reversed() else it }
    check(ranked.size == 3 || ranked[2].value != ranked[3].value) { "The three ${commonness.name.lowercase()} common IDs are tied with a fourth." }
    return ranked.take(3).fold(1L) { product, entry -> product * entry.key }
}
