package aoc.cli

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ConfigTest {

    @Test
    fun parsesEnvLines() {
        assertEquals(Config.entry("AOC_SESSION=abc"), "AOC_SESSION" to "abc")
        assertEquals(Config.entry("  A = \"b c\"  "), "A" to "b c")
        assertEquals(Config.entry("A='b'"), "A" to "b")
        assertNull(Config.entry(""))
        assertNull(Config.entry("# comment"))
        assertNull(Config.entry("no equals sign"))
    }

    @Test
    fun environmentBeatsTheFile() {
        val file = Files.createTempFile("aoc", ".env").toFile()
        file.deleteOnExit()
        file.writeText("AOC_SESSION=from-file\nAOC_USER_AGENT=file-agent\n")

        val config = Config.load(file, mapOf("AOC_SESSION" to "from-environment"))
        assertEquals("from-environment", config.session)
        assertEquals("file-agent", config.userAgent)
    }

    @Test
    fun aBlankEnvironmentValueDoesNotEraseTheFile() {
        val file = Files.createTempFile("aoc", ".env").toFile()
        file.deleteOnExit()
        file.writeText("AOC_SESSION=from-file\n")

        assertEquals("from-file", Config.load(file, mapOf("AOC_SESSION" to "  ")).session)
    }

    @Test
    fun blankValuesFallBackToDefaults() {
        val config = Config(mapOf("AOC_SESSION" to "x", "AOC_USER_AGENT" to "  "))
        assertEquals("advent-of-code-kotlin by aguluman (github.com/aguluman)", config.userAgent)
    }
}
