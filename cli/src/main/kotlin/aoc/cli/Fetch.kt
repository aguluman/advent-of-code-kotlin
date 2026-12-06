package aoc.cli

import aoc.Part
import aoc.Registry

/** Downloads one day's input, skipping a file that already has content unless [force]. */
internal fun fetchInput(
    command: Command.Fetch,
    workspace: Workspace,
    api: Api,
    force: Boolean = System.getenv("FORCE") == "1",
) {
    val file = workspace.input(command.day)
    if (file.hasContent() && !force) {
        println("${file.path} already present. FORCE=1 to overwrite.")
        return
    }
    val text = api.input(command.day)
    file.parentFile?.mkdirs()
    file.writeText(text)
    println("wrote ${file.path} (${lineCount(text)} lines)")
}

/** Shows every registered day, whether its input is present, and how many parts are recorded. */
internal fun listDays(workspace: Workspace): Boolean {
    var any = false
    for (year in Registry.years().sorted()) {
        val days = Registry.days(year).sorted()
        if (days.isEmpty()) continue
        any = true
        println(year)
        for (number in days) {
            val day = DayId.of(year, number) ?: continue
            val input = if (workspace.input(day).hasContent()) "input yes" else "input  no"
            val solved = Answers.read(workspace.answers(day)).size
            println("  day ${day.padded}  $input  solved $solved/${Part.entries.size}")
        }
    }
    if (!any) println("No days registered yet. Create one with: make new D=01")
    return true
}
