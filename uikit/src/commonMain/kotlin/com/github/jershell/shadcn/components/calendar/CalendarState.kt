package com.github.jershell.shadcn.components.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/**
 * State holder for a [Calendar].
 *
 * @param initialMonth The month currently displayed. The day is normalized to the first day of the month.
 * @param initialSelection Initial selection state.
 * @param mode Selection mode.
 * @param disabledDates Predicate that returns `true` for dates that cannot be selected.
 */
class CalendarState(
    initialMonth: LocalDate,
    initialSelection: CalendarSelection,
    val mode: CalendarSelectionMode,
    val disabledDates: (LocalDate) -> Boolean,
) {
    /** The month currently displayed. */
    var currentMonth: LocalDate by mutableStateOf(initialMonth.toMonthStart())

    /** The current selection. */
    var selection: CalendarSelection by mutableStateOf(initialSelection)

    /** When false, selecting a range cannot cross an unavailable day. */
    var allowDisabledDatesInRange: Boolean by mutableStateOf(true)

    private val validSelection by derivedStateOf {
        when (val current = selection) {
            is CalendarSelection.Single -> if (current.date?.let(disabledDates) == true) {
                CalendarSelection.Single()
            } else current
            is CalendarSelection.Multiple -> CalendarSelection.Multiple(current.dates.filterNot(disabledDates))
            is CalendarSelection.Range -> {
                val (start, end) = current
                val invalid = start?.let(disabledDates) == true || end?.let(disabledDates) == true ||
                    (!allowDisabledDatesInRange && start != null && end != null && lastAllowedDay(start, end) != end)
                if (invalid) CalendarSelection.Range() else current
            }
        }
    }

    @Composable
    internal fun ClearUnavailableSelection() {
        if (selection != validSelection) SideEffect { selection = validSelection }
    }

    internal fun allowedEndDates(first: LocalDate, last: LocalDate): ClosedRange<LocalDate>? {
        if (mode != CalendarSelectionMode.Range || allowDisabledDatesInRange) return null
        val range = validSelection as? CalendarSelection.Range ?: return null
        val start = range.start ?: return null
        if (range.end != null) return null
        return lastAllowedDay(start, minOf(first, start))..lastAllowedDay(start, maxOf(last, start))
    }

    private fun lastAllowedDay(from: LocalDate, to: LocalDate): LocalDate {
        val step = if (from < to) 1 else -1
        var day = from
        while (day != to) {
            val next = day.plus(step, DateTimeUnit.DAY)
            if (disabledDates(next)) break
            day = next
        }
        return day
    }

    /** Move to the previous month. */
    fun previousMonth() {
        currentMonth = currentMonth.minus(1, DateTimeUnit.MONTH)
    }

    /** Move to the next month. */
    fun nextMonth() {
        currentMonth = currentMonth.plus(1, DateTimeUnit.MONTH)
    }

    /** Display the given month, keeping the current year. */
    fun setMonth(month: Month) {
        currentMonth = LocalDate(currentMonth.year, month, 1)
    }

    /** Display the given year, keeping the current month. */
    fun setYear(year: Int) {
        currentMonth = LocalDate(year, currentMonth.month, 1)
    }

    /** Select or toggle a day, depending on the [mode]. */
    fun selectDay(day: LocalDate) {
        selection = validSelection
        if (disabledDates(day)) return
        selection = when (mode) {
            CalendarSelectionMode.Single -> CalendarSelection.Single(day)
            CalendarSelectionMode.Multiple -> toggleMultiple(day)
            CalendarSelectionMode.Range -> updateRange(day)
        }
    }

    private fun toggleMultiple(day: LocalDate): CalendarSelection.Multiple {
        val current = (selection as? CalendarSelection.Multiple)?.dates ?: emptyList()
        return if (current.contains(day)) {
            CalendarSelection.Multiple(current - day)
        } else {
            CalendarSelection.Multiple(current + day)
        }
    }

    private fun updateRange(day: LocalDate): CalendarSelection.Range {
        val current = selection as? CalendarSelection.Range
        return when {
            current == null || current.start == null -> CalendarSelection.Range(start = day, end = null)
            current.end != null -> CalendarSelection.Range(start = day)
            !allowDisabledDatesInRange && lastAllowedDay(current.start, day) != day -> current
            day < current.start -> {
                CalendarSelection.Range(start = day, end = current.start)
            }
            else -> CalendarSelection.Range(start = current.start, end = day)
        }
    }
}

/**
 * Creates and remembers a [CalendarState].
 *
 * @param initialMonth The month to display initially. Defaults to the current date.
 * @param initialSelection Initial selection state.
 * @param mode Selection mode.
 * @param disabledDates Predicate for disabled dates.
 */
@Composable
fun rememberCalendarState(
    initialMonth: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    initialSelection: CalendarSelection = CalendarSelection.Single(),
    mode: CalendarSelectionMode = CalendarSelectionMode.Single,
    disabledDates: (LocalDate) -> Boolean = { false },
): CalendarState = rememberCalendarState(initialMonth, initialSelection, mode, true, disabledDates)

/** When [allowDisabledDatesInRange] is false, every day between both endpoints must be available. */
@Composable
fun rememberCalendarState(
    initialMonth: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    initialSelection: CalendarSelection = CalendarSelection.Single(),
    mode: CalendarSelectionMode = CalendarSelectionMode.Single,
    allowDisabledDatesInRange: Boolean,
    disabledDates: (LocalDate) -> Boolean = { false },
): CalendarState {
    val currentDisabledDates = rememberUpdatedState(disabledDates)
    val state = remember(mode) {
        CalendarState(initialMonth, initialSelection, mode) { currentDisabledDates.value(it) }
    }
    state.allowDisabledDatesInRange = allowDisabledDatesInRange
    state.ClearUnavailableSelection()
    return state
}

private fun LocalDate.toMonthStart(): LocalDate = LocalDate(year, month, 1)
