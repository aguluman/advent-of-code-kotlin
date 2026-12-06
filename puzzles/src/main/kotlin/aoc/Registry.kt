package aoc

import aoc.y2026.days2026

/** A day's constructor, so the tool can create a fresh instance for every run. */
typealias DayFactory = () -> Day

/**
 * Day number → constructor, per year. Each year has one `Days.kt` file; `make new`
 * adds a line there, and this object only needs a year it has never seen.
 */
object Registry {
    private val years: Map<Int, Map<Int, DayFactory>> = mapOf(
        2026 to days2026,
    )

    fun of(year: Int, day: Int): Day? = years[year]?.get(day)?.invoke()

    fun days(year: Int): Set<Int> = years[year]?.keys.orEmpty()

    fun years(): Set<Int> = years.keys
}
