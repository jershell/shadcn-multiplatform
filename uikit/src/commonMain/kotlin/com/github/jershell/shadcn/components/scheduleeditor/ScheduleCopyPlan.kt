package com.github.jershell.shadcn.components.scheduleeditor

internal data class ScheduleCopyPlan(
    val target: WorkPeriod,
    val periods: List<WorkPeriod>,
    val replaced: List<WorkPeriod>,
)

internal fun planNextDayCopy(
    periods: List<WorkPeriod>,
    source: WorkPeriod,
    canStore: (List<WorkPeriod>) -> Boolean,
): ScheduleCopyPlan? {
    val duration = source.durationMinutes
    if (duration >= WEEK_MINUTES) return null

    val extend = duration >= MINUTES_IN_DAY
    val target = if (duration + MINUTES_IN_DAY >= WEEK_MINUTES) {
        WorkPeriod(0, WEEK_MINUTES)
    } else {
        val start = if (extend) source.start else (source.start + MINUTES_IN_DAY) % WEEK_MINUTES
        val end = source.end + MINUTES_IN_DAY
        WorkPeriod(start, if (end > WEEK_MINUTES) end - WEEK_MINUTES else end)
    }
    val others = periods.filterNot { it == source }
    if (others.any { it.start == target.start && it.durationMinutes == target.durationMinutes }) return null

    val required = if (extend) listOf(target) else listOf(source, target)
    if (!canStore(required)) return null
    val replaced = others.filter { it.overlaps(target) }.toMutableList()
    val base = if (extend) others else periods
    var result = base - replaced + target
    if (!canStore(result)) {
        replaced += others.filter { it !in replaced && !canStore(required + it) }
        result = base - replaced + target
        if (!canStore(result)) return null
    }
    return ScheduleCopyPlan(target, result, replaced.sortedBy { it.start })
}
