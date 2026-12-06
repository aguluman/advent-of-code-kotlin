package aoc.cli

/**
 * Posts the saved answer for one part, after you confirm. Advent of Code throttles
 * repeated wrong answers, so nothing is sent without an explicit yes.
 */
internal fun submitAnswer(
    command: Command.Submit,
    workspace: Workspace,
    api: Api,
    confirm: (String) -> Boolean = ::askYesNo,
): Boolean {
    val day = command.day
    val part = command.part
    val answer = Answers.read(workspace.answers(day))[part]
        ?: fail("No saved answer for day ${day.padded} part ${part.number}. Run: make run D=${day.padded} P=${part.number}")

    if (System.getenv("YES") != "1" &&
        !confirm("Submit '$answer' for day ${day.padded} part ${part.number}? [y/N] ")
    ) {
        println("Not submitted.")
        return false
    }

    return when (val verdict = api.submit(day, part, answer)) {
        is Verdict.Correct -> {
            println(verdict.message)
            true
        }

        is Verdict.AlreadySolved -> {
            println(verdict.message)
            true
        }

        is Verdict.Wrong -> {
            println(verdict.message)
            false
        }

        is Verdict.Refused -> {
            println(verdict.message)
            false
        }
    }
}

private fun askYesNo(prompt: String): Boolean {
    print(prompt)
    System.out.flush()
    return readlnOrNull()?.trim()?.lowercase() == "y"
}
