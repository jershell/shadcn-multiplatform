package com.github.jershell.shadcn.components.calendar

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarRangeTest {
    private val first = LocalDate(2026, 12, 30)
    private val blocked = LocalDate(2027, 1, 1)
    private val last = LocalDate(2027, 1, 2)

    private fun calendar() = CalendarState(first, CalendarSelection.Range(), CalendarSelectionMode.Range) {
        it == blocked
    }

    @Test
    fun defaultRangeChecksOnlyEndpoints() {
        val state = calendar()
        state.selectDay(last)
        state.selectDay(blocked)
        assertEquals(CalendarSelection.Range(last), state.selection)
        state.selectDay(first)
        assertEquals(CalendarSelection.Range(first, last), state.selection)
    }

    @Test
    fun strictRangeCannotCrossBlockedDateInEitherDirection() {
        for ((start, end) in listOf(first to last, last to first)) {
            val state = calendar()
            state.allowDisabledDatesInRange = false
            state.selectDay(start)
            state.selectDay(end)
            assertEquals(CalendarSelection.Range(start), state.selection)
            state.selectDay(start)
            assertEquals(CalendarSelection.Range(start, start), state.selection)
        }
    }
}
