package aoc.y2026

import aoc.Answer
import aoc.Day
import aoc.trimmedLines

class Day08 : Day {
    override fun part1(input: String): Answer = Answer(pass(input).password())

    override fun part2(input: String): Answer = Answer(pass(input).movedBy(PROTOCOL_CHANGE).password())
}

private const val PROTOCOL_CHANGE = 100_000_000_000_000L

private data class Pass(val seed: String, val start: Long, val length: Int) {
    init {
        require(seed.isNotEmpty() && seed.all(Char::isLetter)) { "The seed must be letters: '$seed'" }
        require(start >= 1 && length >= 1) { "The password needs a start and length of at least 1." }
    }

    fun movedBy(offset: Long) = copy(start = Math.addExact(start, offset))

    fun password(): String = (start until start + length).map(::letterAt).joinToString("")

    private tailrec fun letterAt(position: Long): Char {
        if (position <= seed.length) return seed[(position - 1).toInt()]
        val step = stepWriting(position)
        val before = lengthAfter(step - 1)
        check(before >= 2 * step - 1) { "Step $step reads letters $step to ${2 * step - 1}, but the string has $before." }
        return letterAt(2 * step - (position - before))
    }

    private fun stepWriting(position: Long): Long {
        tailrec fun search(low: Long, high: Long): Long {
            if (low == high) return low
            val middle = low + (high - low) / 2
            return if (lengthAfter(middle) >= position) search(low, middle) else search(middle + 1, high)
        }
        return search(1, generateSequence(1L) { it * 2 }.first { lengthAfter(it) >= position })
    }

    private fun lengthAfter(step: Long): Long = seed.length + Math.multiplyExact(step, step + 1) / 2
}

private fun pass(input: String): Pass {
    val fields = input.trimmedLines().associate { it.substringBefore(':').trim() to it.substringAfter(':').trim() }
    return Pass(
        fields.getValue("Seed"),
        fields.getValue("Password start").toLong(),
        fields.getValue("Password length").toInt()
    )
}
