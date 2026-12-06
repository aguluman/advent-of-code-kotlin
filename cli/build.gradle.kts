// The command-line tool: run, fetch and submit. It depends on puzzles, never the reverse.
plugins {
    kotlin("jvm")
    application
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":puzzles"))
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("aoc.cli.MainKt")
    applicationName = "aoc"
}

tasks.named<JavaExec>("run") {
    // inputs/, answers/ and .env live at the repository root, not in cli/.
    workingDir = rootDir
}

tasks.test {
    useJUnitPlatform()
}
