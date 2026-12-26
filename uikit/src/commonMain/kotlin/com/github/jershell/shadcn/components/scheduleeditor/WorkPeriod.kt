package com.github.jershell.shadcn.components.scheduleeditor

internal const val MINUTES_IN_DAY = 24 * 60

const val WEEK_MINUTES = 7 * MINUTES_IN_DAY

/** Minutes from Monday 00:00. End is exclusive. A smaller end crosses Sunday, equal bounds span the week. */
data class WorkPeriod(
    val start: Int,
    val end: Int,
) {
    fun contains(minute: Int): Boolean =
        if (start < end) minute >= start && minute < end
        else minute >= start || minute < end

    internal fun overlaps(other: WorkPeriod): Boolean = contains(other.start) || other.contains(start)

    internal val durationMinutes: Int
        get() = if (end > start) end - start else WEEK_MINUTES - start + end
}
