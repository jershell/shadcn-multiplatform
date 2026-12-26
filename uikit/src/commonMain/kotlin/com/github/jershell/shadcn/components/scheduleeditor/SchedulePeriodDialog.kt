package com.github.jershell.shadcn.components.scheduleeditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.components.picker.PickerDialog
import com.github.jershell.shadcn.components.select.Select
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.dialog_cancel
import com.github.jershell.shadcn.generated.resources.picker_apply
import com.github.jershell.shadcn.generated.resources.schedule_edit_period
import com.github.jershell.shadcn.generated.resources.schedule_edit_tip
import com.github.jershell.shadcn.generated.resources.schedule_end
import com.github.jershell.shadcn.generated.resources.schedule_end_day
import com.github.jershell.shadcn.generated.resources.schedule_end_time
import com.github.jershell.shadcn.generated.resources.schedule_start
import com.github.jershell.shadcn.generated.resources.schedule_start_day
import com.github.jershell.shadcn.generated.resources.schedule_start_time
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import org.jetbrains.compose.resources.stringResource
import com.github.jershell.shadcn.components.typography.TypographyText as Text

internal class SchedulePeriodDraft(private val original: WorkPeriod) {
    private val initialStartDay = (original.start % WEEK_MINUTES) / MINUTES_IN_DAY
    private val initialEndDay = ((original.end + WEEK_MINUTES - 1) % WEEK_MINUTES) / MINUTES_IN_DAY
    private val initialStart = formatTime(original.start % MINUTES_IN_DAY).replace(":", "")
    private val initialEnd = formatEnd(original.end).replace(":", "")
    private val wrapsToSameDay = initialStartDay == initialEndDay && original.end < original.start && original.end != 0

    var startDay by mutableIntStateOf(initialStartDay)
    var endDay by mutableIntStateOf(initialEndDay)
    val startTime = TextFieldState(initialStart)
    val endTime = TextFieldState(initialEnd)

    val startMinutes: Int? get() = startTime.minutes()
    val endMinutes: Int? get() = endTime.minutes(allowEndOfDay = true)

    private val endChanged: Boolean
        get() = endDay != initialEndDay || endTime.text.toString() != initialEnd

    val changed: Boolean
        get() = startDay != initialStartDay || startTime.text.toString() != initialStart || endChanged

    fun period(): WorkPeriod? {
        if (!changed) return original
        val from = startMinutes ?: return null
        val to = endMinutes ?: return null
        val start = startDay * MINUTES_IN_DAY + from
        val end = endDay * MINUTES_IN_DAY + to
        if (start == end || (startDay == endDay && to < from && !wrapsToSameDay)) return null
        return WorkPeriod(start, if (endChanged) end else original.end)
    }
}

private fun TextFieldState.minutes(allowEndOfDay: Boolean = false): Int? {
    val digits = text.toString()
    if (digits.length != 4 || digits.any { it !in '0'..'9' }) return null
    if (allowEndOfDay && digits == "2400") return MINUTES_IN_DAY
    val hours = digits.take(2).toIntOrNull() ?: return null
    val minutes = digits.takeLast(2).toIntOrNull() ?: return null
    return if (hours in 0..23 && minutes in 0..59) hours * 60 + minutes else null
}

private val timeInput = InputTransformation {
    if (length >= 3 && charAt(2) == ':') replace(2, 3, "")
    if (length > 4 || asCharSequence().any { it !in '0'..'9' }) revertAllChanges()
}

private val timeOutput = OutputTransformation {
    if (length > 2) replace(2, 2, ":")
}

@Composable
internal fun SchedulePeriodDialog(
    draft: SchedulePeriodDraft,
    dayNames: List<String>,
    error: String?,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    val days = dayNames.mapIndexed { index, name -> DataItem(key = index, title = name, data = index) }
    PickerDialog(
        title = stringResource(Res.string.schedule_edit_period),
        onDismissRequest = onDismiss,
        actions = {
            Button(onClick = onDismiss, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                ButtonText(stringResource(Res.string.dialog_cancel))
            }
            Button(onClick = onApply, enabled = draft.changed && error == null, size = ButtonSize.Sm) {
                ButtonText(stringResource(Res.string.picker_apply))
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BaseTokens.token12)) {
            Boundary(
                label = stringResource(Res.string.schedule_start),
                dayDescription = stringResource(Res.string.schedule_start_day),
                timeDescription = stringResource(Res.string.schedule_start_time),
                days = days,
                selected = draft.startDay,
                onSelect = { draft.startDay = it },
                time = draft.startTime,
                isInvalid = draft.startMinutes == null,
            )
            Boundary(
                label = stringResource(Res.string.schedule_end),
                dayDescription = stringResource(Res.string.schedule_end_day),
                timeDescription = stringResource(Res.string.schedule_end_time),
                days = days,
                selected = draft.endDay,
                onSelect = { draft.endDay = it },
                time = draft.endTime,
                isInvalid = draft.endMinutes == null,
            )
            Text(
                text = error ?: stringResource(Res.string.schedule_edit_tip),
                style = TypographyStyles.textSmRegular,
                color = Theme[ColorProps][if (error == null) ColorTokens.mutedForeground else ColorTokens.destructive],
                modifier = Modifier.heightIn(min = BaseTokens.token40),
            )
        }
    }
}

@Composable
private fun Boundary(
    label: String,
    dayDescription: String,
    timeDescription: String,
    days: List<DataItem<Int>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    time: TextFieldState,
    isInvalid: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = TypographyStyles.textSmMedium, modifier = Modifier.weight(1f))
        Select(
            items = days,
            selected = setOf(selected),
            onSelectedChange = { keys -> keys.lastOrNull()?.let(onSelect) },
            modifier = Modifier.width(BaseTokens.token72).semantics { contentDescription = dayDescription },
            panelModifier = Modifier.width(BaseTokens.token112),
        )
        Input(
            state = time,
            modifier = Modifier.width(BaseTokens.token80).semantics { contentDescription = timeDescription },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            inputTransformation = timeInput,
            outputTransformation = timeOutput,
            isInvalid = isInvalid,
        )
    }
}
