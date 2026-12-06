package aoc.cli

import aoc.Answer
import aoc.Day
import aoc.Part
import aoc.Registry
import kotlin.time.DurationUnit
import kotlin.time.measureTimedValue

/** Runs each requested part on the day's input, prints answers with timings, and records them. */
internal fun runDay(command: Command.Run, workspace: Workspace): Boolean {
    val id = command.day
    val day = Registry.of(id.year, id.day)
        ?: fail("No day $id is registered. Create it with: make new D=${id.padded}")

    val input = workspace.input(id)
    if (!input.hasContent()) {
        fail("No input for day ${id.padded}. Download it with: make fetch D=${id.padded}")
    }
    val text = input.readText()

    val solved = command.parts.mapNotNull { part ->
        solve(day, part, text)?.let { part to it.toString() }
    }.toMap()

    if (solved.isNotEmpty()) {
        val file = workspace.answers(id)
        Answers.record(file, solved)
        println("saved -> ${file.path}")
    }
    return solved.size == command.parts.size
}

private fun solve(day: Day, part: Part, input: String): Answer? {
    val (value, duration) = measureTimedValue {
        runCatching {
            when (part) {
                Part.One -> day.part1(input)
                Part.Two -> day.part2(input)
            }
        }
    }
    val time = duration.toString(DurationUnit.MILLISECONDS, 3)
    return value.fold(
        onSuccess = { println("Part ${part.number}: $it  ($time)"); it },
        onFailure = { e ->
            val at = e.stackTrace.firstOrNull { it.className.startsWith("aoc.y") }
                ?.let { " (${it.fileName}:${it.lineNumber})" } ?: ""
            println("Part ${part.number}: FAILED — ${e.message ?: e::class.simpleName}$at  ($time)")
            null
        },
    )
}
