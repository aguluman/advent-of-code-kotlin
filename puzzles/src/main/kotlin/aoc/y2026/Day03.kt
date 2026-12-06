package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines

class Day03 : Day {
    override fun part1(input: String): Answer = Answer(squares(trees(input)) { side -> side.y == 0 })

    override fun part2(input: String): Answer = Answer(squares(trees(input)) { true })
}

private fun trees(input: String): Set<Point> =
    input.trimmedLines().flatMapIndexed { y, row ->
        row.mapIndexedNotNull { x, cell -> if (cell == '#') Point(x, y) else null }
    }.toSet()

private fun squares(trees: Set<Point>, allowed: (side: Point) -> Boolean): Int =
    trees.sumOf { corner ->
        trees.count { next ->
            val side = next - corner
            side.x > 0 && side.y >= 0 && allowed(side) &&
                corner + side.turnedQuarter() in trees && next + side.turnedQuarter() in trees
        }
    }
