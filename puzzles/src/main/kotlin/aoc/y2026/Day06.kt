package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines
import kotlin.math.roundToInt
import kotlin.math.sqrt

class Day06(private val anchors: Anchors, private val wanted: Int) : Day {
    constructor() : this(Anchors.Puzzle, wanted = 2026)

    override fun part1(input: String): Answer {
        val grid = Grid.unfold(wiring(input))
        check(grid.side % 2 == 1) { "A ${grid.side}x${grid.side} grid has no single middle light." }
        val middle = Point(grid.side / 2, grid.side / 2)
        return Answer(grid.places.entries.single { it.value == middle }.key)
    }

    override fun part2(input: String): Answer {
        val grid = Grid.unfold(wiring(input))
        return Answer("${grid.placed(anchors, light = wanted)}")
    }
}

data class Anchors(val light1: Pair<Int, Int>, val light2: Pair<Int, Int>, val light3: Pair<Int, Int>) {
    companion object {
        val Puzzle = Anchors(47 to 30, 29 to 59, 56 to 35)
    }
}

private typealias Wiring = Map<Int, Set<Int>>

private fun wiring(input: String): Wiring =
    input.trimmedLines().flatMap { line ->
        val light = line.substringBefore('-').toInt()
        line.substringAfter('-').split(',').map(String::toInt).flatMap { listOf(light to it, it to light) }
    }.groupBy({ it.first }, { it.second }).mapValues { it.value.toSet() }

private class Grid(val side: Int, val places: Map<Int, Point>) {
    fun placed(anchors: Anchors, light: Int): Point {
        val origin = places.getValue(1)
        (val x, val y) = places.getValue(2) - origin
        (val x1 = x, val y1 = y) = places.getValue(3) - origin
        val target = anchors.light1.toPoint()
        (val x2 = x, val y2 = y) = anchors.light2.toPoint() - target
        (val x3 = x, val y3 = y) = anchors.light3.toPoint() - target
        val determinant = x * y1 - x1 * y
        (val x4 = x, val y4 = y) = places.getValue(light) - origin
        val alongU = y1 * x4 - x1 * y4
        val alongW = x * y4 - y * x4
        return target + Point(
            exactly(x2 * alongU + x3 * alongW, determinant),
            exactly(y2 * alongU + y3 * alongW, determinant),
        )
    }

    companion object {
        fun unfold(wiring: Wiring): Grid {
            val side = sqrt(wiring.size.toDouble()).roundToInt()
            check(side * side == wiring.size) { "${wiring.size} lights do not form a square grid." }
            val corners = wiring.filterValues { it.size == 2 }.keys
            check(corners.size == 4) { "A square grid has four corners, not ${corners.size}." }
            val fromFirst = distances(wiring, corners.first())
            val fromSecond = distances(wiring, corners.first { fromFirst[it] == side - 1 })
            val places = wiring.keys.associateWith { light ->
                val a = fromFirst.getValue(light)
                val b = fromSecond.getValue(light)
                Point((a - b + side - 1) / 2, (a + b - side + 1) / 2)
            }
            check(wiring.all { [light, others] -> others.all { (places.getValue(light) - places.getValue(it)).manhattan() == 1 } }) {
                "The wiring is not a grid."
            }
            return Grid(side, places)
        }
    }
}

private fun Pair<Int, Int>.toPoint() = Point(first, second)

private fun exactly(numerator: Int, denominator: Int): Int {
    check(numerator % denominator == 0) { "The anchors do not place lights on whole coordinates." }
    return numerator / denominator
}

private fun distances(wiring: Wiring, start: Int): Map<Int, Int> {
    val distance = mutableMapOf(start to 0)
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val light = queue.removeFirst()
        wiring.getValue(light).filterNot(distance::containsKey).forEach {
            distance[it] = distance.getValue(light) + 1
            queue.addLast(it)
        }
    }
    return distance
}
