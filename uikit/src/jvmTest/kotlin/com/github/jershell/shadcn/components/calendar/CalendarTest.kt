package com.github.jershell.shadcn.components.calendar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.containers.ShadcnUI
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CalendarTest {
    private val date = LocalDate(2026, 12, 17)

    @Test
    fun selectingTheSameDayTwiceOnlyHighlightsThatDay() = runComposeUiTest {
        lateinit var state: CalendarState
        setContent {
            ShadcnUI {
                state = rememberCalendarState(date, mode = CalendarSelectionMode.Range)
                Calendar(state)
            }
        }
        onNodeWithText("17").performClick()
        onNodeWithText("17").assertIsSelected().performClick()
        onAllNodes(isSelected()).assertCountEquals(1)
        onNodeWithText("17").assertIsSelected()
        runOnIdle { assertEquals(CalendarSelection.Range(date, date), state.selection) }
    }

    @Test
    fun changingBoundsClearsInvalidSelectionAndKeepsBrowsedMonth() = runComposeUiTest {
        var limit by mutableStateOf(14)
        lateinit var state: CalendarState
        setContent {
            ShadcnUI {
                val minDay = limit
                state = rememberCalendarState(LocalDate(2026, 11, 1), disabledDates = { it.day < minDay })
                Calendar(state)
            }
        }
        val original = runOnIdle { state.also { it.nextMonth() } }
        onNodeWithText("17").performClick()
        runOnIdle { limit = 18 }
        onNodeWithText("17").assertIsNotEnabled().assertIsNotSelected()
        runOnIdle {
            assertSame(original, state)
            assertEquals(LocalDate(2026, 12, 1), state.currentMonth)
            state.selectDay(LocalDate(2026, 12, 16))
            assertEquals(CalendarSelection.Single(), state.selection)
        }
        onNodeWithText("18").assertIsEnabled().performClick()
        runOnIdle { assertEquals(CalendarSelection.Single(LocalDate(2026, 12, 18)), state.selection) }
    }

    @Test
    fun samePredicateReadingSnapshotStateRefreshesDayCells() = runComposeUiTest {
        var blocked by mutableStateOf<LocalDate?>(null)
        val predicate: (LocalDate) -> Boolean = { it == blocked }
        setContent {
            ShadcnUI {
                Calendar(rememberCalendarState(date, disabledDates = predicate))
            }
        }
        onNodeWithText("17").assertIsEnabled()
        runOnIdle { blocked = date }
        onNodeWithText("17").assertIsNotEnabled()
        runOnIdle { blocked = null }
        onNodeWithText("17").assertIsEnabled()
    }

    @Test
    fun firstDayAndNamesUpdateWhileBrowsingWithoutMovingTheSelection() = runComposeUiTest {
        var config by mutableStateOf(CalendarDefaults())
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalCalendarDefaults provides config) {
                    Calendar(rememberCalendarState(date, CalendarSelection.Single(date)))
                }
            }
        }
        onNodeWithText("December").assertExists()
        runOnIdle {
            config = CalendarDefaults(
                locale = CalendarLocale.Default.copy(
                    firstDayOfWeek = DayOfWeek.MONDAY,
                    monthNames = { "Month ${it.ordinal + 1}" },
                ),
            )
        }
        onNodeWithText("Month 12").assertExists()
        onNodeWithText("17").assertIsSelected()
        val monday = onNodeWithText("Mo").getUnclippedBoundsInRoot()
        val sunday = onNodeWithText("Su").getUnclippedBoundsInRoot()
        assertTrue(monday.left < sunday.left)
    }

    @Test
    fun onlyDisabledEntriesAreRemovedFromMultipleSelection() = runComposeUiTest {
        val other = LocalDate(2026, 12, 19)
        lateinit var state: CalendarState
        var blocked by mutableStateOf<LocalDate?>(null)
        setContent {
            ShadcnUI {
                state = rememberCalendarState(
                    date,
                    CalendarSelection.Multiple(listOf(date, other)),
                    CalendarSelectionMode.Multiple,
                ) { it == blocked }
                Calendar(state)
            }
        }
        runOnIdle { blocked = date }
        onNodeWithText("17").assertIsNotSelected().assertIsNotEnabled()
        onNodeWithText("19").assertIsSelected()
        runOnIdle { assertEquals(CalendarSelection.Multiple(listOf(other)), state.selection) }
    }

    @Test
    fun strictRangeClearsCrossingAndDisablesUnreachableEndDatesInBothDirections() = runComposeUiTest {
        var strict by mutableStateOf(false)
        var blocked by mutableStateOf(date)
        lateinit var state: CalendarState
        setContent {
            ShadcnUI {
                state = rememberCalendarState(
                    date,
                    mode = CalendarSelectionMode.Range,
                    allowDisabledDatesInRange = !strict,
                    disabledDates = { it == blocked },
                )
                Calendar(state)
            }
        }
        onNodeWithText("16").performClick()
        onNodeWithText("18").performClick()
        onNodeWithText("16").assertIsSelected()
        onNodeWithText("18").assertIsSelected()
        runOnIdle { strict = true }
        onAllNodes(isSelected()).assertCountEquals(0)
        onNodeWithText("16").performClick()
        onNodeWithText("18").assertIsNotEnabled()
        onNodeWithText("15").assertIsEnabled().performClick()
        onNodeWithText("18").assertIsEnabled().performClick()
        onNodeWithText("16").assertIsNotEnabled()
        runOnIdle { blocked = LocalDate(2026, 12, 18) }
        onNodeWithText("16").assertIsEnabled()
        runOnIdle { assertEquals(CalendarSelection.Range(), state.selection) }
    }
}
