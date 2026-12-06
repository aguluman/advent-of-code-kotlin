package aoc.cli

import java.io.File

/**
 * Where the tool's files live, relative to [root]. Every path is defined here, once.
 * An empty root means the current directory and keeps printed paths short.
 */
internal class Workspace(private val root: File) {
    val env: File get() = root.resolve(".env")

    fun input(day: DayId): File = root.resolve("inputs/${day.year}/day${day.padded}.txt")

    fun answers(day: DayId): File = root.resolve("answers/${day.year}/day${day.padded}.txt")
}

internal fun File.hasContent(): Boolean = isFile && length() > 0

/** Lines as a person counts them: a final newline doesn't start another line. */
internal fun lineCount(text: String): Int =
    if (text.isEmpty()) 0 else text.count { it == '\n' } + if (text.endsWith('\n')) 0 else 1
