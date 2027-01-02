package com.github.jershell.shadcn.components.scheduleeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import com.composables.icons.lucide.Trash2
import com.composeunstyled.ThumbVisibility
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.dialog.DialogDescription
import com.github.jershell.shadcn.components.picker.PickerDialog
import com.github.jershell.shadcn.components.scroll.HorizontalScrollbar
import com.github.jershell.shadcn.components.scroll.rememberCoalescedScrollbarState
import com.github.jershell.shadcn.components.tooltip.Tooltip
import com.github.jershell.shadcn.components.tooltip.TooltipText
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.day_fri_short
import com.github.jershell.shadcn.generated.resources.day_mon_short
import com.github.jershell.shadcn.generated.resources.day_sat_short
import com.github.jershell.shadcn.generated.resources.day_sun_short
import com.github.jershell.shadcn.generated.resources.day_thu_short
import com.github.jershell.shadcn.generated.resources.day_tue_short
import com.github.jershell.shadcn.generated.resources.day_wed_short
import com.github.jershell.shadcn.generated.resources.dialog_cancel
import com.github.jershell.shadcn.generated.resources.schedule_copy_confirm
import com.github.jershell.shadcn.generated.resources.schedule_copy_confirm_text
import com.github.jershell.shadcn.generated.resources.schedule_copy_confirm_title
import com.github.jershell.shadcn.generated.resources.schedule_copy_next_day
import com.github.jershell.shadcn.generated.resources.schedule_delete_period
import com.github.jershell.shadcn.generated.resources.schedule_edit_period
import com.github.jershell.shadcn.generated.resources.schedule_extend_day
import com.github.jershell.shadcn.generated.resources.schedule_invalid_order
import com.github.jershell.shadcn.generated.resources.schedule_invalid_time
import com.github.jershell.shadcn.generated.resources.schedule_overlap
import com.github.jershell.shadcn.generated.resources.schedule_period_limit
import com.github.jershell.shadcn.generated.resources.schedule_select_cells
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.github.jershell.shadcn.components.typography.TypographyText as Text

private const val HALF_HOUR = 30

private const val CELLS_PER_DAY = MINUTES_IN_DAY / HALF_HOUR
private const val WEEK_CELLS = 7 * CELLS_PER_DAY

private val DAY_NAMES = listOf(
    Res.string.day_mon_short,
    Res.string.day_tue_short,
    Res.string.day_wed_short,
    Res.string.day_thu_short,
    Res.string.day_fri_short,
    Res.string.day_sat_short,
    Res.string.day_sun_short,
)

private val DayColumnWidth = BaseTokens.token48

private val MinCellWidth = BaseTokens.token14

private val RowHeight = BaseTokens.token40
private val HeaderHeight = BaseTokens.token28

private val GridBorderWidth = BaseTokens.n0_5

/**
 * A Monday-first week of half-hour cells with minute-precision interval editing.
 * The caller owns [periods]. Set [maxPeriodsPerDay] to null to remove the daily limit.
 * [validateEdit] returns an error message for a draft, [canStoreCopy] checks copy proposals.
 */
@Composable
fun ScheduleEditor(
    periods: List<WorkPeriod>,
    onPeriodsChange: (List<WorkPeriod>) -> Unit,
    modifier: Modifier = Modifier,
    maxPeriodsPerDay: Int? = 2,
    validateEdit: (List<WorkPeriod>) -> String? = { null },
    onPendingEditChange: (Boolean) -> Unit = {},
    canStoreCopy: (List<WorkPeriod>) -> Boolean = { validateEdit(it) == null },
) {
    ScheduleEditor(
        periods = periods,
        onPeriodsChange = onPeriodsChange,
        selectionHint = null,
        modifier = modifier,
        maxPeriodsPerDay = maxPeriodsPerDay,
        validateEdit = validateEdit,
        onPendingEditChange = onPendingEditChange,
        canStoreCopy = canStoreCopy,
    )
}

/**
 * Displays [selectionHint] above the grid until a cell or interval has focus.
 * Long hints wrap and keep their space while the time range is visible.
 * Pass null to use the built-in localized hint.
 */
@Composable
fun ScheduleEditor(
    periods: List<WorkPeriod>,
    onPeriodsChange: (List<WorkPeriod>) -> Unit,
    selectionHint: String?,
    modifier: Modifier = Modifier,
    maxPeriodsPerDay: Int? = 2,
    validateEdit: (List<WorkPeriod>) -> String? = { null },
    onPendingEditChange: (Boolean) -> Unit = {},
    canStoreCopy: (List<WorkPeriod>) -> Boolean = { validateEdit(it) == null },
) {
    val currentPeriods by rememberUpdatedState(periods)
    val editorFocus = remember { FocusRequester() }
    var editorHasFocus by remember { mutableStateOf(false) }
    var deletePressed by remember { mutableStateOf(false) }

    var hoverCell by remember { mutableStateOf<Int?>(null) }
    var anchor by remember(periods) { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }
    val selectedPeriod = selectedMinute?.let { minute ->
        periods.indexOfFirst { it.contains(minute) }.takeIf { it >= 0 }
    }
    val selected = selectedPeriod?.let { periods[it] }
    var editing by remember(periods) { mutableStateOf(false) }
    var confirming by remember(periods, selected) { mutableStateOf(false) }
    val actionsEnabled = !editing && !confirming
    LaunchedEffect(selected, anchor, actionsEnabled) {
        if (actionsEnabled && (selected != null || anchor != null) && !editorFocus.requestFocus()) {

            withFrameNanos { }
            editorFocus.requestFocus()
        }
    }
    val draft = remember(editing, selected) {
        if (editing && selected != null) SchedulePeriodDraft(selected) else null
    }
    val pending = draft?.changed == true || confirming
    LaunchedEffect(pending) { onPendingEditChange(pending) }

    val replacement = draft?.period()
    val edited = if (replacement != null && replacement != selected) {
        periods.mapIndexed { i, period -> if (i == selectedPeriod) replacement else period }
    } else periods
    val editError = when {
        draft == null || !draft.changed -> null
        draft.startMinutes == null || draft.endMinutes == null ->
            stringResource(Res.string.schedule_invalid_time)
        replacement == null -> stringResource(Res.string.schedule_invalid_order)
        periods.indices.any { it != selectedPeriod && replacement.overlaps(periods[it]) } ->
            stringResource(Res.string.schedule_overlap)
        maxPeriodsPerDay != null && exceedsDailyLimit(edited, maxPeriodsPerDay) ->
            stringResource(Res.string.schedule_period_limit, maxPeriodsPerDay)
        else -> validateEdit(edited)
    }
    val preview = if (draft?.changed == true && editError == null) edited else null
    val displayed = preview ?: periods
    val dayNames = DAY_NAMES.map { stringResource(it) }

    val copyPlan = remember(periods, selected, maxPeriodsPerDay, canStoreCopy) {
        selected?.let { source ->
            planNextDayCopy(periods, source) { proposed ->
                (maxPeriodsPerDay == null || !exceedsDailyLimit(proposed, maxPeriodsPerDay)) && canStoreCopy(proposed)
            }
        }
    }

    fun applyCopy(plan: ScheduleCopyPlan) {
        selectedMinute = plan.target.start
        onPeriodsChange(plan.periods)
    }

    if (confirming && copyPlan != null) {
        val title = stringResource(Res.string.schedule_copy_confirm_title)
        val entries = copyPlan.replaced.joinToString("\n") { it.label(dayNames) }
        val text = stringResource(Res.string.schedule_copy_confirm_text, copyPlan.target.label(dayNames), entries)
        val confirm = stringResource(Res.string.schedule_copy_confirm)
        val cancel = stringResource(Res.string.dialog_cancel)
        PickerDialog(
            title = title,
            onDismissRequest = { confirming = false },
            actions = {
                Button(onClick = { confirming = false }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
                    ButtonText(cancel)
                }
                Button(
                    onClick = {
                        confirming = false
                        applyCopy(copyPlan)
                    },
                    variant = ButtonVariant.Destructive,
                    size = ButtonSize.Sm,
                ) { ButtonText(confirm) }
            },
        ) { DialogDescription(text) }
    }

    if (draft != null) {
        SchedulePeriodDialog(
            draft = draft,
            dayNames = dayNames,
            error = editError,
            onApply = {
                if (preview != null && replacement != null) {
                    selectedMinute = replacement.start
                    editing = false
                    onPeriodsChange(preview)
                }
            },
            onDismiss = { editing = false },
        )
    }

    val runsByDay = remember(displayed, dayNames) { scheduleRows(displayed, dayNames) }
    val partsByCell = remember(runsByDay) {
        List(WEEK_CELLS) { idx ->
            val start = idx % CELLS_PER_DAY * HALF_HOUR
            runsByDay[idx / CELLS_PER_DAY].filter { it.start < start + HALF_HOUR && it.end > start }
        }
    }
    val cellOwner = remember(partsByCell) { IntArray(WEEK_CELLS) { partsByCell[it].firstOrNull()?.owner ?: -1 } }
    val textMeasurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()

    val chartPalette = listOf(
        Theme[ColorProps][ColorTokens.chartToken1],
        Theme[ColorProps][ColorTokens.chartToken2],
        Theme[ColorProps][ColorTokens.chartToken3],
        Theme[ColorProps][ColorTokens.chartToken4],
        Theme[ColorProps][ColorTokens.chartToken5],
    )
    val chart = chartPalette.first()
    val border = Theme[ColorProps][ColorTokens.border]
    val foreground = Theme[ColorProps][ColorTokens.foreground]
    val background = Theme[ColorProps][ColorTokens.background]
    val accent = Theme[ColorProps][ColorTokens.accent]
    val muted = Theme[ColorProps][ColorTokens.muted]
    val mutedForeground = Theme[ColorProps][ColorTokens.mutedForeground]
    val ring = Theme[ColorProps][ColorTokens.ring]
    val labelStyle = TypographyStyles.textXsMedium

    val dayBlocked = remember(runsByDay, maxPeriodsPerDay) {
        BooleanArray(7) { day -> maxPeriodsPerDay != null && runsByDay[day].size >= maxPeriodsPerDay }
    }

    fun maxDistance(a: Int): Int {
        val freeDist = freeRunEnd(a, cellOwner) - 1
        var dist = freeDist
        var cell = a
        var steps = 0
        val anchorDay = a / CELLS_PER_DAY
        while (steps <= dist) {
            val d = cell / CELLS_PER_DAY
            if (d != anchorDay && dayBlocked[d]) {
                dist = steps - 1
                break
            }
            cell = (cell + 1) % WEEK_CELLS
            steps++
        }
        return dist
    }

    val anchorIndex = anchor
    val previewEnd: Int? = anchorIndex?.let { a ->
        val hover = hoverCell
        if (hover == null) {
            a
        } else {
            (a + minOf(clockwiseDistance(a, hover), maxDistance(a))) % WEEK_CELLS
        }
    }

    fun isPreview(idx: Int): Boolean {
        val a = anchorIndex ?: return false
        val e = previewEnd ?: return false
        return clockwiseDistance(a, idx) <= clockwiseDistance(a, e)
    }

    fun onCellClick(idx: Int) {
        val a = anchor
        if (a == null) {
            if (!dayBlocked[idx / CELLS_PER_DAY]) {
                anchor = idx
                selectedMinute = null
            }
        } else {
            val distance = minOf(clockwiseDistance(a, idx), maxDistance(a))
            val end = ((a + distance + 1) % WEEK_CELLS) * HALF_HOUR
            val created = WorkPeriod(a * HALF_HOUR, end)
            anchor = null
            selectedMinute = created.start
            onPeriodsChange(currentPeriods + created)
        }
    }

    fun selectPeriod(owner: Int) {
        anchor = null
        selectedMinute = currentPeriods[owner].start
        if (owner == selectedPeriod) editorFocus.requestFocus()
    }

    fun deleteSelected() {
        val removed = selected ?: return
        val remaining = currentPeriods - removed
        selectedMinute = remaining.minByOrNull {
            (it.start - removed.start + WEEK_MINUTES) % WEEK_MINUTES
        }?.start
        onPeriodsChange(remaining)
    }

    val focus = when {
        anchorIndex != null && previewEnd != null -> WorkPeriod(anchorIndex * HALF_HOUR, (previewEnd + 1) * HALF_HOUR)
        selected != null -> if (preview != null) replacement else selected
        else -> hoverCell?.let { periods.getOrNull(cellOwner[it]) ?: WorkPeriod(it * HALF_HOUR, (it + 1) * HALF_HOUR) }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
            .onPreviewKeyEvent { event ->
                when {
                    event.key == Key.Delete && deletePressed -> {
                        if (event.type == KeyEventType.KeyUp) deletePressed = false
                        true
                    }
                    !actionsEnabled || event.type != KeyEventType.KeyDown -> false
                    event.key == Key.Delete && selected != null -> {
                        deletePressed = true
                        deleteSelected()
                        true
                    }
                    event.key == Key.Escape && (selected != null || anchor != null) -> {
                        selectedMinute = null
                        anchor = null
                        true
                    }
                    else -> false
                }
            }
            .focusRequester(editorFocus)
            .onFocusChanged {
                editorHasFocus = it.hasFocus
                if (!it.hasFocus) deletePressed = false
            }
            .focusable(),
    ) {
        val gridWidth = (maxWidth - DayColumnWidth).coerceAtLeast(BaseTokens.token0)
        val contentWidth = maxOf(MinCellWidth * CELLS_PER_DAY, gridWidth)
        val density = LocalDensity.current
        val edges = remember(contentWidth, density) {
            with(density) {
                val width = contentWidth.roundToPx()
                List(CELLS_PER_DAY + 1) { (it * width.toFloat() / CELLS_PER_DAY).roundToInt().toDp() }
            }
        }
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (selectionHint != null) {
                        Text(
                            text = selectionHint,
                            style = TypographyStyles.textSmMedium,
                            color = mutedForeground,
                            modifier = if (focus == null) Modifier else Modifier.clearAndSetSemantics {}.drawWithContent {},
                        )
                    }
                    if (focus != null || selectionHint == null) {
                        Text(
                            text = focus?.label(dayNames) ?: stringResource(Res.string.schedule_select_cells),
                            style = TypographyStyles.textSmMedium,
                            color = if (focus == null) mutedForeground else foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                PeriodAction(
                    icon = Lucide.Pencil,
                    label = stringResource(Res.string.schedule_edit_period),
                    enabled = selected != null && actionsEnabled,
                    onClick = { editing = true },
                )
                PeriodAction(
                    icon = Lucide.Copy,
                    label = stringResource(
                        if (selected != null && selected.durationMinutes >= MINUTES_IN_DAY) {
                            Res.string.schedule_extend_day
                        } else Res.string.schedule_copy_next_day
                    ),
                    enabled = copyPlan != null && actionsEnabled,
                    onClick = {
                        if (copyPlan != null) {
                            if (copyPlan.replaced.isEmpty()) applyCopy(copyPlan) else confirming = true
                        }
                    },
                )
                PeriodAction(
                    icon = Lucide.Trash2,
                    label = stringResource(Res.string.schedule_delete_period),
                    enabled = selected != null && actionsEnabled,
                    onClick = { deleteSelected() },
                )
            }

            Layout(
                modifier = Modifier.fillMaxWidth().height(HeaderHeight)
                    .scrollable(scrollState, Orientation.Horizontal, reverseDirection = true),
                content = {
                    repeat(24) { hour ->
                        Text(
                            text = if (contentWidth < BaseTokens.token40 * 24) hour.toString().padStart(2, '0') else formatTime(hour * 60),
                            style = TypographyStyles.textXsRegular,
                            color = mutedForeground,
                            maxLines = 1,
                        )
                    }
                },
            ) { labels, constraints ->
                val labelConstraints = constraints.copy(minWidth = 0, minHeight = 0, maxWidth = edges[2].roundToPx())
                val hours = labels.map { it.measure(labelConstraints) }
                val start = DayColumnWidth.roundToPx()
                layout(constraints.maxWidth, constraints.maxHeight) {
                    hours.forEachIndexed { hour, label ->
                        val x = start + edges[hour * 2].roundToPx() - scrollState.value
                        if (x >= start && x + label.width / 2 <= constraints.maxWidth) {
                            label.placeRelative(x - label.width / 2, (constraints.maxHeight - label.height) / 2)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {

                Column {
                    dayNames.forEachIndexed { day, name ->
                        val hoverRow = hoverCell != null && hoverCell!! / CELLS_PER_DAY == day
                        Box(
                            modifier = Modifier
                                .width(DayColumnWidth)
                                .height(RowHeight)
                                .background(if (hoverRow) muted.copy(alpha = 0.16f) else Color.Transparent),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = name,
                                style = TypographyStyles.textSmMedium,
                                color = foreground,
                                modifier = Modifier.padding(start = BaseTokens.token8),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.width(gridWidth).horizontalScroll(scrollState).width(contentWidth)) {
                    dayNames.forEachIndexed { day, name ->
                        val hoverRow = hoverCell != null && hoverCell!! / CELLS_PER_DAY == day
                        val runs = runsByDay[day]
                        Row(
                            modifier = Modifier
                                .height(RowHeight)
                                .drawWithContent {
                                    drawContent()
                                    val minuteWidth = size.width / MINUTES_IN_DAY
                                    runs.forEach { run ->
                                        val color = chartPalette[run.owner % chartPalette.size]
                                        val segmentWidth = (minuteWidth * (run.end - run.start)).coerceAtLeast(1f)
                                        val origin = Offset(run.start * minuteWidth, 0f)
                                        val extent = Size(segmentWidth, size.height)
                                        drawRect(color, origin, extent)
                                        if (selectedPeriod == run.owner) {
                                            drawRect(ring, origin, extent, style = Stroke(BaseTokens.token2.toPx()))
                                        }
                                        val label = run.label ?: return@forEach
                                        val style = labelStyle.copy(color = onColor(color, foreground, background), textAlign = TextAlign.Center)
                                        val singleLine = textMeasurer.measure(label, style)
                                        val layout = if (singleLine.size.width > segmentWidth && run.spansDays) {
                                            textMeasurer.measure(label.replace(" – ", " –\n"), style)
                                        } else singleLine
                                        if (layout.size.width <= segmentWidth && layout.size.height <= size.height) {
                                            val centerX = origin.x + segmentWidth / 2f
                                            val centerY = size.height / 2f
                                            drawText(
                                                textLayoutResult = layout,
                                                topLeft = Offset(centerX - layout.size.width / 2f, centerY - layout.size.height / 2f),
                                            )
                                        }
                                    }
                                },
                        ) {
                            repeat(CELLS_PER_DAY) { slot ->
                                val idx = day * CELLS_PER_DAY + slot
                                val parts = partsByCell[idx]
                                val slotStart = slot * HALF_HOUR
                                ScheduleCell(
                                    modifier = Modifier.width(edges[slot + 1] - edges[slot]).fillMaxHeight(),
                                    name = name,
                                    slotStart = slotStart,
                                    parts = parts,
                                    previewed = isPreview(idx),
                                    inHoverCol = hoverCell?.rem(CELLS_PER_DAY) == slot,
                                    inHoverRow = hoverRow,
                                    chart = chart,
                                    accent = accent,
                                    muted = muted,
                                    border = border,
                                    enabled = actionsEnabled,
                                    isSelected = { owner -> editorHasFocus && selectedMinute == currentPeriods[owner].start },
                                    onClick = { owner -> if (owner == null) onCellClick(idx) else selectPeriod(owner) },
                                    onDoubleClick = { owner ->
                                        selectPeriod(owner)
                                        editing = true
                                    },
                                    onEnter = { hoverCell = idx },
                                    onExit = { if (hoverCell == idx) hoverCell = null },
                                )
                            }
                        }
                    }
                }
            }

            if (contentWidth > gridWidth) {
                Row {
                    Spacer(Modifier.width(DayColumnWidth))
                    HorizontalScrollbar(
                        scrollbarState = rememberCoalescedScrollbarState(scrollState),
                        thumbVisibility = ThumbVisibility.AlwaysVisible,
                        modifier = Modifier.width(gridWidth),
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Tooltip(
        tooltip = { TooltipText(text = label) },
        hoverDelayMillis = 450L,
        anchor = {
            Button(
                onClick = onClick,
                enabled = enabled,
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Icon,
            ) {
                ButtonIcon(imageVector = icon, contentDescription = label)
            }
        },
    )
}

@Composable
private fun ScheduleCell(
    modifier: Modifier,
    enabled: Boolean,
    isSelected: (Int) -> Boolean,
    name: String,
    slotStart: Int,
    parts: List<DayRun>,
    previewed: Boolean,
    inHoverCol: Boolean,
    inHoverRow: Boolean,
    chart: Color,
    accent: Color,
    muted: Color,
    border: Color,
    onClick: (Int?) -> Unit,
    onDoubleClick: (Int) -> Unit,
    onEnter: () -> Unit,
    onExit: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(hovered) {
        if (hovered) onEnter() else onExit()
    }

    val fill = when {
        previewed -> chart.copy(alpha = 0.8f)
        hovered -> accent.copy(alpha = 0.30f)
        inHoverRow || inHoverCol -> muted.copy(alpha = 0.16f)
        else -> Color.Transparent
    }
    val edgeColor = if (hovered) accent.copy(alpha = 0.75f) else border
    val cell = modifier.background(fill).hoverable(interaction).drawBehind {
        drawRect(edgeColor, style = Stroke(GridBorderWidth.toPx()))
    }
    val edit by rememberUpdatedState(onDoubleClick)
    fun Modifier.target(minute: Int, owner: Int?): Modifier {
        val target = semantics { contentDescription = "$name ${formatTime(minute)}" }
            .clickable(enabled = enabled, interactionSource = interaction, indication = null) { onClick(owner) }
        if (owner == null || !enabled) return target

        return target.pointerInput(owner) {
            var previousUp: Long? = null
            val interval = viewConfiguration.doubleTapMinTimeMillis..viewConfiguration.doubleTapTimeoutMillis
            awaitEachGesture {
                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                val last = previousUp?.takeIf { isSelected(owner) }
                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                if (up != null && last != null && down.uptimeMillis - last in interval) {
                    previousUp = null
                    edit(owner)
                } else {
                    previousUp = up?.uptimeMillis
                }
            }
        }
    }

    if (parts.size < 2) {
        Box(cell.target(slotStart, parts.firstOrNull()?.owner))
    } else {
        Row(cell) {
            parts.forEachIndexed { index, part ->
                val left = if (index == 0) slotStart else part.start
                val right = parts.getOrNull(index + 1)?.start ?: slotStart + HALF_HOUR
                Box(Modifier.weight((right - left).coerceAtLeast(1).toFloat()).fillMaxHeight().target(left, part.owner))
            }
        }
    }
}

private fun onColor(fill: Color, foreground: Color, background: Color): Color {
    fun contrast(color: Color): Float {
        val a = fill.luminance()
        val b = color.luminance()
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }
    return if (contrast(foreground) > contrast(background)) foreground else background
}

internal data class DayRun(
    val start: Int,
    val end: Int,
    val owner: Int,
    val label: String? = null,
    val spansDays: Boolean = false,
)

internal fun scheduleRows(
    periods: List<WorkPeriod>,
    dayNames: List<String>,
): List<List<DayRun>> {
    val rows = List(7) { day -> dayRuns(day, periods) }
    val byPeriod = rows.flatten().groupBy { it.owner }
    val longest = byPeriod.mapValues { (_, runs) -> runs.maxBy { it.end - it.start } }
    return rows.map { row ->
        row.map { run ->
            if (run === longest[run.owner]) {
                val spansDays = byPeriod.getValue(run.owner).size > 1
                run.copy(label = periods[run.owner].label(dayNames, showDays = spansDays), spansDays = spansDays)
            } else run
        }
    }
}

private fun dayRuns(day: Int, periods: List<WorkPeriod>): List<DayRun> {
    val offset = day * MINUTES_IN_DAY
    val runs = mutableListOf<DayRun>()
    fun addPart(start: Int, end: Int, owner: Int) {
        val from = maxOf(0, start - offset)
        val to = minOf(MINUTES_IN_DAY, end - offset)
        if (from < to) runs += DayRun(from, to, owner)
    }
    periods.forEachIndexed { owner, period ->
        when {
            period.start == period.end -> addPart(0, WEEK_MINUTES, owner)
            period.start < period.end -> addPart(period.start, period.end, owner)
            else -> {
                addPart(0, period.end, owner)
                addPart(period.start, WEEK_MINUTES, owner)
            }
        }
    }
    return runs.sortedBy { it.start }
}

private fun WorkPeriod.label(dayNames: List<String>, showDays: Boolean = true): String {
    val from = formatTime(start % MINUTES_IN_DAY)
    val to = formatEnd(end)
    if (!showDays) return "$from – $to"
    val startDay = dayNames[(start % WEEK_MINUTES) / MINUTES_IN_DAY]
    val endDay = dayNames[((end + WEEK_MINUTES - 1) % WEEK_MINUTES) / MINUTES_IN_DAY]
    return "$startDay $from – $endDay $to"
}

internal fun formatEnd(end: Int): String =
    formatTime(if (end % MINUTES_IN_DAY == 0) MINUTES_IN_DAY else end % MINUTES_IN_DAY)

private fun exceedsDailyLimit(periods: List<WorkPeriod>, limit: Int): Boolean =
    (0..6).any { dayRuns(it, periods).size > limit }

private fun freeRunEnd(anchor: Int, cellOwner: IntArray): Int {
    var run = 0
    var idx = anchor
    while (run < WEEK_CELLS && cellOwner[idx] < 0) {
        run++
        idx = (idx + 1) % WEEK_CELLS
    }
    return run
}

private fun clockwiseDistance(from: Int, to: Int): Int = (to - from + WEEK_CELLS) % WEEK_CELLS

internal fun formatTime(minutes: Int): String {
    val m = minutes.coerceIn(0, MINUTES_IN_DAY)
    val h = m / 60
    val min = m % 60
    return "${if (h < 10) "0$h" else "$h"}:${if (min < 10) "0$min" else "$min"}"
}
