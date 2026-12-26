package com.github.jershell.shadcn.components.calendar

import androidx.compose.runtime.compositionLocalOf
import kotlinx.datetime.LocalDate

/** A null formatter preserves each field's original date format. */
data class CalendarDefaults(
    val locale: CalendarLocale = CalendarLocale.Default,
    val dateFormatter: ((LocalDate) -> String)? = null,
)

/** Calendar and date field defaults for the current subtree. Explicit field parameters take priority. */
val LocalCalendarDefaults = compositionLocalOf { CalendarDefaults() }
