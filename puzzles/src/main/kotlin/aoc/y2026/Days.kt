package aoc.y2026

import aoc.DayFactory

/** Registered days. `make new` adds one line at the marker. */
val days2026: Map<Int, DayFactory> = mapOf(
    1 to ::Day01,
    2 to ::Day02,
    3 to ::Day03,
    4 to ::Day04,
    5 to ::Day05,
    6 to ::Day06,
    7 to ::Day07,
    8 to ::Day08,
    9 to ::Day09,
    10 to ::Day10,
    11 to ::Day11,
    // make new: days
)
