package aoc.cli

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
        val config = Config(
            mapOf("AOC_SESSION" to "from-file", "AOC_USER_AGENT" to "agent"),
        )
        assertEquals("from-file", config.session)
        assertEquals("agent", config.userAgent)
    }

    @Test
    fun blankValuesFallBackToDefaults() {
        val config = Config(mapOf("AOC_SESSION" to "x", "AOC_USER_AGENT" to "  "))
        assertEquals("advent-of-code-kotlin by aguluman (github.com/aguluman)", config.userAgent)
    }
}
