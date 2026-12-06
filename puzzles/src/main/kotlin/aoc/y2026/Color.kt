package aoc.y2026

internal enum class Color(val symbol: Char) {
    Red('r'),
    Orange('o'),
    Yellow('y'),
    Green('g'),
    Blue('b'),
    Violet('v');

    companion object {
        fun of(symbol: Char): Color =
            entries.firstOrNull { it.symbol == symbol } ?: error("Not a colour: '$symbol'")
    }
}
