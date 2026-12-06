package aoc.cli

import java.io.File
import kotlin.system.exitProcess

/** A problem the user can fix, reported as one sentence instead of a stack trace. */
internal class Failure(message: String, val exitCode: Int = 1) : RuntimeException(message)

/** Stops the command with [message]. Returns [Nothing], so the compiler knows control ends here. */
internal fun fail(message: String, exitCode: Int = 1): Nothing = throw Failure(message, exitCode)

fun main(args: Array<String>) {
    try {
        val command = Command.parse(args.asList()) ?: fail(USAGE, exitCode = 2)
        val workspace = Workspace(File(""))
        val config by lazy { Config.load(workspace.env) }
        val api by lazy { Api(config) }
        val succeeded = when (command) {
            is Command.Run -> runDay(command, workspace)
            is Command.Fetch -> { fetchInput(command, workspace, api); true }
            is Command.Submit -> submitAnswer(command, workspace, api)
            Command.ListDays -> listDays(workspace)
        }
        if (!succeeded) exitProcess(1)
    } catch (failure: Failure) {
        System.err.println(failure.message)
        exitProcess(failure.exitCode)
    }
}
