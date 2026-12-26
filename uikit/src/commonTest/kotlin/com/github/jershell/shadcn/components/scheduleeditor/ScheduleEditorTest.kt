package com.github.jershell.shadcn.components.scheduleeditor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScheduleEditorTest {
    private val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    @Test
    fun copyMovesExactlyOneDayAcrossSundayAndKeepsMinutes() {
        val saturday = WorkPeriod(5 * 1440 + 937, 6 * 1440 + 252)
        val sunday = WorkPeriod(6 * 1440 + 937, 252)
        val monday = WorkPeriod(937, 1440 + 252)
        assertEquals(sunday, planNextDayCopy(listOf(saturday), saturday) { true }?.target)
        assertEquals(monday, planNextDayCopy(listOf(sunday), sunday) { true }?.target)
        assertNull(planNextDayCopy(listOf(sunday, monday), sunday) { true })
    }

    @Test
    fun midnightAtTheEndOfSundayIsTheSameAsTheStartOfMonday() {
        val saturday = WorkPeriod(5 * 1440 + 937, 6 * 1440)
        val sunday = WorkPeriod(6 * 1440 + 937, 0)
        assertNull(planNextDayCopy(listOf(saturday, sunday), saturday) { true })
        assertEquals(WorkPeriod(937, 1440), planNextDayCopy(listOf(sunday), sunday) { true }?.target)
    }

    @Test
    fun longShiftGrowsOneDayAcrossTheWeekAndOnlyReplacesConflicts() {
        val source = WorkPeriod(5 * 1440 + 937, 6 * 1440 + 1000)
        val conflict = WorkPeriod(450, 600)
        val later = WorkPeriod(1200, 1300)
        val plan = assertNotNull(planNextDayCopy(listOf(conflict, later, source), source) { true })
        assertEquals(WorkPeriod(source.start, 1000), plan.target)
        assertEquals(listOf(conflict), plan.replaced)
        assertEquals(listOf(later, plan.target), plan.periods)
    }

    @Test
    fun extendingStopsAtAFullWeek() {
        val source = WorkPeriod(400, 6 * 1440 + 800)
        val full = WorkPeriod(0, WEEK_MINUTES)
        assertEquals(full, planNextDayCopy(listOf(source), source) { true }?.target)
        assertNull(planNextDayCopy(listOf(full), full) { true })
        assertNull(planNextDayCopy(listOf(WorkPeriod(400, 400)), WorkPeriod(400, 400)) { true })
    }

    @Test
    fun minuteDraftPreservesMidnightAndFullWeek() {
        val fullWeek = SchedulePeriodDraft(WorkPeriod(0, WEEK_MINUTES))
        assertEquals(0, fullWeek.startDay)
        assertEquals(6, fullWeek.endDay)
        assertEquals("2400", fullWeek.endTime.text.toString())
        assertFalse(fullWeek.changed)
        assertEquals(WorkPeriod(0, WEEK_MINUTES), fullWeek.period())
        fullWeek.endTime.edit { replace(0, length, "2358") }
        assertEquals(WorkPeriod(0, WEEK_MINUTES - 2), fullWeek.period())
        assertTrue(fullWeek.changed)
    }

    @Test
    fun editingTheStartPreservesTheExactEndIncludingBothSundayMidnightEncodings() {
        for (end in listOf(1439, 1440)) {
            val draft = SchedulePeriodDraft(WorkPeriod(540, end))
            draft.startTime.edit { replace(0, length, "0915") }
            assertEquals(WorkPeriod(555, end), draft.period())
        }
        for (end in listOf(0, WEEK_MINUTES)) {
            val draft = SchedulePeriodDraft(WorkPeriod(WEEK_MINUTES - 120, end))
            assertEquals(6, draft.endDay)
            assertEquals("2400", draft.endTime.text.toString())
            draft.startTime.edit { replace(0, length, "0000") }
            assertEquals(WorkPeriod(6 * MINUTES_IN_DAY, end), draft.period())
            draft.startDay = 0
            assertEquals(WEEK_MINUTES, draft.period()?.durationMinutes)
        }
    }

    @Test
    fun endOfDayAndLastMinuteCanBeEnteredSeparately() {
        val draft = SchedulePeriodDraft(WorkPeriod(0, 720))
        draft.endTime.edit { replace(0, length, "2359") }
        assertEquals(WorkPeriod(0, 1439), draft.period())
        draft.endTime.edit { replace(0, length, "2400") }
        assertEquals(WorkPeriod(0, 1440), draft.period())
        draft.startTime.edit { replace(0, length, "2359") }
        assertEquals(WorkPeriod(1439, 1440), draft.period())
        draft.startTime.edit { replace(0, length, "2400") }
        assertNull(draft.startMinutes)
        assertNull(draft.period())
    }

    @Test
    fun minuteSegmentsInTheSameHalfHourKeepBothOwnersAndTheirGap() {
        val rows = scheduleRows(listOf(WorkPeriod(937, 1440 + 242), WorkPeriod(1440 + 253, 1440 + 265)), days)
        assertEquals(937, rows[0].single().start)
        assertEquals(listOf(0, 1), rows[1].map { it.owner })
        assertEquals(listOf(0 to 242, 253 to 265), rows[1].map { it.start to it.end })
    }

    @Test
    fun rejectsMalformedAndReversedTimesInsteadOfWrappingTheWeek() {
        val draft = SchedulePeriodDraft(WorkPeriod(570, 1110))
        for (invalid in listOf("", "09", "2401", "2500", "1260", "0930", "0915")) {
            draft.endTime.edit { replace(0, length, invalid) }
            assertNull(draft.period(), invalid)
        }
        draft.endDay = 1
        assertEquals(WorkPeriod(570, 1440 + 555), draft.period())
    }

    @Test
    fun sundayNightUsesMondayMinutesAndDetectsOverlapsOnEitherSide() {
        val draft = SchedulePeriodDraft(WorkPeriod(WEEK_MINUTES - 120, 240))
        draft.startTime.edit { replace(0, length, "2203") }
        draft.endTime.edit { replace(0, length, "0417") }
        val updated = checkNotNull(draft.period())
        assertEquals(WorkPeriod(WEEK_MINUTES - 117, 257), updated)
        assertTrue(updated.overlaps(WorkPeriod(256, 500)))
        assertTrue(updated.overlaps(WorkPeriod(WEEK_MINUTES - 140, WEEK_MINUTES - 115)))
        assertFalse(updated.overlaps(WorkPeriod(257, 500)))
    }

    @Test
    fun overnightShiftHasOneLabelOnItsLongerPart() {
        val rows = scheduleRows(listOf(WorkPeriod(930, 1440 + 240)), days)
        val monday = rows[0].single()
        val tuesday = rows[1].single()
        assertEquals("Mon 15:30 – Tue 04:00", monday.label)
        assertNull(tuesday.label)
        assertEquals(monday.owner, tuesday.owner)
    }

    @Test
    fun longestPartCanBeAfterTheWeekBoundary() {
        val rows = scheduleRows(listOf(WorkPeriod(WEEK_MINUTES - 60, 480)), days)
        assertEquals("Sun 23:00 – Mon 08:00", rows.first().single().label)
        assertNull(rows.last().single().label)
    }

    @Test
    fun equallyLongDaysDoNotRepeatTheLabel() {
        val rows = scheduleRows(listOf(WorkPeriod(930, 3 * 1440 + 240)), days)
        assertEquals(listOf("Mon 15:30 – Thu 04:00"), rows.flatten().mapNotNull { it.label })
        assertEquals("Mon 15:30 – Thu 04:00", rows[1].single().label)
    }

    @Test
    fun sameDayKeepsItsExactTimesWithoutDayNames() {
        val rows = scheduleRows(listOf(WorkPeriod(545, 1097), WorkPeriod(WEEK_MINUTES - 120, 0)), days)
        assertEquals("09:05 – 18:17", rows.first().single().label)
        assertEquals("22:00 – 24:00", rows.last().single().label)
        assertEquals("00:00 – 23:59", scheduleRows(listOf(WorkPeriod(0, 1439)), days).first().single().label)
    }
}
