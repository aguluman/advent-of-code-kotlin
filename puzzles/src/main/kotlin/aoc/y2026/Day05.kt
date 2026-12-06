package aoc.y2026

import aoc.Answer
import aoc.Day

class Day05 : Day {
    override fun part1(input: String): Answer {
        val buttons = buttons(input)
        return Answer(reach { display -> buttons.map { it.press(display) } }.elementAt(3).seen.sum())
    }

    override fun part2(input: String): Answer {
        val buttons = buttons(input)
        val screen = reach { display -> buttons.map { it.press(display) }.filter { it <= LARGEST_DISPLAY } }
        return Answer(screen.first { it.frontier.isEmpty() }.seen.sum())
    }
}

private const val LARGEST_DISPLAY = 9_999L

private sealed interface Button {
    fun press(display: Long): Long

    data class Append(val digits: String) : Button {
        override fun press(display: Long) = "$display$digits".toLong()
    }

    data class Multiply(val factor: Long) : Button {
        override fun press(display: Long) = display * factor
    }

    data class Divide(val divisor: Long) : Button {
        override fun press(display: Long) = display / divisor
    }

    data class Replace(val from: String, val to: String) : Button {
        override fun press(display: Long) = "$display".replace(from, to).toLong()
    }

    data object Octal : Button {
        override fun press(display: Long) = display.toString(8).toLong()
    }

    data object Backspace : Button {
        override fun press(display: Long) = display / 10
    }
}

private fun buttons(input: String): List<Button> =
    Regex("""\[([^]]+)]""").findAll(input).map { button(it.groupValues[1]) }.toList()

private fun button(label: String): Button = when {
    label == "oct" -> Button.Octal
    label == "bksp" -> Button.Backspace
    label.startsWith('*') -> Button.Multiply(label.drop(1).toLong())
    label.startsWith('/') -> Button.Divide(label.drop(1).toLong().also { require(it > 0) { "Divides by zero: [$label]" } })
    "->" in label -> Button.Replace(label.substringBefore("->"), label.substringAfter("->"))
    label.all(Char::isDigit) -> Button.Append(label)
    else -> error("Unknown button: [$label]")
}

private data class Reach(val seen: Set<Long>, val frontier: Set<Long>)

private fun reach(press: (Long) -> List<Long>): Sequence<Reach> =
    generateSequence(Reach(setOf(0L), setOf(0L))) { (val seen, val frontier) ->
        val fresh = frontier.flatMap(press).toSet() - seen
        Reach(seen + fresh, fresh)
    }
