package aoc.cli

import aoc.Part

internal const val USAGE = """usage: aoc run    <year> <day> [1|2]
       aoc fetch  <year> <day>
       aoc submit <year> <day> <1|2>
       aoc list"""

/**
 * One Advent of Code day: a year from 2015 on, and a day from 1 to 25.
 * Deliberately not a data class: its generated `copy()` would bypass [of]'s checks.
 */
class DayId private constructor(val year: Int, val day: Int) {

    /** Two digits, as used in file and class names: 3 is "03". */
    val padded: String get() = day.toString().padStart(2, '0')

    override fun equals(other: Any?) = other is DayId && other.year == year && other.day == day
    override fun hashCode() = 31 * year + day
    override fun toString() = "$year/$padded"

    companion object {
        fun of(year: String?, day: String?): DayId? =
            of(year?.toIntOrNull(), day?.toIntOrNull())

        fun of(year: Int?, day: Int?): DayId? {
            val y = year?.takeIf { it in 2015..2100 } ?: return null
            val d = day?.takeIf { it in 1..25 } ?: return null
            return DayId(y, d)
        }
    }
}

/** Everything the tool can be asked to do. [parse] is the only way in from the command line. */
sealed interface Command {

    data class Run(val day: DayId, val parts: List<Part>) : Command
    data class Fetch(val day: DayId) : Command
    data class Submit(val day: DayId, val part: Part) : Command
    data object ListDays : Command

    companion object {
        /** Null for anything malformed: an unknown command, a bad day, a part outside 1–2. */
        fun parse(args: List<String>): Command? {
            if (args.isEmpty()) return null
            if (args.size == 1 && args.first() == "list") return ListDays

            val day = DayId.of(args.getOrNull(1), args.getOrNull(2)) ?: return null
            val parts = args.drop(3).map { Part.of(it) ?: return null }.distinct().sorted()

            return when (args.first()) {
                "run" -> Run(day, parts.ifEmpty { Part.entries.toList() })
                "fetch" if parts.isEmpty() -> Fetch(day)
                "submit" -> parts.singleOrNull()?.let { Submit(day, it) }
                else -> null
            }
        }
    }
}
