package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.calendar.LocalCalendarDefaults
import com.github.jershell.shadcn.components.datetimepicker.DateTimePicker
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.demoapp.generated.resources.*
import com.github.jershell.shadcn.theme.BaseTokens
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

@Composable
fun DemoDateTimePicker() {
    var value by remember { mutableStateOf<LocalDateTime?>(null) }
    val field = Modifier.widthIn(max = BaseTokens.token384).fillMaxWidth()
    H4(stringResource(Res.string.datetime_optional))
    DateTimePicker(value, { value = it }, modifier = field, defaultTime = LocalTime(12, 30))
    Muted(stringResource(Res.string.demo_selected_value, value?.toString() ?: stringResource(Res.string.datetime_empty)))

    var appointment by remember { mutableStateOf<LocalDateTime?>(LocalDateTime(2027, 2, 12, 10, 30)) }
    H4(stringResource(Res.string.datetime_appointment))
    CompositionLocalProvider(LocalCalendarDefaults provides demoCalendarDefaults) {
        DateTimePicker(
            value = appointment,
            onValueChange = { appointment = it },
            modifier = field,
            minTime = LocalTime(9, 0),
            maxTime = LocalTime(18, 0),
            minuteStep = 30,
            clearable = false,
            disabledDates = { it.dayOfWeek == DayOfWeek.SATURDAY || it.dayOfWeek == DayOfWeek.SUNDAY },
        )
    }

    CodeUsage(
        markdown = """
            ```kotlin
            import androidx.compose.runtime.*
            import com.github.jershell.shadcn.components.datetimepicker.DateTimePicker
            import kotlinx.datetime.DayOfWeek
            import kotlinx.datetime.LocalDateTime
            import kotlinx.datetime.LocalTime

            @Composable
            fun AppointmentPicker() {
                var appointment by remember { mutableStateOf<LocalDateTime?>(null) }
                DateTimePicker(
                    value = appointment,
                    onValueChange = { appointment = it },
                    defaultTime = LocalTime(10, 30),
                    minTime = LocalTime(9, 0),
                    maxTime = LocalTime(18, 0),
                    minuteStep = 30,
                    disabledDates = {
                        it.dayOfWeek == DayOfWeek.SATURDAY || it.dayOfWeek == DayOfWeek.SUNDAY
                    },
                )
            }
            ```
        """,
    )
}
