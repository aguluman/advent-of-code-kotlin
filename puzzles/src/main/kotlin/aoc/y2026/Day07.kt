package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines
import kotlin.math.abs

class Day07 : Day {
    override fun part1(input: String): Answer = Answer("${locate(clues(input), "SHOVEL")}")

    override fun part2(input: String): Answer = Answer("${locate(clues(input), "X")}")
}

private sealed interface Clue {
    fun equation(axis: (Point) -> Int): Equation

    data class At(val name: String, val point: Point) : Clue {
        override fun equation(axis: (Point) -> Int) = Equation.of(axis(point), name to 1)
    }

    data class Offset(val name: String, val by: Point, val from: String) : Clue {
        override fun equation(axis: (Point) -> Int) = Equation.of(axis(by), name to 1, from to -1)
    }

    data class Between(val name: String, val first: String, val second: String) : Clue {
        override fun equation(axis: (Point) -> Int) = Equation.of(0, name to 2, first to -1, second to -1)
    }
}

private data class Equation(val terms: Map<String, Long>, val constant: Long) {
    fun eliminate(variable: String, pivot: Equation): Equation {
        val mine = terms.getValue(variable)
        val theirs = pivot.terms.getValue(variable)
        fun combine(own: Long, other: Long) =
            Math.subtractExact(Math.multiplyExact(own, theirs), Math.multiplyExact(other, mine))

        val combined = (terms.keys + pivot.terms.keys)
            .associateWith { combine(terms[it] ?: 0, pivot.terms[it] ?: 0) }
            .filterValues { it != 0L }
        return Equation(combined, combine(constant, pivot.constant)).simplified()
    }

    private fun simplified(): Equation {
        val divisor = (terms.values + constant).fold(0L, ::gcd)
        return if (divisor <= 1) this else Equation(terms.mapValues { it.value / divisor }, constant / divisor)
    }

    companion object {
        fun of(constant: Int, vararg terms: Pair<String, Int>) = Equation(
            terms.groupingBy { it.first }.fold(0L) { sum, term -> sum + term.second }.filterValues { it != 0L },
            constant.toLong(),
        )
    }
}

private tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) abs(a) else gcd(b, a % b)

private val at = Regex("""(\w+) is at (-?\d+),(-?\d+)""")
private val offset = Regex("""(\w+) is ([-+]\d+),([-+]\d+) from (\w+)""")
private val between = Regex("""(\w+) is between (\w+) and (\w+)""")

private fun clues(input: String): List<Clue> = input.trimmedLines().map(::clue)

private fun clue(line: String): Clue {
    at.matchEntire(line)?.destructured?.let { [name, x, y] -> return Clue.At(name, Point(x.toInt(), y.toInt())) }
    offset.matchEntire(line)?.destructured?.let { [name, dx, dy, from] ->
        return Clue.Offset(
            name,
            Point(dx.toInt(), dy.toInt()),
            from
        )
    }
    between.matchEntire(line)?.destructured?.let { [name, first, second] -> return Clue.Between(name, first, second) }
    error("Unreadable clue: $line")
}

private fun locate(clues: List<Clue>, name: String): Point =
    Point(solve(clues.map { it.equation(Point::x) }, name), solve(clues.map { it.equation(Point::y) }, name))

private fun solve(equations: List<Equation>, target: String): Int {
    val order = compareBy<String>({ it == target }, { it })
    val pivots = equations.fold(emptyMap<String, Equation>()) { pivots, equation ->
        val reduced = reduce(equation, pivots, order)
        val lead = reduced.terms.keys.minWithOrNull(order)
        if (lead == null) pivots.also { check(reduced.constant == 0L) { "The clues contradict each other." } }
        else pivots + (lead to reduced)
    }
    (val terms, val constant) = pivots[target] ?: error("The clues do not pin down $target.")
    val coefficient = terms.getValue(target)
    check(constant % coefficient == 0L) { "$target is not on whole coordinates." }
    return Math.toIntExact(constant / coefficient)
}

private tailrec fun reduce(equation: Equation, pivots: Map<String, Equation>, order: Comparator<String>): Equation {
    val lead = equation.terms.keys.minWithOrNull(order) ?: return equation
    val pivot = pivots[lead] ?: return equation
    return reduce(equation.eliminate(lead, pivot), pivots, order)
}
