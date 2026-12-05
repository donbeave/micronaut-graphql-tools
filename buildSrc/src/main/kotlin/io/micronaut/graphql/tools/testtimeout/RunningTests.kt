package io.micronaut.graphql.tools.testtimeout

import java.time.Duration

/** The tests that run now, and which of them ran longer than [limit]. */
class RunningTests(private val limit: Duration, private val nanoTime: () -> Long = System::nanoTime) {
    data class Overdue(val name: String, val running: Duration)

    private class Entry(val name: String, val startedAt: Long)

    private val lock = Any()
    private val running = LinkedHashMap<String, Entry>()
    private val timedOut = LinkedHashMap<String, Overdue>()

    fun started(id: String, name: String) {
        synchronized(lock) {
            running[id] = Entry(name, nanoTime())
        }
    }

    /** Finishes a test and records it if it completed after [limit]. */
    fun finished(id: String, runningFor: Duration): Overdue? = synchronized(lock) {
        val entry = running.remove(id) ?: return@synchronized null
        overdue(entry, runningFor)?.also { timedOut[id] = it }
    }

    /** Tests that crossed [limit] while still running, longest first. Each leaves the list once. */
    fun takeOverdue(): List<Overdue> = synchronized(lock) {
        val now = nanoTime()
        val overdue = running.entries.mapNotNull { (id, entry) ->
            overdue(entry, Duration.ofNanos(now - entry.startedAt))?.let { id to it }
        }
        overdue.forEach { (id, test) ->
            running.remove(id)
            timedOut[id] = test
        }
        overdue.map { it.second }.sortedByDescending { it.running }
    }

    /** Timeout reports remain available so the Test task can fail even if no worker was stopped. */
    fun timeouts(): List<Overdue> = synchronized(lock) { timedOut.values.toList() }

    private fun overdue(entry: Entry, runningFor: Duration): Overdue? {
        return if (runningFor > limit) Overdue(entry.name, runningFor) else null
    }
}
