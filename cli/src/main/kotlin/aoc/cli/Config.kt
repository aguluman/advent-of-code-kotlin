package aoc.cli

import java.io.File

/** Settings from `.env`, with any `AOC_*` environment variables taking precedence. */
internal class Config(private val values: Map<String, String>) {

    val session: String get() = required("AOC_SESSION", "the adventofcode.com session cookie value")

    val userAgent: String
        get() = values["AOC_USER_AGENT"]?.takeIf { it.isNotBlank() } ?: DEFAULT_USER_AGENT

    private fun required(name: String, what: String): String =
        values[name]?.takeIf { it.isNotBlank() } ?: fail("Set $name in .env ($what).")

    companion object {
        fun load(file: File, environment: Map<String, String> = System.getenv()): Config {
            val fromFile = if (file.isFile) file.readLines().mapNotNull(::entry).toMap() else emptyMap()
            val fromEnvironment = environment
                .filterKeys { it.startsWith("AOC_") }
                .filterValues { it.isNotBlank() }
            return Config(fromFile + fromEnvironment)
        }

        /** `KEY=value`, skipping blanks and comments, with one pair of surrounding quotes removed. */
        fun entry(line: String): Pair<String, String>? {
            val text = line.trim()
            if (text.isEmpty() || text.startsWith('#') || '=' !in text) return null
            val value = text.substringAfter('=').trim()
            val unquoted =
                if (value.length >= 2 && value.first() == value.last() && value.first() in "\"'") {
                    value.substring(1, value.length - 1)
                } else {
                    value
                }
            return text.substringBefore('=').trim() to unquoted
        }

        private const val DEFAULT_USER_AGENT = "advent-of-code-kotlin by aguluman (github.com/aguluman)"
    }
}
