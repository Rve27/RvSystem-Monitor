package com.rve.systemmonitor.utils

import java.io.File

/**
 * Reads sysfs and procfs entries. Missing and unreadable files are the normal case here — a kernel
 * without a given node must yield null rather than an exception, so every read is contained.
 */
internal object Sysfs {

    fun text(path: String): String? = runCatching {
        File(path).takeIf { it.canRead() }?.readText()
    }.getOrNull()

    fun trimmedText(path: String): String? = text(path)?.trim()

    fun long(path: String): Long? = trimmedText(path)?.toLongOrNull()

    fun double(path: String): Double? = trimmedText(path)?.toDoubleOrNull()

    /** The first readable path, or null. Returns the path rather than its content so callers can cache the choice. */
    fun firstReadable(paths: List<String>): String? = paths.firstOrNull { path ->
        runCatching { File(path).canRead() }.getOrDefault(false)
    }

    /** Smallest and largest value of a whitespace-separated table, used for `scaling_available_frequencies`. */
    fun minMax(path: String): Pair<Long, Long>? {
        val values = text(path)?.split(WHITESPACE)?.mapNotNull { it.toLongOrNull() }.orEmpty()
        if (values.isEmpty()) return null
        return values.minOrNull()!! to values.maxOrNull()!!
    }

    private val WHITESPACE = Regex("\\s+")
}
