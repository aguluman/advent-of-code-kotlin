# Advent of Code 2026 — Kotlin

My Advent of Code 2026 solutions, written by hand in Kotlin. No AI-generated or
AI-translated solutions are included: the point of the exercise is the exercise.

Kotlin 2.5.0 on JDK 21, built with Gradle 9.9.3.

## Once

```bash
cp .env.example .env
```

Fill in `AOC_SESSION` with the `session` cookie value from
`adventofcode.com` (DevTools → Application → Cookies → `session`). Set
`AOC_USER_AGENT` to something that identifies you; Advent of Code asks every
client to do that.

## Each day

```bash
make new D=01             # Day01.kt + Day01Test.kt, registered, empty
make fetch D=01           # download the day's input
# paste the puzzle's example into the test, solve part 1
make test D=01 && make run D=01 P=1 && make submit D=01 P=1
# then solve part 2
make test D=01 && make run D=01 P=2 && make submit D=01 P=2
```

`make run` exits non-zero when a part fails or has no input, so a red test or a
broken part stops the chain before anything is submitted. `make help` lists
everything.

## Layout

Two Gradle modules. `cli` depends on `puzzles`; Gradle forbids the reverse, so a
solution can never reach the network or the file system.

```
puzzles/                     the solutions: pure code, no dependencies
  src/main/kotlin/aoc/
    Day.kt                   Day, Part, Answer, parsing helpers
    Registry.kt              year/day → constructor
    y2026/
      Days.kt                the year's registry; `make new` edits it
      Day01.kt               one file per day
  src/test/kotlin/aoc/
    Day01Test.kt             the example from the puzzle
    DayHelpersTest.kt        tests for the shared helpers

cli/                         the tool: run, fetch, submit, list
  src/main/kotlin/aoc/cli/
    Main.kt                  argument parsing and exit codes
    Api.kt                   the two Advent of Code endpoints
    Runner.kt                run, time and record each part
    Submit.kt                the confirmation prompt and verdict
    Answers.kt               answers/YYYY/dayNN.txt
    Workspace.kt             every path, in one place
    Config.kt                .env and AOC_* environment variables

templates/                   what `make new` copies
inputs/                      downloaded puzzle inputs — gitignored
answers/                     the answers you have run — gitignored
```

Puzzle inputs and answers are per-account and are not redistributed; both
directories stay out of git. Only the Kotlin source and the tests are published.

## Commands

| Command | What it does |
| --- | --- |
| `make new D=01` | scaffold `Day01.kt` and `Day01Test.kt`, register the day |
| `make fetch D=01` | download the input to `inputs/2026/day01.txt` |
| `make run D=01` | run both parts, print timings, save answers |
| `make run D=01 P=2` | run one part |
| `make submit D=01 P=2` | post the saved answer after a `y/N` prompt |
| `make test D=01` | run that day's sample tests |
| `make test` | run every test, puzzles and tool |
| `make list` | show registered days, inputs and recorded answers |
| `make answers` | show the answers recorded this year |
| `make clean` | `gradle clean` |

`YEAR` defaults to `2026`; override it for an older year. `FORCE=1 make fetch
D=01` overwrites an existing input, and `YES=1 make submit D=01 P=1` skips the
confirmation prompt.

## License

Released into the public domain under the [Unlicense](LICENSE).
