package com.github.jershell.shadcn.components.picker

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.components.datepicker.DatePicker
import com.github.jershell.shadcn.components.datetimepicker.DateTimePicker
import com.github.jershell.shadcn.components.scheduleeditor.ScheduleEditor
import com.github.jershell.shadcn.components.scheduleeditor.WorkPeriod
import com.github.jershell.shadcn.components.select.Select
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.*
import com.github.jershell.shadcn.models.DataItem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PickerPresentationTest {
    private val options = listOf(
        DataItem(1, "Tea", 1),
        DataItem(2, "Coffee", 2),
        DataItem(3, "Water", 3, enabled = false),
    )

    @Test
    fun multiSelectStaysOpenUntilDismissed() = runComposeUiTest {
        var selection by mutableStateOf(emptySet<Int>())
        val close = getString(Res.string.drawer_close)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    Select(options, selection, { selection = it }, multiple = true, placeholder = "Drinks")
                }
            }
        }
        onNodeWithText("Drinks").performClick()
        onNodeWithText("Water").assertIsNotEnabled()
        onNodeWithText("Tea").performClick()
        onNodeWithText("Coffee").performClick()
        runOnIdle { assertEquals(setOf(1, 2), selection) }
        onNodeWithContentDescription(close).performClick()
        onNodeWithText("Water").assertDoesNotExist()
        onNodeWithText("Tea, Coffee").assertIsDisplayed()
    }

    @Test
    fun aSheetWithEveryDismissGestureDisabledStillHasAnExit() = runComposeUiTest {
        val locked = PickerPresentation.BottomSheet(
            showCloseButton = false,
            dismissOnSwipe = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        )
        setContent {
            ShadcnUI {
                Select(options, emptySet(), {}, multiple = true, placeholder = "Drinks", presentation = locked)
            }
        }
        onNodeWithText("Drinks").performClick()
        onNodeWithText(getString(Res.string.picker_done)).performClick()
        onNodeWithText("Tea").assertDoesNotExist()
        onNodeWithText("Drinks").assertIsDisplayed()
    }

    @Test
    fun singleSelectHonorsPerFieldOverrideAndClosesOnPick() = runComposeUiTest {
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            ShadcnUI {
                Select(
                    items = options,
                    selected = selection,
                    onSelectedChange = { selection = it },
                    placeholder = "Drinks",
                    presentation = PickerPresentation.BottomSheet(showCloseButton = false),
                )
            }
        }
        onNodeWithText("Drinks").performClick()
        onNodeWithContentDescription(getString(Res.string.drawer_close)).assertDoesNotExist()
        onNodeWithText("Coffee").performClick()
        onNodeWithText("Water").assertDoesNotExist()
        runOnIdle { assertEquals(setOf(2), selection) }
    }

    @Test
    fun datePickerUsesTheSelectedMonthAndClosesOnReselection() = runComposeUiTest {
        val date = LocalDate(2025, 6, 17)
        val close = getString(Res.string.drawer_close)
        var calls = 0
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    DatePicker(date, { calls++ }, dateFormatter = { it.toString() })
                }
            }
        }
        onNodeWithText(date.toString()).performClick()
        onNodeWithContentDescription(close).assertIsDisplayed()
        onNodeWithText("17").performClick()
        onNodeWithContentDescription(close).assertDoesNotExist()
        runOnIdle { assertEquals(0, calls) }
    }

    @Test
    fun sheetDiscardsTheDraftOnCloseAndCommitsOnlyOnApply() = runComposeUiTest {
        val original = LocalDateTime(2026, 12, 9, 12, 30)
        var value by mutableStateOf<LocalDateTime?>(original)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    DateTimePicker(value, { value = it })
                }
            }
        }
        onNodeWithText("12:30").performClick()
        onNodeWithText("31").performClick()
        onNodeWithContentDescription(getString(Res.string.drawer_close)).performClick()
        runOnIdle { assertEquals(original, value) }
        onNodeWithText("09.12.2026").performClick()
        onNodeWithText("17").performClick()
        onNodeWithText(getString(Res.string.picker_apply)).performClick()
        runOnIdle { assertEquals(LocalDateTime(2026, 12, 17, 12, 30), value) }
    }

    @Test
    fun nestedDaySelectionKeepsTheIntervalEditorOpen() = runComposeUiTest {
        val monday = getString(Res.string.day_mon_short)
        val tuesday = getString(Res.string.day_tue_short)
        val edit = getString(Res.string.schedule_edit_period)
        val apply = getString(Res.string.picker_apply)
        val period = WorkPeriod(60, 120)
        var periods by mutableStateOf(listOf(period))
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    ScheduleEditor(periods, { periods = it })
                }
            }
        }
        onNodeWithContentDescription("$monday 01:00").performClick()
        onNodeWithContentDescription(edit).performClick()
        onNodeWithContentDescription(getString(Res.string.schedule_end_day)).performClick()
        onAllNodesWithText(tuesday).onLast().performClick()
        onNodeWithText(apply).assertIsDisplayed().performClick()
        runOnIdle { assertEquals(listOf(WorkPeriod(60, 1440 + 120)), periods) }
    }
}
