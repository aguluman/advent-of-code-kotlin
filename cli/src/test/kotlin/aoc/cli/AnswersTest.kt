package aoc.cli

import aoc.Part
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class AnswersTest {

    @Test
    fun recordsAndMergesParts() {
        val file = Files.createTempFile("answers", ".txt").toFile()
        file.deleteOnExit()

        Answers.record(file, mapOf(Part.One to "42"))
        Answers.record(file, mapOf(Part.Two to "99"))

        assertEquals(Answers.read(file), mapOf(Part.One to "42", Part.Two to "99"))
        assertEquals("Part1: 42\nPart2: 99\n", file.readText())
    }

    @Test
    fun ignoresUnknownLinesAndMissingFiles() {
        val file = Files.createTempFile("answers", ".txt").toFile()
        file.deleteOnExit()
        file.writeText("junk\nPart1: 42\n\n")

        assertEquals(Answers.read(file), mapOf(Part.One to "42"))
        assertEquals(emptyMap(), Answers.read(file.resolveSibling("does-not-exist.txt")))
    }
}
