// Init script of the generation profile (#130). gradle-profiler runs it with `-I` in the profiled copy of the generation-perf sample.
//   - editSchema appends one field to one object type of the schema
//   - editJava appends a comment line to the class Unrelated, which no generated type refers to
//   - generateGraphQL and compileJava append `<scenario> <task> <outcome> <task milliseconds> <action milliseconds>` to the file in
//     GENERATION_LOG; the outcome is EXECUTED, UP_TO_DATE or FROM_CACHE, the task time is what Gradle spends on the task (the
//     check of its inputs and outputs included) and the action time is that of the task action alone (0 when it did not run)
val scenario = gradle.startParameter.projectProperties["profilerScenario"] ?: "unnamed"
val logFile = System.getenv("GENERATION_LOG")
val actionStarted = HashMap<String, Long>()
val actionMillis = HashMap<String, Long>()

allprojects {
    val schemaFile = file("src/main/resources/graphql/schema.graphqls")
    val unrelated = file("src/main/java/example/Unrelated.java")
    if (schemaFile.exists()) {
        tasks.register("editSchema") {
            doLast {
                val text = schemaFile.readText().replace(Regex("(?m)^  profilerEdit\\d*: String\n"), "")
                schemaFile.writeText(text.replace("type T400 {\n", "type T400 {\n  profilerEdit${System.nanoTime()}: String\n"))
            }
        }
        tasks.register("editJava") {
            doLast {
                unrelated.writeText(unrelated.readText().replace(Regex("(?m)^// profiler edit .*\n"), "") + "// profiler edit ${System.nanoTime()}\n")
            }
        }
    }
    tasks.matching { it.name in setOf("generateGraphQL", "compileJava") }.configureEach {
        val path = path
        doFirst { actionStarted[path] = System.nanoTime() }
        doLast { actionMillis[path] = (System.nanoTime() - actionStarted.getValue(path)) / 1_000_000 }
    }
}

val observed = setOf(":generateGraphQL", ":compileJava")
val started = HashMap<String, Long>()
gradle.taskGraph.beforeTask { if (path in observed) started[path] = System.nanoTime() }
gradle.taskGraph.afterTask {
    if (path in observed && logFile != null) {
        val outcome = when {
            state.skipMessage == "FROM-CACHE" -> "FROM_CACHE"
            state.upToDate -> "UP_TO_DATE"
            state.skipped -> "SKIPPED"
            else -> "EXECUTED"
        }
        File(logFile).appendText("$scenario ${path.removePrefix(":")} $outcome ${(System.nanoTime() - started.getValue(path)) / 1_000_000} ${actionMillis.remove(path) ?: 0}\n")
    }
}
