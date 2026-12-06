package aoc.y2026

internal data class Point(val x: Int, val y: Int) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)
    operator fun minus(other: Point) = Point(x - other.x, y - other.y)
    fun turnedQuarter() = Point(-y, x)
    override fun toString() = "$x,$y"
}
