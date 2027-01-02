package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.scheduleeditor.ScheduleEditor
import com.github.jershell.shadcn.components.scheduleeditor.WEEK_MINUTES
import com.github.jershell.shadcn.components.scheduleeditor.WorkPeriod
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.demoapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private const val Day = 24 * 60
private val exampleWeek = listOf(
    WorkPeriod(9 * 60, 17 * 60 + 30),
    WorkPeriod(Day + 10 * 60, Day + 16 * 60),
    WorkPeriod(3 * Day + 15 * 60 + 30, 4 * Day + 4 * 60),
    WorkPeriod(WEEK_MINUTES - 2 * 60, 2 * 60),
)

@Composable
fun DemoScheduleEditor() {
    var periods by remember { mutableStateOf(exampleWeek) }
    var pending by remember { mutableStateOf(false) }
    val selectionHint = stringResource(Res.string.schedule_selection_hint)
    Muted(stringResource(Res.string.schedule_controls))
    ScheduleEditor(
        periods = periods,
        onPeriodsChange = { periods = it },
        selectionHint = selectionHint,
        onPendingEditChange = { pending = it },
    )
    Muted(stringResource(Res.string.schedule_count, periods.size))
    Button(
        onClick = { periods = exampleWeek },
        enabled = !pending && periods != exampleWeek,
        variant = ButtonVariant.Outline,
    ) {
        ButtonText(stringResource(Res.string.schedule_reset))
    }

    CodeUsage(
        markdown = """
            ```kotlin
            import androidx.compose.runtime.*
            import com.github.jershell.shadcn.components.scheduleeditor.ScheduleEditor
            import com.github.jershell.shadcn.components.scheduleeditor.WEEK_MINUTES
            import com.github.jershell.shadcn.components.scheduleeditor.WorkPeriod

            @Composable
            fun OpeningHours() {
                val day = 24 * 60
                val monday = WorkPeriod(9 * 60, 17 * 60 + 30)
                val thursdayNight = WorkPeriod(3 * day + 15 * 60 + 30, 4 * day + 4 * 60)
                val sundayNight = WorkPeriod(WEEK_MINUTES - 2 * 60, 2 * 60)
                var periods by remember {
                    mutableStateOf(listOf(monday, thursdayNight, sundayNight))
                }
                ScheduleEditor(
                    periods = periods,
                    onPeriodsChange = { periods = it },
                    selectionHint = "$selectionHint",
                )
            }
            ```
        """,
    )
}
