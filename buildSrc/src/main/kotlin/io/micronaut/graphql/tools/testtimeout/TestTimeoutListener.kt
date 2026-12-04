package io.micronaut.graphql.tools.testtimeout

import org.gradle.api.GradleException
import org.gradle.api.logging.Logger
import org.gradle.api.tasks.testing.TestDescriptor
import org.gradle.api.tasks.testing.TestListener
import org.gradle.api.tasks.testing.TestResult
import java.time.Duration
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/** The system property that names the test task in the command line of its test JVM, so that the JVM can be found. */
const val TASK_PROPERTY = "graphql.tools.test.task"

/**
 * Watches for tests that run longer than [limit]. It logs the test name and attempts to stop the task's test JVM. A recorded
 * timeout remains available to [failOnTimeout] so the Gradle Test task also fails if stopping the worker did not fail it.
 * Gradle has no timeout per test, and the JUnit Platform has none for the Spock engine.
 */
class TestTimeoutListener(
    private val taskPath: String,
    private val limit: Duration,
    private val logger: Logger,
    private val stop: (String) -> Int = ::stopTestJvm,
    private val pollSeconds: Long = 5,
    private val nanoTime: () -> Long = System::nanoTime,
) : TestListener {
    private val tests = RunningTests(limit, nanoTime)
    private var scheduler: ScheduledExecutorService? = null

    @Synchronized
    override fun beforeSuite(suite: TestDescriptor) {
        if (scheduler == null) {
            scheduler = Executors.newSingleThreadScheduledExecutor { runnable -> Thread(runnable, "test-timeout-$taskPath").apply { isDaemon = true } }
                .also { it.scheduleWithFixedDelay(::check, pollSeconds, pollSeconds, TimeUnit.SECONDS) }
        }
    }

    @Synchronized
    override fun afterSuite(suite: TestDescriptor, result: TestResult) {
        if (suite.parent == null) {
            scheduler?.shutdownNow()
            scheduler = null
        }
    }

    override fun beforeTest(testDescriptor: TestDescriptor) {
        tests.started(idOf(testDescriptor), nameOf(testDescriptor))
    }

    override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {
        val runningFor = Duration.ofMillis(result.endTime - result.startTime)
        tests.finished(idOf(testDescriptor), runningFor)?.let { logTimeouts(listOf(it)) }
    }

    internal fun check() {
        val overdue = tests.takeOverdue()
        if (overdue.isEmpty()) {
            return
        }
        logTimeouts(overdue)
        val stopped = stop(taskPath)
        logger.error("TEST TIMEOUT: $taskPath: requested stopping $stopped test JVM(s).")
    }

    /** Fails the Test task if a timeout was recorded but the worker exit did not fail it first. */
    internal fun failOnTimeout() {
        val overdue = tests.timeouts()
        if (overdue.isEmpty()) {
            return
        }
        val names = overdue.joinToString { "'${it.name}' (${it.running.seconds}s)" }
        throw GradleException("TEST TIMEOUT: $taskPath: $names exceeded the per-test limit of ${limit.seconds}s.")
    }

    private fun logTimeouts(overdue: List<RunningTests.Overdue>) {
        overdue.forEach {
            logger.error("TEST TIMEOUT: $taskPath: '${it.name}' has run for ${it.running.seconds}s, over the limit of ${limit.seconds}s.")
        }
    }

    private fun idOf(test: TestDescriptor) = System.identityHashCode(test).toString() + ":" + nameOf(test)

    private fun nameOf(test: TestDescriptor) = "${test.className} > ${test.name}"
}

internal fun stopTestJvm(taskPath: String): Int {
    val marker = Regex("-D" + Regex.escape(TASK_PROPERTY) + "=" + Regex.escape(taskPath) + "(\\s|$)")
    val victims = ProcessHandle.current().descendants()
        .filter { process -> process.info().commandLine().map { marker.containsMatchIn(it) }.orElse(false) }
        .toList()
    victims.forEach { it.destroyForcibly() }
    return victims.size
}
