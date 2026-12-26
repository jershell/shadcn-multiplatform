package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.components.calendar.LocalCalendarDefaults
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.components.datepicker.DatePicker
import com.github.jershell.shadcn.components.datepicker.datePickerFormatter
import com.github.jershell.shadcn.components.field.Field
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_an_externally_provided_date_picking_another_one
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_birthday
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_closeonselect_false_browse_the_calendar_without
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_datepickerformatter_localdate_formats_iso_the_tr
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_default
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_initial_value_comes_from_outside_the_trigger_ref
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_iso_date
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_keep_open
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_kotlinx_datetime_formatter
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_multiple_picks
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_pick_a_date_the_popover_closes_on_selection_the
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_preselected
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_selected_x
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_selected_x_2
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_selected_x_3
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period_description
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period_end
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period_error
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period_limit
import com.github.jershell.shadcn.demoapp.generated.resources.date_picker_period_start
import com.github.jershell.shadcn.theme.BaseTokens
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun DemoDatePicker() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DemoSection(
            title = stringResource(Res.string.date_picker_period),
            description = stringResource(Res.string.date_picker_period_description),
        ) {
            CompositionLocalProvider(LocalCalendarDefaults provides demoCalendarDefaults) {
                DemoDateRange()
            }
        }

        DemoSection(
            title = stringResource(Res.string.date_picker_default),
            description = stringResource(Res.string.date_picker_pick_a_date_the_popover_closes_on_selection_the),
        ) {
            var date by remember { mutableStateOf<LocalDate?>(null) }
            DatePicker(
                selected = date,
                onSelectedChange = { date = it },
            )
            val selectedDate1 = date
            if (selectedDate1 != null) {
                P(stringResource(Res.string.date_picker_selected_x, selectedDate1))
            }
        }

        DemoSection(
            title = stringResource(Res.string.date_picker_preselected),
            description = stringResource(Res.string.date_picker_an_externally_provided_date_picking_another_one),
        ) {
            var date by remember { mutableStateOf<LocalDate?>(LocalDate(1990, 6, 12)) }
            DatePicker(
                selected = date,
                onSelectedChange = { date = it },
                placeholder = stringResource(Res.string.date_picker_birthday),
            )
            Muted(stringResource(Res.string.date_picker_initial_value_comes_from_outside_the_trigger_ref))
        }

        DemoSection(
            title = stringResource(Res.string.date_picker_keep_open),
            description = stringResource(Res.string.date_picker_closeonselect_false_browse_the_calendar_without),
        ) {
            var date by remember { mutableStateOf<LocalDate?>(null) }
            DatePicker(
                selected = date,
                onSelectedChange = { date = it },
                closeOnSelect = false,
                placeholder = stringResource(Res.string.date_picker_multiple_picks),
            )
            val selectedDate_2 = date
            if (selectedDate_2 != null) {
                P(stringResource(Res.string.date_picker_selected_x_2, selectedDate_2))
            }
        }

        DemoSection(
            title = stringResource(Res.string.date_picker_kotlinx_datetime_formatter),
            description = stringResource(Res.string.date_picker_datepickerformatter_localdate_formats_iso_the_tr),
        ) {
            var date by remember { mutableStateOf<LocalDate?>(null) }
            DatePicker(
                selected = date,
                onSelectedChange = { date = it },
                dateFormatter = datePickerFormatter(LocalDate.Formats.ISO),
                placeholder = stringResource(Res.string.date_picker_iso_date),
            )
            val selectedDate_3 = date
            if (selectedDate_3 != null) {
                P(stringResource(Res.string.date_picker_selected_x_3, selectedDate_3))
            }
        }

        CodeUsage(
            markdown = """
                ```kotlin
                import androidx.compose.foundation.layout.Column
                import androidx.compose.runtime.*
                import com.github.jershell.shadcn.components.calendar.CalendarDefaults
                import com.github.jershell.shadcn.components.calendar.CalendarLocale
                import com.github.jershell.shadcn.components.calendar.LocalCalendarDefaults
                import com.github.jershell.shadcn.components.datepicker.DatePicker
                import com.github.jershell.shadcn.components.datepicker.datePickerFormatter
                import kotlinx.datetime.DayOfWeek
                import kotlinx.datetime.LocalDate

                @Composable
                fun DatePickerExample() {
                    var start by remember { mutableStateOf<LocalDate?>(null) }
                    var end by remember { mutableStateOf<LocalDate?>(null) }
                    val defaults = CalendarDefaults(
                        locale = CalendarLocale.Default.copy(firstDayOfWeek = DayOfWeek.MONDAY),
                        dateFormatter = datePickerFormatter(LocalDate.Formats.ISO),
                    )
                    CompositionLocalProvider(LocalCalendarDefaults provides defaults) {
                        Column {
                            DatePicker(start, { start = it })
                            DatePicker(
                                end, { end = it },
                                disabledDates = { day -> start?.let { day < it } == true },
                            )
                        }
                    }
                }
                ```
            """,
        )
    }
}

@Composable
private fun DemoDateRange() {
    var start by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 14)) }
    var end by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 18)) }
    var limitEnd by remember { mutableStateOf(true) }
    val first = start
    val last = end
    val invalid = !limitEnd && first != null && last != null && last < first
    Checkbox(limitEnd, { limitEnd = it }, label = stringResource(Res.string.date_picker_period_limit))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token16),
        verticalArrangement = Arrangement.spacedBy(BaseTokens.token8),
    ) {
        Field(label = stringResource(Res.string.date_picker_period_start), modifier = Modifier.width(BaseTokens.token288)) {
            DatePicker(start, { start = it })
        }
        Field(
            label = stringResource(Res.string.date_picker_period_end),
            modifier = Modifier.width(BaseTokens.token288),
            isInvalid = invalid,
            error = if (invalid) stringResource(Res.string.date_picker_period_error) else null,
        ) {
            DatePicker(
                end, { end = it },
                disabledDates = { limitEnd && first != null && it < first },
            )
        }
    }
}

@Composable
private fun DemoSection(
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        H4(title)
        P(description)
        content()
    }
}
