package com.github.jershell.shadcn.components.datetimepicker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.*
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalTestApi::class)
class DateTimePickerTest {
    @Test
    fun changingOnlyTheDayKeepsTimeOffTheWheelStepIncludingFractions() = runComposeUiTest {
        val time = LocalTime(9, 59, 43, 123456789)
        var dateTime by mutableStateOf(LocalDateTime(LocalDate(2026, 12, 9), time))
        setContent {
            ShadcnUI {
                DateTimePicker(dateTime, { dateTime = checkNotNull(it) }, minuteStep = 15)
            }
        }
        onNodeWithText("09.12.2026").performClick()
        onNodeWithText("17").performClick()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(LocalDate(2026, 12, 17), time), dateTime) }
    }

    @Test
    fun applyingTimeKeepsAnExternalDateUpdate() = runComposeUiTest {
        var dateTime by mutableStateOf(LocalDateTime(2026, 12, 9, 12, 30))
        setContent {
            ShadcnUI {
                DateTimePicker(dateTime, { dateTime = checkNotNull(it) })
            }
        }
        onNodeWithText("12:30").performClick()
        onNodeWithText("31").performClick()
        runOnIdle { dateTime = LocalDateTime(2026, 12, 10, 12, 30) }
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(2026, 12, 10, 12, 31), dateTime) }
    }

    @Test
    fun changingTimeAndDateIsTransactionalAndBothCanBeCleared() = runComposeUiTest {
        val original = LocalDateTime(2026, 12, 9, 12, 30)
        var dateTime by mutableStateOf<LocalDateTime?>(original)
        setContent {
            ShadcnUI {
                DateTimePicker(value = dateTime, onValueChange = { dateTime = it })
            }
        }
        onNodeWithText("12:30").performClick()
        onNodeWithText("31").performClick()
        onNodeWithText(getString(Res.string.dialog_cancel)).performClick()
        runOnIdle { assertEquals(original, dateTime) }
        onNodeWithText("12:30").performClick()
        onNodeWithText("13").performClick()
        onNodeWithText("31").performClick()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        onNodeWithText("13:31").assertIsDisplayed()
        onNodeWithText("09.12.2026").performClick()
        onNodeWithText("17").performClick()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(2026, 12, 17, 13, 31), dateTime) }
        onNodeWithContentDescription(getString(Res.string.datetime_clear)).performClick()
        runOnIdle { assertNull(dateTime) }
    }

    @Test
    fun scrollingToTheLastMinuteUpdatesTheValueWithoutChangingTheDate() = runComposeUiTest {
        val start = LocalDateTime(2026, 12, 31, 23, 0)
        var dateTime by mutableStateOf<LocalDateTime?>(start)
        setContent {
            ShadcnUI {
                DateTimePicker(value = dateTime, onValueChange = { dateTime = it })
            }
        }
        onNodeWithText("23:00").performClick()
        onNodeWithContentDescription(getString(Res.string.time_ticker_minutes)).performScrollToIndex(59)
        waitForIdle()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(2026, 12, 31, 23, 59), dateTime) }
    }

    @Test
    fun choosingTimeFirstUsesTheDefaultDayAndRestrictsMinutes() = runComposeUiTest {
        var dateTime by mutableStateOf<LocalDateTime?>(null)
        setContent {
            ShadcnUI {
                DateTimePicker(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    defaultDate = LocalDate(2026, 2, 28),
                    defaultTime = LocalTime(23, 59),
                    minTime = LocalTime(8, 15),
                    maxTime = LocalTime(9, 10),
                    minuteStep = 5,
                )
            }
        }
        onNodeWithText(getString(Res.string.datetime_time)).performClick()
        onNodeWithText("15").assertDoesNotExist()
        onNodeWithText("05").performClick()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(2026, 2, 28, 9, 5), dateTime) }
    }
}
