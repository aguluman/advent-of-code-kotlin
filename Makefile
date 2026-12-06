SHELL := /bin/bash
.PHONY: help guard-D guard-P new fetch run submit test list answers clean

YEAR ?= 2026
D    ?=
P    ?=

DN = $(shell echo '$(D)' | sed 's/^0*\([0-9]\)/\1/')
DD = $(shell printf '%02d' '$(DN)' 2>/dev/null)

SRC      = puzzles/src/main/kotlin/aoc/y$(YEAR)
TEST     = puzzles/src/test/kotlin/aoc/y$(YEAR)
REGISTRY = puzzles/src/main/kotlin/aoc/y$(YEAR)/Days.kt

# The tool's launcher. Gradle rebuilds it only when a source or build file is newer.
AOC     := cli/build/install/aoc/bin/aoc
SOURCES := $(shell find puzzles/src/main cli/src/main -name '*.kt' 2>/dev/null) \
           $(wildcard *.gradle.kts */build.gradle.kts gradle/libs.versions.toml \
                     settings.gradle.kts gradle.properties)

help:
	@echo "Advent of Code — Kotlin — $(YEAR)"
	@echo ""
	@echo "  make new D=01              scaffold day + sample test, register it"
	@echo "  make fetch D=01            download the day's input"
	@echo "  make run D=01              run both parts"
	@echo "  make run D=01 P=2          run one part"
	@echo "  make submit D=01 P=1       submit the saved answer (asks first)"
	@echo "  make test D=01             run that day's sample tests"
	@echo "  make test                  run every test, puzzles and tool"
	@echo "  make list                  days scaffolded this year"
	@echo "  make answers               show everything solved so far"
	@echo "  make clean                 gradle clean"
	@echo ""
	@echo "  YEAR defaults to $(YEAR); override with YEAR=2024"

$(AOC): $(SOURCES)
	@./gradlew -q --console=plain :cli:installDist
	@touch $@

guard-D:
	@test -n "$(D)" || { echo "Specify a day: make $(MAKECMDGOALS) D=01"; exit 1; }

guard-P:
	@test -n "$(P)" || { echo "Specify a part: make $(MAKECMDGOALS) D=$(D) P=1"; exit 1; }

new: guard-D
	@test ! -f "$(SRC)/Day$(DD).kt" || { echo "$(SRC)/Day$(DD).kt exists"; exit 1; }
	@mkdir -p "$(SRC)" "$(TEST)"
	@sed -e 's/{{YEAR}}/$(YEAR)/g' -e 's/{{NN}}/$(DD)/g' templates/Day.kt.tmpl     > "$(SRC)/Day$(DD).kt"
	@sed -e 's/{{YEAR}}/$(YEAR)/g' -e 's/{{NN}}/$(DD)/g' templates/DayTest.kt.tmpl > "$(TEST)/Day$(DD)Test.kt"
	@test -f "$(REGISTRY)" || sed 's/{{YEAR}}/$(YEAR)/g' templates/Days.kt.tmpl > "$(REGISTRY)"
	@sed -i 's|^    // make new: days|    $(DN) to ::Day$(DD),\n&|' "$(REGISTRY)"
	@echo "created  $(SRC)/Day$(DD).kt"
	@echo "created  $(TEST)/Day$(DD)Test.kt"
	@echo "added    $(DN) to ::Day$(DD) in $(REGISTRY)"
	@echo ""
	@echo "next     make fetch D=$(DD) && make test D=$(DD)"

fetch: guard-D $(AOC)
	@$(AOC) fetch "$(YEAR)" "$(DD)"

run: guard-D $(AOC)
	@$(AOC) run "$(YEAR)" "$(DD)" $(P)

submit: guard-D guard-P $(AOC)
	@$(AOC) submit "$(YEAR)" "$(DD)" "$(P)"

test:
	@if [ -n "$(D)" ]; then \
	  ./gradlew -q --console=plain :puzzles:test --tests "aoc.y$(YEAR).Day$(DD)Test"; \
	else \
	  ./gradlew -q --console=plain test; \
	fi

list: $(AOC)
	@$(AOC) list

answers:
	@for f in answers/$(YEAR)/*.txt; do \
	  [ -e "$$f" ] || { echo "nothing solved yet"; break; }; \
	  echo "== $$(basename $$f .txt)"; sed 's/^/   /' "$$f"; \
	done

clean:
	@./gradlew -q clean
