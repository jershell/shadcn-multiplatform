package com.github.jershell.shadcn.components.datetimepicker

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.github.jershell.shadcn.components.button.*
import com.github.jershell.shadcn.components.calendar.Calendar
import com.github.jershell.shadcn.components.calendar.CalendarLocale
import com.github.jershell.shadcn.components.calendar.CalendarSelection
import com.github.jershell.shadcn.components.calendar.LocalCalendarDefaults
import com.github.jershell.shadcn.components.calendar.rememberCalendarState
import com.github.jershell.shadcn.components.datepicker.datePickerFormatter
import com.github.jershell.shadcn.components.picker.PickerDialog
import com.github.jershell.shadcn.components.timeticker.TimeChoices
import com.github.jershell.shadcn.components.timeticker.TimeTicker
import com.github.jershell.shadcn.components.timeticker.twoDigits
import com.github.jershell.shadcn.generated.resources.*
import com.github.jershell.shadcn.theme.BaseTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.char
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource

private val shortDate = datePickerFormatter {
    day()
    char('.')
    monthNumber()
    char('.')
    year()
}

private enum class PickerPart { Date, Time }

/** Date and time are edited independently. Only Apply commits a draft to the caller. */
@Composable
fun DateTimePicker(
    value: LocalDateTime?,
    onValueChange: (LocalDateTime?) -> Unit,
    modifier: Modifier = Modifier,
    locale: CalendarLocale = LocalCalendarDefaults.current.locale,
    defaultDate: LocalDate = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault()),
    defaultTime: LocalTime = LocalTime(0, 0),
    minTime: LocalTime = LocalTime(0, 0),
    maxTime: LocalTime = LocalTime(23, 59),
    minuteStep: Int = 1,
    enabled: Boolean = true,
    clearable: Boolean = true,
    dateFormatter: (LocalDate) -> String = LocalCalendarDefaults.current.dateFormatter ?: shortDate,
) {
    DateTimePicker(
        value, onValueChange, modifier, locale, defaultDate, defaultTime, minTime, maxTime,
        minuteStep, enabled, clearable, disabledDates = { false }, dateFormatter = dateFormatter,
    )
}

/** Both editors require an allowed date. If [value] becomes unavailable, [onValueChange] receives null once. */
@Composable
fun DateTimePicker(
    value: LocalDateTime?,
    onValueChange: (LocalDateTime?) -> Unit,
    modifier: Modifier = Modifier,
    locale: CalendarLocale = LocalCalendarDefaults.current.locale,
    defaultDate: LocalDate = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault()),
    defaultTime: LocalTime = LocalTime(0, 0),
    minTime: LocalTime = LocalTime(0, 0),
    maxTime: LocalTime = LocalTime(23, 59),
    minuteStep: Int = 1,
    enabled: Boolean = true,
    clearable: Boolean = true,
    disabledDates: (LocalDate) -> Boolean,
    dateFormatter: (LocalDate) -> String = LocalCalendarDefaults.current.dateFormatter ?: shortDate,
) {
    var part by remember(enabled) { mutableStateOf<PickerPart?>(null) }
    val current = value?.takeUnless { disabledDates(it.date) }
    if (value != null && current == null) {
        LaunchedEffect(value) { onValueChange(null) }
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token6),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = { part = PickerPart.Date },
            enabled = enabled,
            modifier = Modifier.weight(1f),
            variant = ButtonVariant.Outline,
        ) {
            ButtonIcon(imageVector = Lucide.Calendar, contentDescription = null)
            ButtonText(current?.let { dateFormatter(it.date) } ?: stringResource(Res.string.date_picker_placeholder))
        }
        Button(onClick = { part = PickerPart.Time }, enabled = enabled, variant = ButtonVariant.Outline) {
            ButtonIcon(imageVector = Lucide.Clock, contentDescription = null)
            ButtonText(current?.let { "${it.hour.twoDigits()}:${it.minute.twoDigits()}" } ?: stringResource(Res.string.datetime_time))
        }
        if (clearable) {
            Button(
                onClick = { onValueChange(null) },
                enabled = enabled && current != null,
                size = ButtonSize.IconSm,
                variant = ButtonVariant.Ghost,
            ) {
                ButtonIcon(imageVector = Lucide.X, contentDescription = stringResource(Res.string.datetime_clear))
            }
        }
    }

    val editing = part ?: return
    val date = current?.date ?: defaultDate
    val calendar = if (editing == PickerPart.Date) key(date) {
        rememberCalendarState(
            initialMonth = date,
            initialSelection = CalendarSelection.Single(date),
            disabledDates = disabledDates,
        )
    } else null
    val draftDate = if (calendar != null) {
        (calendar.selection as? CalendarSelection.Single)?.date
    } else {
        val startedEmpty = remember { current == null }
        current?.date ?: defaultDate.takeIf { startedEmpty }
    }
    val currentTime = current?.time
    var time by remember(editing, currentTime, defaultTime, minTime, maxTime, minuteStep) {
        val initial = if (editing == PickerPart.Date && currentTime != null) {
            currentTime
        } else {
            TimeChoices(minTime, maxTime, minuteStep).closest(currentTime ?: defaultTime)
        }
        mutableStateOf(initial)
    }
    PickerDialog(
        title = stringResource(if (calendar != null) Res.string.date_picker_placeholder else Res.string.time_range_picker_title),
        onDismissRequest = { part = null },
        actions = {
            Button(onClick = { part = null }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                ButtonText(stringResource(Res.string.dialog_cancel))
            }
            Button(
                onClick = {
                    if (draftDate != null && !disabledDates(draftDate)) {
                        onValueChange(LocalDateTime(draftDate, time))
                        part = null
                    }
                },
                enabled = enabled && draftDate != null && !disabledDates(draftDate),
                size = ButtonSize.Sm,
            ) {
                ButtonText(stringResource(Res.string.picker_apply))
            }
        },
    ) {
        if (calendar != null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Calendar(state = calendar, locale = locale)
            }
        } else {
            TimeTicker(
                value = time,
                onValueChange = { time = it },
                minTime = minTime,
                maxTime = maxTime,
                minuteStep = minuteStep,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
