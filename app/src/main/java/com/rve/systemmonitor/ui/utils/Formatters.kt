package com.rve.systemmonitor.ui.utils

import java.util.Locale

fun formatRate(bytesPerSecond: Long): String {
    val value = bytesPerSecond.toDouble()
    return when {
        value >= 1_073_741_824.0 -> "${String.format(Locale.getDefault(), "%.2f", value / 1_073_741_824.0)} GB/s"
        value >= 1_048_576.0 -> "${String.format(Locale.getDefault(), "%.2f", value / 1_048_576.0)} MB/s"
        value >= 1_024.0 -> "${String.format(Locale.getDefault(), "%.1f", value / 1_024.0)} KB/s"
        else -> "$bytesPerSecond B/s"
    }
}

fun formatBytes(bytes: Long): String {
    val value = bytes.toDouble()
    return when {
        value >= 1_073_741_824.0 -> "${String.format(Locale.getDefault(), "%.2f", value / 1_073_741_824.0)} GB"
        value >= 1_048_576.0 -> "${String.format(Locale.getDefault(), "%.2f", value / 1_048_576.0)} MB"
        value >= 1_024.0 -> "${String.format(Locale.getDefault(), "%.1f", value / 1_024.0)} KB"
        else -> "$bytes B"
    }
}

fun formatMBps(mbPerSec: Double): String = "${String.format(Locale.getDefault(), "%.1f", mbPerSec)} MB/s"

fun formatMbps(mbPerSec: Double): String = "${String.format(Locale.getDefault(), "%.1f", mbPerSec * 8.0)} Mbps"
