package com.rve.systemmonitor.utils

/**
 * Cumulative `/proc/stat` counters in USER_HZ ticks, and the load delta they produce.
 * Split from the polling state so both halves stay testable on the JVM.
 */
object CpuTicksParser {

    /** Reported for a row that has no previous sample to diff against yet. */
    const val UNMEASURED = -1.0

    private const val COUNTER_FIELDS = 8
    private val BLANKS = Regex("\\s+")

    data class Ticks(
        val user: Long = 0,
        val nice: Long = 0,
        val system: Long = 0,
        val idle: Long = 0,
        val iowait: Long = 0,
        val irq: Long = 0,
        val softirq: Long = 0,
        val steal: Long = 0,
    ) {
        val total: Long get() = user + nice + system + idle + iowait + irq + softirq + steal
        val idleTotal: Long get() = idle + iowait
    }

    /** Index 0 holds the `cpu` aggregate, index `core + 1` holds `cpu<core>`. Null when the line is absent. */
    fun parse(text: String, cores: Int): Array<Ticks?>? {
        if (text.isBlank()) return null

        val parsed = arrayOfNulls<Ticks>(cores + 1)
        for (line in text.lineSequence()) {
            if (!line.startsWith("cpu")) continue

            val fields = line.trim().split(BLANKS)
            val index = if (fields[0] == "cpu") 0 else fields[0].removePrefix("cpu").toIntOrNull()?.plus(1) ?: continue
            if (index > cores) continue

            val counters = fields.drop(1).take(COUNTER_FIELDS).map { it.toLongOrNull() ?: 0L }
            parsed[index] = Ticks(
                user = counters.getOrElse(0) { 0L },
                nice = counters.getOrElse(1) { 0L },
                system = counters.getOrElse(2) { 0L },
                idle = counters.getOrElse(3) { 0L },
                iowait = counters.getOrElse(4) { 0L },
                irq = counters.getOrElse(5) { 0L },
                softirq = counters.getOrElse(6) { 0L },
                steal = counters.getOrElse(7) { 0L },
            )
        }
        return parsed
    }

    /**
     * Percent load per index. A row with no previous sample reports [UNMEASURED]; a row the current
     * sample lost entirely stays 0.0, so it reads as idle rather than missing.
     */
    fun loadsBetween(previous: Array<Ticks?>?, current: Array<Ticks?>): DoubleArray {
        val loads = DoubleArray(current.size)
        for (index in current.indices) {
            val now = current[index] ?: continue
            val before = previous?.getOrNull(index)
            if (before == null) {
                loads[index] = UNMEASURED
                continue
            }

            val totalDelta = (now.total - before.total).coerceAtLeast(0L)
            val idleDelta = (now.idleTotal - before.idleTotal).coerceAtLeast(0L)
            loads[index] = if (totalDelta > 0L) {
                ((totalDelta - idleDelta) * 100.0 / totalDelta).coerceIn(0.0, 100.0)
            } else {
                0.0
            }
        }
        return loads
    }
}
