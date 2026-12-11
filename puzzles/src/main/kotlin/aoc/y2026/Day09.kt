package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines

class Day09 : Day {
    override fun part1(input: String): Answer = Answer(solved(input, Rules.Local).printTime())

    override fun part2(input: String): Answer {
        val circuit = solved(input, Rules.SingleLoop)
        check(circuit.isSingleLoop()) { "The traces cannot be completed into one closed loop." }
        return Answer(circuit.printTime())
    }
}

private enum class Rules { Local, SingleLoop }

private enum class Direction(val step: Point) {
    North(Point(0, -1)),
    East(Point(1, 0)),
    South(Point(0, 1)),
    West(Point(-1, 0)),
}

private enum class Trace(val symbol: Char, val printTime: Long, val exits: Set<Direction>) {
    Vertical('|', 2, setOf(Direction.North, Direction.South)),
    Horizontal('-', 3, setOf(Direction.East, Direction.West)),
    SouthEast('F', 5, setOf(Direction.South, Direction.East)),
    SouthWest('7', 7, setOf(Direction.South, Direction.West)),
    NorthEast('L', 11, setOf(Direction.North, Direction.East)),
    NorthWest('J', 13, setOf(Direction.North, Direction.West));

    fun printTimeAt(at: Point): Long = printTime * (1 + at.y + 1000L * at.x)

    companion object {
        fun of(symbol: Char): Trace = entries.firstOrNull { it.symbol == symbol } ?: error("Not a trace: '$symbol'")
    }
}

private class Link private constructor(val first: Point, val second: Point) {
    fun other(end: Point) = if (end == first) second else first

    override fun equals(other: Any?) = other is Link && first == other.first && second == other.second
    override fun hashCode() = 31 * first.hashCode() + second.hashCode()

    companion object {
        fun between(a: Point, b: Point) = if (a.y < b.y || (a.y == b.y && a.x <= b.x)) Link(a, b) else Link(b, a)
    }
}

private class Circuit(val tiles: Set<Point>, val wires: Map<Link, Boolean>) {
    private fun links(at: Point): List<Link> =
        Direction.entries.map { at + it.step }.filter { it in tiles }.map { Link.between(at, it) }

    private fun neighbours(at: Point): List<Point> = links(at).filter { wires[it] == true }.map { it.other(at) }

    fun trace(at: Point): Trace? {
        val exits = Direction.entries.filter { wires[Link.between(at, at + it.step)] == true }.toSet()
        return Trace.entries.singleOrNull { it.exits == exits }
    }

    fun printTime(): Long = tiles.sumOf { at -> trace(at)?.printTimeAt(at) ?: 0L }

    fun next(rules: Rules): Circuit {
        val local = tiles.flatMap(::localDecisions)
        val loops = if (rules == Rules.SingleLoop) loopDecisions() else emptyList()
        return Circuit(tiles, merged(wires, local + loops))
    }

    private fun localDecisions(at: Point): List<Pair<Link, Boolean>> {
        val links = links(at)
        val on = links.count { wires[it] == true }
        val open = links.filter { it !in wires }
        check(on <= 2 && on + open.size >= 2) { "No trace fits at $at." }
        return when {
            on == 2 -> open.map { it to false }
            on + open.size == 2 -> open.map { it to true }
            else -> emptyList()
        }
    }

    private fun loopDecisions(): List<Pair<Link, Boolean>> =
        tiles.filter { neighbours(it).size == 1 }.mapNotNull { start ->
            val [end, length] = chainEnd(start, start, neighbours(start).single(), 2)
            val closing = Link.between(start, end)
            if (length < tiles.size && closing in links(start) && closing !in wires) closing to false else null
        }

    private tailrec fun chainEnd(start: Point, previous: Point, current: Point, length: Int): Pair<Point, Int> {
        val onward = neighbours(current).filter { it != previous }
        check(onward.none { it == start }) { "The traces close a loop early at $current." }
        return if (onward.isEmpty()) current to length else chainEnd(start, current, onward.single(), length + 1)
    }

    fun isSingleLoop(): Boolean {
        if (tiles.any { trace(it) == null }) return false
        val start = tiles.first()
        tailrec fun walk(previous: Point, current: Point, length: Int): Int =
            if (current == start) length else walk(current, neighbours(current).first { it != previous }, length + 1)
        return walk(start, neighbours(start).first(), 1) == tiles.size
    }
}

private fun merged(wires: Map<Link, Boolean>, decisions: List<Pair<Link, Boolean>>): Map<Link, Boolean> =
    wires + decisions.groupBy({ it.first }, { it.second }).mapValues { [link, values] ->
        val value = values.distinct().singleOrNull() ?: error("The rules disagree about ${link.first}-${link.second}.")
        check(wires[link] == null || wires[link] == value) { "A decided link changed at ${link.first}-${link.second}." }
        value
    }

private fun board(input: String): Circuit {
    val rows = input.trimmedLines()
    val tiles = rows.flatMapIndexed { y, row -> row.indices.filter { row[it] != '#' }.map { x -> Point(x, y) } }.toSet()
    val known = tiles.mapNotNull { at -> rows[at.y][at.x].takeIf { it != '.' }?.let { at to Trace.of(it) } }
    val decisions = known.flatMap { [at, trace] ->
        Direction.entries.mapNotNull { direction ->
            val neighbour = at + direction.step
            val connects = direction in trace.exits
            check(neighbour in tiles || !connects) { "The trace at $at runs into an obstruction or the edge." }
            if (neighbour in tiles) Link.between(at, neighbour) to connects else null
        }
    }
    return Circuit(tiles, merged(emptyMap(), decisions))
}

private fun solved(input: String, rules: Rules): Circuit =
    generateSequence(board(input)) { circuit -> circuit.next(rules).takeIf { it.wires.size > circuit.wires.size } }.last()

internal fun repaired(input: String, completeTheLoop: Boolean = false): String {
    val circuit = solved(input, if (completeTheLoop) Rules.SingleLoop else Rules.Local)
    return input.trimmedLines().mapIndexed { y, row ->
        row.indices.joinToString("") { x ->
            if (row[x] == '#') "#" else "${circuit.trace(Point(x, y))?.symbol ?: '.'}"
        }
    }.joinToString("\n")
}
