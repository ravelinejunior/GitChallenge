package com.raveline.gitclonemindera.ui.util

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale

fun Int.toCompactCount(): String = when {
    this < 1_000 -> toString()
    this < 1_000_000 -> String.format(Locale.US, "%.1fk", this / 1_000.0).removeTrailingZero()
    else -> String.format(Locale.US, "%.1fM", this / 1_000_000.0).removeTrailingZero()
}

private fun String.removeTrailingZero(): String = replace(".0", "")

fun Instant?.toRelativeUpdatedLabel(now: Instant = Instant.now()): String {
    if (this == null) return "—"
    val minutes = ChronoUnit.MINUTES.between(this, now).coerceAtLeast(0)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 60 * 24 -> "${minutes / 60}h ago"
        minutes < 60 * 24 * 30 -> "${minutes / (60 * 24)}d ago"
        minutes < 60 * 24 * 365 -> "${minutes / (60 * 24 * 30)}mo ago"
        else -> "${minutes / (60 * 24 * 365)}y ago"
    }
}
