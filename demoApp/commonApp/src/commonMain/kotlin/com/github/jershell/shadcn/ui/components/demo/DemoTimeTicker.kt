package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.github.jershell.shadcn.components.timeticker.TimeTicker
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.demoapp.generated.resources.*
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

@Composable
fun DemoTimeTicker() {
    var time by remember { mutableStateOf(LocalTime(12, 30)) }
    H4(stringResource(Res.string.demo_selected_value, time.toString()))
    TimeTicker(time, { time = it })

    var limited by remember { mutableStateOf(LocalTime(9, 15)) }
    H4(stringResource(Res.string.ticker_limited))
    Muted(stringResource(Res.string.demo_selected_value, limited.toString()))
    TimeTicker(
        value = limited,
        onValueChange = { limited = it },
        minTime = LocalTime(8, 45),
        maxTime = LocalTime(17, 15),
        minuteStep = 15,
    )
    H4(stringResource(Res.string.ticker_disabled))
    TimeTicker(time, {}, enabled = false)

    CodeUsage(
        markdown = """
            ```kotlin
            import androidx.compose.runtime.*
            import com.github.jershell.shadcn.components.timeticker.TimeTicker
            import kotlinx.datetime.LocalTime

            @Composable
            fun PickupTime() {
                var time by remember { mutableStateOf(LocalTime(9, 15)) }
                TimeTicker(
                    value = time,
                    onValueChange = { time = it },
                    minTime = LocalTime(8, 45),
                    maxTime = LocalTime(17, 15),
                    minuteStep = 15,
                )
            }
            ```
        """,
    )
}
