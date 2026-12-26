package com.github.jershell.shadcn.components.timeticker

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.datetime.LocalTime

class TimeTickerTest {
    @Test
    fun nearestTimeCanCrossAnHourButSelectingAnHourKeepsIt() {
        val choices = TimeChoices(LocalTime(8, 41), LocalTime(10, 4), 15)
        assertEquals(LocalTime(10, 0), choices.closest(LocalTime(9, 59)))
        assertEquals(LocalTime(9, 45), choices.closestInHour(9, 59))
        assertEquals(LocalTime(9, 15), choices.closest(LocalTime(9, 7, 31)))
        assertEquals(LocalTime(9, 0), choices.closest(LocalTime(9, 7, 30)))
    }

    @Test
    fun minuteStepStartsAtTheHourAndRespectsPartialBoundaryHours() {
        val choices = TimeChoices(LocalTime(8, 41), LocalTime(10, 4), 15)
        assertEquals(listOf(8, 9, 10), choices.hours)
        assertEquals(listOf(45), choices.minutes.getValue(8))
        assertEquals(listOf(0, 15, 30, 45), choices.minutes.getValue(9))
        assertEquals(listOf(0), choices.minutes.getValue(10))
        assertEquals(LocalTime(8, 45), choices.closest(LocalTime(7, 0)))
        assertEquals(LocalTime(9, 30), choices.closest(LocalTime(9, 31)))
        assertEquals(LocalTime(10, 0), choices.closest(LocalTime(22, 59)))
    }

    @Test
    fun emptyRangesAndInvalidStepsAreRejected() {
        assertFailsWith<IllegalArgumentException> { TimeChoices(LocalTime(9, 0), LocalTime(8, 0), 1) }
        assertFailsWith<IllegalArgumentException> { TimeChoices(LocalTime(9, 1), LocalTime(9, 10), 15) }
        assertFailsWith<IllegalArgumentException> { TimeChoices(LocalTime(0, 0), LocalTime(23, 59), 0) }
    }
}
