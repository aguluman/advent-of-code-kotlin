package aoc

/** One day's two puzzles. [input] is the whole downloaded file, trailing newline included. */
interface Day {
    fun part1(input: String): Answer
    fun part2(input: String): Answer
}

/** The two halves of a day. There is no third, and the type says so. */
enum class Part(val number: Int) {
    One(1),
    Two(2);

    companion object {
        fun of(text: String): Part? = entries.firstOrNull { "${it.number}" == text }
    }
}

sealed interface Answer {
    data class Num(val value: Long) : Answer {
        override fun toString() = "$value"
    }

    data class Text(val value: String) : Answer {
        override fun toString() = value
    }
}

fun Answer(value: Int): Answer = Answer.Num(value.toLong())
fun Answer(value: Long): Answer = Answer.Num(value)
fun Answer(value: String): Answer = Answer.Text(value)

/**
 * Trimmed, then split into lines. Deliberately not named `lines()`: shadowing the
 * stdlib function with different behaviour hides the trim from every reader.
 */
fun String.trimmedLines(): List<String> = trim().lineSequence().toList()

/** Paragraphs separated by one or more blank lines. */
fun String.blocks(): List<String> = trim().split(Regex("""\R\s*\R"""))

/** Every integer in the text, signs included. */
fun String.ints(): List<Int> = Regex("""-?\d+""").findAll(this).map { it.value.toInt() }.toList()

/** Every integer in the text as a [Long]. */
fun String.longs(): List<Long> = Regex("""-?\d+""").findAll(this).map { it.value.toLong() }.toList()

/** Whitespace-separated words after trimming. */
fun String.words(): List<String> = trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
