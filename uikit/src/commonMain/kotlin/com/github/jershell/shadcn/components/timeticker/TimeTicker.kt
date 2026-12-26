package com.github.jershell.shadcn.components.timeticker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.time_ticker_hours
import com.github.jershell.shadcn.generated.resources.time_ticker_minutes
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import kotlin.math.abs
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import com.github.jershell.shadcn.components.typography.TypographyText as Text

private val ItemHeight = BaseTokens.token36

internal class TimeChoices(minTime: LocalTime, maxTime: LocalTime, minuteStep: Int) {
    init {
        require(minTime <= maxTime)
        require(minuteStep in 1..60)
    }

    val minutes = (minTime.hour..maxTime.hour).associateWith { hour ->
        val first = when {
            hour != minTime.hour -> 0
            minTime.second == 0 && minTime.nanosecond == 0 -> minTime.minute
            else -> minTime.minute + 1
        }
        val last = if (hour == maxTime.hour) maxTime.minute else 59
        (0..last step minuteStep).filter { it >= first }
    }.filterValues { it.isNotEmpty() }

    val hours = minutes.keys.toList()

    init {
        require(hours.isNotEmpty())
    }

    fun closest(time: LocalTime): LocalTime {
        if (time.second == 0 && time.nanosecond == 0 && minutes[time.hour]?.contains(time.minute) == true) {
            return time
        }
        val target = time.toNanosecondOfDay()
        val nearest = minutes.asSequence()
            .flatMap { (hour, values) -> values.asSequence().map { hour * 60 + it } }
            .minBy { abs(it.minutes.inWholeNanoseconds - target) }
        return LocalTime(nearest / 60, nearest % 60)
    }

    fun closestInHour(hour: Int, minute: Int): LocalTime =
        LocalTime(hour, minutes.getValue(hour).minBy { abs(it - minute) })
}

/** Two snapping wheels. Bounds are inclusive and minuteStep starts at zero in each hour. */
@Composable
fun TimeTicker(
    value: LocalTime,
    onValueChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    minTime: LocalTime = LocalTime(0, 0),
    maxTime: LocalTime = LocalTime(23, 59),
    minuteStep: Int = 1,
    enabled: Boolean = true,
) {
    val choices = remember(minTime, maxTime, minuteStep) { TimeChoices(minTime, maxTime, minuteStep) }
    val selected = remember(value, choices) { choices.closest(value) }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token12, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimeWheel(
            label = stringResource(Res.string.time_ticker_hours),
            values = choices.hours,
            selected = selected.hour,
            enabled = enabled,
        ) { hour -> onValueChange(choices.closestInHour(hour, selected.minute)) }
        Text(":", style = TypographyStyles.textBaseRegular)
        TimeWheel(
            label = stringResource(Res.string.time_ticker_minutes),
            values = choices.minutes.getValue(selected.hour),
            selected = selected.minute,
            enabled = enabled,
        ) { minute -> onValueChange(LocalTime(selected.hour, minute)) }
    }
}

@Composable
private fun TimeWheel(
    label: String,
    values: List<Int>,
    selected: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    val index = values.indexOf(selected)
    val list = remember(values) { LazyListState(index) }
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentIndex by rememberUpdatedState(index)
    val center by remember(list) {
        derivedStateOf {
            val info = list.layoutInfo
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - middle) }?.index
        }
    }

    LaunchedEffect(list, index) {
        if (center != index) list.scrollToItem(index)
    }
    LaunchedEffect(list, enabled) {
        if (!enabled) return@LaunchedEffect
        snapshotFlow { if (list.isScrollInProgress) null else center }.collect { target ->
            if (target == null) return@collect
            if (target != currentIndex) currentOnSelect(values[target])
            if (list.firstVisibleItemScrollOffset != 0) list.animateScrollToItem(target)
        }
    }

    val colors = Theme[ColorProps]
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(BaseTokens.token4)) {
        Text(label, style = TypographyStyles.textSmRegular, color = colors[ColorTokens.mutedForeground])
        Box(contentAlignment = Alignment.Center, modifier = Modifier.width(BaseTokens.token80)) {
            Box(
                Modifier.fillMaxWidth().height(ItemHeight)
                    .background(colors[ColorTokens.muted], RoundedCornerShape(BaseTokens.token8))
            )
            LazyColumn(
                state = list,
                modifier = Modifier.height(ItemHeight * 5).fillMaxWidth().semantics {
                    contentDescription = label
                    stateDescription = selected.twoDigits()
                },
                contentPadding = PaddingValues(vertical = ItemHeight * 2),
                userScrollEnabled = enabled,
                flingBehavior = rememberSnapFlingBehavior(lazyListState = list),
            ) {
                itemsIndexed(values, key = { _, value -> value }) { i, number ->
                    val focused = i == (center ?: index)
                    Box(
                        modifier = Modifier.fillMaxWidth().height(ItemHeight)
                            .clickable(enabled = enabled) { onSelect(number) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = number.twoDigits(),
                            style = if (focused) TypographyStyles.textSmMedium else TypographyStyles.textSmRegular,
                            color = colors[if (focused && enabled) ColorTokens.foreground else ColorTokens.mutedForeground],
                        )
                    }
                }
            }
        }
    }
}

internal fun Int.twoDigits(): String = toString().padStart(2, '0')
