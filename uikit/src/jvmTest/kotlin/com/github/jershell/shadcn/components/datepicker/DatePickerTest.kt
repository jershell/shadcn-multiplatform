package com.github.jershell.shadcn.components.datepicker

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.components.calendar.CalendarDefaults
import com.github.jershell.shadcn.components.calendar.CalendarLocale
import com.github.jershell.shadcn.components.calendar.LocalCalendarDefaults
import com.github.jershell.shadcn.components.datetimepicker.DateTimePicker
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DatePickerTest {
    private val date = LocalDate(2026, 12, 17)
    private val time = LocalTime(12, 30, 45)

    private val custom = CalendarDefaults(
        locale = CalendarLocale.Default.copy(
            monthNames = { "Month ${it.ordinal + 1}" },
            shortWeekdayNames = { it.name },
        ),
        dateFormatter = datePickerFormatter(LocalDate.Formats.ISO),
    )

    @Test
    fun sharedFormatterAppliesToBothFieldsAndIndividualOverridesWin() = runComposeUiTest {
        var config by mutableStateOf(CalendarDefaults())
        setContent {
            ShadcnUI {
                CompositionLocalProvider(
                    LocalCalendarDefaults provides config,
                    LocalPickerPresentation provides PickerPresentation.BottomSheet(),
                ) {
                    Column {
                        DatePicker(date, {})
                        DateTimePicker(LocalDateTime(date, time), {})
                        DatePicker(
                            date, {},
                            locale = CalendarLocale.Default,
                            dateFormatter = datePickerFormatter(LocalDate.Formats.ISO),
                        )
                    }
                }
            }
        }
        onNodeWithText("Dec 17, 2026").assertIsDisplayed()
        onNodeWithText("17.12.2026").assertIsDisplayed()
        runOnIdle { config = custom.copy(dateFormatter = { "day ${it.day}" }) }
        onAllNodesWithText("day 17").assertCountEquals(2)
        onNodeWithText("2026-12-17").performClick()
        onNodeWithText("December").assertIsDisplayed()
        onNodeWithText("17").performClick()
        onAllNodesWithText("day 17").onLast().performClick()
        onNodeWithText("Month 12").assertIsDisplayed()
        onNodeWithText("MONDAY").assertExists()
    }

    @Test
    fun popupReflectsNewRestrictionsAndLocaleWhileOpen() = runComposeUiTest {
        var earliest by mutableStateOf(15)
        var config by mutableStateOf(CalendarDefaults())
        val calls = mutableListOf<LocalDate?>()
        var selected by mutableStateOf<LocalDate?>(date)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalCalendarDefaults provides config) {
                    val minDay = earliest
                    DatePicker(
                        selected,
                        onSelectedChange = {
                            calls.add(it)
                            selected = it
                        },
                        disabledDates = { it.day < minDay },
                    )
                }
            }
        }
        onNodeWithText("Dec 17, 2026").performClick()
        onNodeWithText("16").assertIsEnabled()
        runOnIdle {
            earliest = 18
            config = custom
        }
        onNodeWithText("Month 12").assertIsDisplayed()
        onNodeWithText("17").assertIsNotEnabled().assertIsNotSelected()
        onNodeWithText("16").assertIsNotEnabled().performTouchInput { click() }
        onNodeWithText("18").assertIsEnabled().performClick()
        onNodeWithText("Month 12").assertDoesNotExist()
        onNodeWithText("2026-12-18").assertIsDisplayed()
        runOnIdle { assertEquals(listOf(null, LocalDate(2026, 12, 18)), calls) }
    }

    @Test
    fun disabledSheetDayDoesNotCloseOrReportAChange() = runComposeUiTest {
        val calls = mutableListOf<LocalDate?>()
        var blocked by mutableStateOf<LocalDate?>(null)
        setContent {
            ShadcnUI {
                DatePicker(
                    date, { calls.add(it) },
                    presentation = PickerPresentation.BottomSheet(),
                    disabledDates = { it == blocked },
                )
            }
        }
        onNodeWithText("Dec 17, 2026").performClick()
        runOnIdle { blocked = LocalDate(2026, 12, 16) }
        onNodeWithText("16").assertIsNotEnabled().performTouchInput { click() }
        onNodeWithText("18").assertIsDisplayed().performClick()
        runOnIdle { assertEquals(listOf<LocalDate?>(LocalDate(2026, 12, 18)), calls) }
    }

    @Test
    fun dateTimeDraftCanBecomeInvalidAndBeCorrectedBeforeApplying() = runComposeUiTest {
        val apply = getString(Res.string.picker_apply)
        val original = LocalDateTime(date, time)
        var value by mutableStateOf(original)
        var blocked by mutableStateOf<LocalDate?>(null)
        setContent {
            ShadcnUI {
                DateTimePicker(value, { value = checkNotNull(it) }, disabledDates = { it == blocked })
            }
        }
        onNodeWithText("17.12.2026").performClick()
        onNodeWithText("16").performClick()
        onNodeWithText(apply).assertIsEnabled()
        runOnIdle { blocked = LocalDate(2026, 12, 16) }
        onNodeWithText("16").assertIsNotEnabled().assertIsNotSelected()
        onNodeWithText(apply).assertIsNotEnabled()
        runOnIdle { assertEquals(original, value) }
        onNodeWithText("15").performClick()
        onNodeWithText(apply).assertIsEnabled().performClick()
        runOnIdle { assertEquals(LocalDateTime(LocalDate(2026, 12, 15), time), value) }
    }

    @Test
    fun dateTimeClearsOnceEvenIfParentDoesNotImmediatelyAcknowledgeTheReset() = runComposeUiTest {
        val calls = mutableListOf<LocalDateTime?>()
        var limit by mutableStateOf(18)
        setContent {
            ShadcnUI {
                val lastDay = limit
                DateTimePicker(
                    LocalDateTime(date, time),
                    { calls.add(it) },
                    defaultDate = LocalDate(2026, 12, 1),
                    disabledDates = { it.day > lastDay },
                )
            }
        }
        onNodeWithText("12:30").performClick()
        runOnIdle { limit = 16 }
        onNodeWithText(getString(Res.string.picker_apply)).assertIsNotEnabled()
        runOnIdle { limit = 15 }
        onNodeWithText(getString(Res.string.dialog_cancel)).performClick()
        onNodeWithText(getString(Res.string.date_picker_placeholder)).assertIsDisplayed()
        runOnIdle { assertEquals(listOf<LocalDateTime?>(null), calls) }
    }

    @Test
    fun clearingAnUnavailableDateWhileEditingTimeCannotReplaceItWithTheDefaultDate() = runComposeUiTest {
        val apply = getString(Res.string.picker_apply)
        val fallback = LocalDate(2026, 12, 1)
        var value by mutableStateOf<LocalDateTime?>(LocalDateTime(date, time))
        var blocked by mutableStateOf<LocalDate?>(null)
        setContent {
            ShadcnUI {
                DateTimePicker(
                    value, { value = it },
                    defaultDate = fallback,
                    disabledDates = { it == blocked },
                )
            }
        }
        onNodeWithText("12:30").performClick()
        runOnIdle { blocked = date }
        onNodeWithText(apply).assertIsNotEnabled()
        runOnIdle { assertEquals(null, value) }
        onNodeWithText(getString(Res.string.dialog_cancel)).performClick()
        onNodeWithText(getString(Res.string.datetime_time)).performClick()
        onNodeWithText(apply).assertIsEnabled().performClick()
        runOnIdle { assertEquals(fallback, value?.date) }
    }
}
