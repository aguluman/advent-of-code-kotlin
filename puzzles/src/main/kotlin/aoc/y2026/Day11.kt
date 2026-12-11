package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines
import kotlin.math.abs

class Day11 : Day {
    override fun part1(input: String): Answer = Answer(program(input).run(PI_ITEM))

    override fun part2(input: String): Answer = Answer(program(input).locationsProducing(PI_ITEM))
}

private const val PI_ITEM = 2026L

private sealed interface Operation {
    val amount: Long

    fun apply(acc: Long): Long

    fun apply(values: LongRange): LongRange

    data class Add(override val amount: Long) : Operation {
        override fun apply(acc: Long) = Math.addExact(acc, amount)
        override fun apply(values: LongRange) = apply(values.first)..apply(values.last)
    }

    data class SubtractFrom(override val amount: Long) : Operation {
        override fun apply(acc: Long) = Math.subtractExact(amount, acc)
        override fun apply(values: LongRange) = apply(values.last)..apply(values.first)
    }
}

private sealed interface Condition {
    fun holds(acc: Long): Boolean

    fun split(values: LongRange): Pair<LongRange, LongRange>

    data object Always : Condition {
        override fun holds(acc: Long) = true
        override fun split(values: LongRange) = values to LongRange.EMPTY
    }

    data class Below(val limit: Long) : Condition {
        override fun holds(acc: Long) = acc < limit
        override fun split(values: LongRange) =
            values.first..minOf(values.last, limit - 1) to maxOf(values.first, limit)..values.last
    }

    data class Above(val limit: Long) : Condition {
        override fun holds(acc: Long) = acc > limit
        override fun split(values: LongRange) =
            maxOf(values.first, limit + 1)..values.last to values.first..minOf(values.last, limit)
    }
}

private data class Instruction(val operation: Operation, val condition: Condition) {
    fun execute(acc: Long): Long = if (condition.holds(acc)) operation.apply(acc) else acc

    fun execute(crowd: Crowd): Crowd = crowd.flatMap { [values, count] ->
        val [runs, skips] = condition.split(values)
        listOf(Crowd.Part(if (runs.isEmpty()) runs else operation.apply(runs), count), Crowd.Part(skips, count))
    }
}

private class Program(val instructions: List<Instruction>) {
    fun run(acc: Long): Long = instructions.fold(acc) { value, instruction -> instruction.execute(value) }

    fun locationsProducing(item: Long): Long {
        val reach = Math.addExact(abs(item), instructions.sumOf { abs(it.operation.amount) })
        val everyone = Crowd(listOf(Crowd.Part(-reach..reach, 1)))
        val arrived = instructions.fold(everyone) { crowd, instruction -> instruction.execute(crowd) }
        check(arrived.size == everyone.size) { "Locations were lost or duplicated on the way." }
        return arrived.countAt(item)
    }
}

private class Crowd(parts: List<Part>) {
    data class Part(val values: LongRange, val count: Long)

    val parts: List<Part> = merged(parts.filterNot { it.values.isEmpty() })

    val size: Long
        get() = parts.sumOf { (val values, val count) ->
            Math.multiplyExact(
                values.last - values.first + 1,
                count
            )
        }

    fun countAt(value: Long): Long = parts.filter { value in it.values }.sumOf { it.count }

    fun flatMap(transform: (Part) -> List<Part>) = Crowd(parts.flatMap(transform))

    private companion object {
        fun merged(parts: List<Part>): List<Part> {
            val changes =
                parts.flatMap { (val values, val count) -> listOf(values.first to count, values.last + 1 to -count) }
                    .groupBy({ it.first }, { it.second })
                    .mapValues { it.value.sum() }
                    .toSortedMap()
            val levels = changes.keys.zip(changes.values.runningReduce(Long::plus))
            return levels.zipWithNext { [from, count], [until, _] -> Part(from until until, count) }
                .filter { it.count > 0 }
                .fold(emptyList()) { joined, part ->
                    val last = joined.lastOrNull()
                    if (last != null && last.count == part.count && last.values.last + 1 == part.values.first) {
                        joined.dropLast(1) + Part(last.values.first..part.values.last, part.count)
                    } else {
                        joined + part
                    }
                }
        }
    }
}

private val line = Regex("""acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?""")

private fun program(input: String): Program = Program(input.trimmedLines().map(::instruction))

private fun instruction(text: String): Instruction {
    val [added, subtractedFrom, comparison, limit] = line.matchEntire(text)?.destructured
        ?: error("Unreadable instruction: $text")
    val operation =
        if (added.isNotEmpty()) Operation.Add(added.toLong()) else Operation.SubtractFrom(subtractedFrom.toLong())
    val condition = when (comparison) {
        "<"  -> Condition.Below(limit.toLong())
        ">"  -> Condition.Above(limit.toLong())
        else -> Condition.Always
    }
    return Instruction(operation, condition)
}
