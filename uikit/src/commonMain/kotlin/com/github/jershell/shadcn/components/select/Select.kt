package com.github.jershell.shadcn.components.select

import androidx.compose.foundation.Indication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import com.composeunstyled.AnchorAlignment
import com.composeunstyled.AnchorSide
import com.composeunstyled.DropdownMenuPanel
import com.composeunstyled.DropdownMenuPanelScope
import com.composeunstyled.DropdownMenuScope
import com.composeunstyled.UnstyledDropdownMenuItem
import com.composeunstyled.UnstyledButton
import com.composeunstyled.UnstyledDropdownMenu
import com.composeunstyled.UnstyledHorizontalSeparator
import com.composeunstyled.UnstyledIcon
import com.composeunstyled.focusRing
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.components.picker.PickerSheet
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.theme.Effects
import com.github.jershell.shadcn.theme.TwDimensions
import com.github.jershell.shadcn.theme.TypographyStyles
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.generated.resources.select_empty
import com.github.jershell.shadcn.generated.resources.select_placeholder
import com.github.jershell.shadcn.generated.resources.select_search

private class SelectState(
    val value: String?,
    val multiple: Boolean,
    val open: MutableState<Boolean>,
    val closeOnSelect: Boolean,
    val sheet: Boolean,
)

private val LocalSelectState = compositionLocalOf<SelectState?> { null }
private val LocalSelectItemEnabled = compositionLocalOf { true }

private fun <K> Set<K>.toggled(key: K): Set<K> = if (key in this) this - key else this + key

/** Single selection by a stable key. A null key can represent an explicit empty option. */
@Composable
fun <T : Any, K> Select(
    items: List<T>,
    selected: K?,
    onSelectedChange: (K) -> Unit,
    itemKey: (T) -> K,
    itemLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(Res.string.select_placeholder),
    enabled: Boolean = true,
    itemEnabled: (T) -> Boolean = { true },
    searchable: Boolean = false,
    matchTriggerWidth: Boolean = false,
    panelMaxHeight: Dp = BaseTokens.token384,
    panelModifier: Modifier = Modifier,
    presentation: PickerPresentation = LocalPickerPresentation.current,
    closeOnSelect: Boolean = true,
    itemContent: (@Composable (item: T, selected: Boolean, onClick: () -> Unit) -> Unit)? = null,
) {
    SelectControl(
        items = items,
        isSelected = { it == selected },
        onSelect = onSelectedChange,
        itemKey = itemKey,
        itemLabel = itemLabel,
        itemEnabled = itemEnabled,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        multiple = false,
        searchable = searchable,
        matchTriggerWidth = matchTriggerWidth,
        panelMaxHeight = panelMaxHeight,
        panelModifier = panelModifier,
        presentation = presentation,
        closeOnSelect = closeOnSelect,
        itemContent = itemContent,
    )
}

/** Multiple selection. Changes preserve keys outside the filtered or loaded list. */
@Composable
fun <T : Any, K> MultiSelect(
    items: List<T>,
    selected: Set<K>,
    onSelectedChange: (Set<K>) -> Unit,
    itemKey: (T) -> K,
    itemLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(Res.string.select_placeholder),
    enabled: Boolean = true,
    itemEnabled: (T) -> Boolean = { true },
    searchable: Boolean = false,
    matchTriggerWidth: Boolean = false,
    panelMaxHeight: Dp = BaseTokens.token384,
    panelModifier: Modifier = Modifier,
    presentation: PickerPresentation = LocalPickerPresentation.current,
    closeOnSelect: Boolean = false,
    itemContent: (@Composable (item: T, selected: Boolean, onClick: () -> Unit) -> Unit)? = null,
) {
    SelectControl(
        items = items,
        isSelected = { it in selected },
        onSelect = { onSelectedChange(selected.toggled(it)) },
        itemKey = itemKey,
        itemLabel = itemLabel,
        itemEnabled = itemEnabled,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        multiple = true,
        searchable = searchable,
        matchTriggerWidth = matchTriggerWidth,
        panelMaxHeight = panelMaxHeight,
        panelModifier = panelModifier,
        presentation = presentation,
        closeOnSelect = closeOnSelect,
        itemContent = itemContent,
    )
}

/**
 * A select with a dropdown menu or a bottom sheet.
 *
 * Items are provided as [DataItem] values. The selection is tracked by the item's [DataItem.key]
 * and exposed through [selected] / [onSelectedChange].
 *
 * @param items The selectable options.
 * @param selected Set of selected item keys.
 * @param onSelectedChange Called when the selection changes.
 * @param placeholder Text shown when nothing is selected.
 * @param multiple Whether multiple items can be selected.
 * @param enabled Whether the select trigger is interactive.
 * @param panelModifier Modifier applied to the popup panel.
 * @param closeOnSelect Close after a choice. Defaults to true for single selection.
 * @param itemContent Custom renderer shared by both presentations. Receives the item, its selection state and
 *   a click handler that should be wired to the rendered row.
 */
@Composable
fun <T> Select(
    items: List<DataItem<T>>,
    selected: Set<Int>,
    onSelectedChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(Res.string.select_placeholder),
    multiple: Boolean = false,
    enabled: Boolean = true,
    panelModifier: Modifier = Modifier,
    presentation: PickerPresentation = LocalPickerPresentation.current,
    closeOnSelect: Boolean = !multiple,
    itemContent: @Composable (
        item: DataItem<T>,
        selected: Boolean,
        onClick: () -> Unit,
    ) -> Unit = { item, isSelected, onClick ->
        DefaultSelectItem(item.title, item.enabled, isSelected, onClick)
    },
) {
    SelectControl(
        items = items,
        isSelected = { it in selected },
        onSelect = { onSelectedChange(if (multiple) selected.toggled(it) else setOf(it)) },
        itemKey = { it.key },
        itemLabel = { it.title },
        itemEnabled = { it.enabled },
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        multiple = multiple,
        searchable = false,
        matchTriggerWidth = false,
        panelMaxHeight = BaseTokens.token384,
        panelModifier = panelModifier,
        presentation = presentation,
        closeOnSelect = closeOnSelect,
        itemContent = itemContent,
    )
}

@Composable
private fun <T : Any, K> SelectControl(
    items: List<T>,
    isSelected: (K) -> Boolean,
    onSelect: (K) -> Unit,
    itemKey: (T) -> K,
    itemLabel: @Composable (T) -> String,
    itemEnabled: (T) -> Boolean,
    modifier: Modifier,
    placeholder: String,
    enabled: Boolean,
    multiple: Boolean,
    searchable: Boolean,
    matchTriggerWidth: Boolean,
    panelMaxHeight: Dp,
    panelModifier: Modifier,
    presentation: PickerPresentation,
    closeOnSelect: Boolean,
    itemContent: (@Composable (T, Boolean, () -> Unit) -> Unit)?,
) {
    val open = remember(enabled) { mutableStateOf(false) }
    val search = remember(open.value, searchable) { if (searchable) TextFieldState() else null }
    var triggerWidth by remember { mutableIntStateOf(0) }
    val sheet = presentation is PickerPresentation.BottomSheet
    val value = if (multiple) {
        items.filter { isSelected(itemKey(it)) }
            .takeIf { it.isNotEmpty() }?.map { itemLabel(it) }?.joinToString(", ")
    } else {
        items.firstOrNull { isSelected(itemKey(it)) }?.let { itemLabel(it) }
    }
    val state = SelectState(value, multiple, open, closeOnSelect, sheet)
    CompositionLocalProvider(LocalSelectState provides state) {
        val trigger: @Composable () -> Unit = {
            SelectTrigger(
                onClick = { open.value = !open.value },
                modifier = if (matchTriggerWidth && !sheet) {
                    Modifier.onSizeChanged { triggerWidth = it.width }
                } else Modifier,
                enabled = enabled,
                placeholder = placeholder,
            )
        }
        val options: @Composable () -> Unit = {
            val query = search?.text?.toString()?.trim().orEmpty()
            var hasResults = false
            items.forEach { item ->
                val id = itemKey(item)
                key(id) {
                    val label = itemLabel(item)
                    if (query.isEmpty() || label.contains(query, ignoreCase = true)) {
                        hasResults = true
                        val selected = isSelected(id)
                        val selectable = itemEnabled(item)
                        val select = {
                            if (enabled && selectable) {
                                onSelect(id)
                                if (closeOnSelect) open.value = false
                            }
                        }
                        if (itemContent == null) {
                            DefaultSelectItem(label, selectable, selected, select)
                        } else {
                            CompositionLocalProvider(LocalSelectItemEnabled provides selectable) {
                                itemContent(item, selected, select)
                            }
                        }
                    }
                }
            }
            if (!hasResults && search != null) {
                SelectLabel(stringResource(Res.string.select_empty))
            }
        }
        when (presentation) {
            PickerPresentation.Popup -> UnstyledDropdownMenu(
                expanded = open.value,
                onExpandedChange = { open.value = enabled && it },
                modifier = modifier,
                side = AnchorSide.Bottom,
                alignment = AnchorAlignment.Start,
                sideOffset = TwDimensions.gapGapToken1,
                panel = {
                    val width = if (matchTriggerWidth && triggerWidth > 0) {
                        with(LocalDensity.current) { triggerWidth.toDp() }
                    } else BaseTokens.token240
                    SelectPanel(panelModifier, width, panelMaxHeight, search) { options() }
                },
                anchor = trigger,
            )
            is PickerPresentation.BottomSheet -> {
                Box(modifier, propagateMinConstraints = true) { trigger() }
                PickerSheet(open.value, { open.value = it }, presentation) {
                    if (search != null) SelectSearch(search)
                    options()
                }
            }
        }
    }
}

@Composable
private fun SelectSearch(search: TextFieldState) {
    Input(
        state = search,
        placeholder = stringResource(Res.string.select_search),
        modifier = Modifier.padding(TwDimensions.paddingPxToken1),
    )
}

@Composable
private fun DropdownMenuScope.SelectPanel(
    modifier: Modifier,
    width: Dp,
    maxHeight: Dp,
    search: TextFieldState?,
    content: @Composable DropdownMenuPanelScope.() -> Unit,
) {
    val colors = resolveSelectPanelColors()
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val available = LocalWindowInfo.current.containerDpSize.height -
        insets.calculateTopPadding() - insets.calculateBottomPadding()
    val radius = Theme[DimProps][DimTokens.radiusMd]
    val borderWidth = Theme[DimProps][DimTokens.borderWidth]
    val shape = RoundedCornerShape(radius)

    Column(
        modifier = Modifier.heightIn(max = available.coerceAtLeast(TwDimensions.heightHToken9))
            .then(modifier)
            .width(width)
            .heightIn(max = maxHeight)
            .clip(shape)
            .shadow(
                elevation = Effects.boxShadowShadowMdToken0.radius,
                shape = shape,
                clip = false,
                ambientColor = Effects.boxShadowShadowMdToken0.color,
                spotColor = Effects.boxShadowShadowMdToken1.color,
            )
            .background(colors.background)
            .border(borderWidth, colors.border, shape)
            .padding(vertical = TwDimensions.paddingPxToken1),
    ) {
        if (search != null) SelectSearch(search)
        val scroll = remember(search?.text?.toString()) { ScrollState(0) }
        DropdownMenuPanel(
            modifier = Modifier.fillMaxWidth().verticalScroll(scroll),
            content = content,
        )
    }
}

@Composable
private fun DefaultSelectItem(
    label: String,
    enabled: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    SelectItem(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
    ) {
        SelectItemText(label)
        if (selected) {
            SelectItemIndicator()
        }
    }
}

/**
 * The trigger button that opens the select popup. Shows the selected value or a placeholder.
 */
@Composable
fun SelectTrigger(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = stringResource(Res.string.select_placeholder),
    content: @Composable RowScope.() -> Unit = {
        SelectValue(
            placeholder = placeholder,
            modifier = Modifier.weight(1f),
        )
        SelectIcon()
    },
) {
    val colors = resolveSelectTriggerColors()
    val radius = Theme[DimProps][DimTokens.radiusMd]
    val borderWidth = Theme[DimProps][DimTokens.borderWidth]
    val shape = RoundedCornerShape(radius)
    val interactionSource = remember { MutableInteractionSource() }
    val focusRingColor = Theme[ColorProps][ColorTokens.ring]
    val focusRingWidth = Effects.boxShadowFocusRing.spread

    UnstyledButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .fillMaxWidth()
            .height(TwDimensions.heightHToken9)
            .clip(shape)
            .border(borderWidth, colors.border, shape)
            .background(colors.background)
            .focusRing(
                interactionSource = interactionSource,
                width = focusRingWidth,
                color = focusRingColor,
                shape = shape,
            ),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = TwDimensions.paddingPxToken3)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken2),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * Displays the current selected value or the [placeholder] when nothing is selected.
 */
@Composable
fun SelectValue(
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val state = LocalSelectState.current
    val colors = resolveSelectTriggerColors()
    val text = state?.value ?: placeholder
    val color = if (state?.value == null) colors.placeholder else colors.content

    BasicText(
        text = text,
        modifier = modifier,
        style = TypographyStyles.textSmRegular.copy(color = color),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * The chevron icon displayed in the trigger.
 */
@Composable
fun SelectIcon(
    modifier: Modifier = Modifier,
    imageVector: ImageVector = Lucide.ChevronDown,
    contentDescription: String? = null,
) {
    val colors = resolveSelectTriggerColors()
    UnstyledIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(TwDimensions.heightHToken4),
        tint = colors.content,
    )
}

/**
 * A selectable row inside a [Select] popup or bottom sheet.
 */
@Composable
fun SelectItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = LocalSelectItemEnabled.current,
    closeOnClick: Boolean = LocalSelectState.current?.closeOnSelect ?: true,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = resolveSelectItemColors()
    val radius = Theme[DimProps][DimTokens.radiusSm]
    val shape = RoundedCornerShape(radius)
    val interactionSourceOrDefault = interactionSource ?: remember { MutableInteractionSource() }
    val isHovered by interactionSourceOrDefault.collectIsHoveredAsState()

    val background = when {
        selected -> colors.selectedBackground
        isHovered -> colors.hoverBackground
        else -> Color.Transparent
    }
    val contentColor = if (selected) colors.selectedContent else colors.content

    CompositionLocalProvider(LocalSelectItemContentColor provides contentColor) {
        val state = LocalSelectState.current
        val sheet = state?.sheet == true
        val reveal = remember {
            if (selected && !sheet && state?.multiple == false) BringIntoViewRequester() else null
        }
        val itemModifier = if (reveal == null) modifier else {
            var placed by remember { mutableStateOf(false) }
            if (placed) LaunchedEffect(reveal) { reveal.bringIntoView() }
            modifier.bringIntoViewRequester(reveal).onPlaced { placed = true }
        }
        UnstyledDropdownMenuItem(
            onClick = {
                onClick()
                if (sheet && closeOnClick) state.open.value = false
            },
            enabled = enabled,
            closeOnClick = !sheet && closeOnClick,
            interactionSource = interactionSourceOrDefault,
            indication = indication,
            modifier = itemModifier
                .alpha(if (enabled) 1f else 0.5f)
                .padding(horizontal = TwDimensions.paddingPxToken1, vertical = TwDimensions.paddingPPx)
                .fillMaxWidth()
                .clip(shape)
                .background(background)
                .padding(
                    horizontal = TwDimensions.paddingPxToken2,
                    vertical = TwDimensions.paddingPxToken1,
                ),
            content = {
                Row(
                    modifier = if (sheet) Modifier.fillMaxWidth().defaultMinSize(minHeight = BaseTokens.token44)
                    else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken2),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            },
        )
    }
}

internal val LocalSelectItemContentColor = compositionLocalOf { Color.Unspecified }

/**
 * Text label of a select item.
 */
@Composable
fun RowScope.SelectItemText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val color = LocalSelectItemContentColor.current
    BasicText(
        text = text,
        modifier = modifier.weight(1f),
        style = TypographyStyles.textSmRegular.copy(
            color = if (color != Color.Unspecified) color else resolveSelectItemColors().content,
        ),
    )
}

/**
 * Checkmark indicator shown next to selected items.
 */
@Composable
fun SelectItemIndicator(
    modifier: Modifier = Modifier,
) {
    val color = LocalSelectItemContentColor.current
    UnstyledIcon(
        imageVector = Lucide.Check,
        contentDescription = null,
        modifier = modifier.size(TwDimensions.heightHToken4),
        tint = if (color != Color.Unspecified) color else resolveSelectItemColors().selectedContent,
    )
}

/**
 * Horizontal separator between groups of items.
 */
@Composable
fun SelectSeparator(
    modifier: Modifier = Modifier,
) {
    val color = Theme[ColorProps][ColorTokens.border]
    UnstyledHorizontalSeparator(
        modifier = modifier.padding(vertical = TwDimensions.paddingPxToken1),
        color = color,
    )
}

/**
 * Group label rendered inside the popup.
 */
@Composable
fun SelectLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val color = Theme[ColorProps][ColorTokens.mutedForeground]
    BasicText(
        text = text,
        modifier = modifier.padding(
            horizontal = TwDimensions.paddingPxToken2,
            vertical = TwDimensions.paddingPxToken1,
        ),
        style = TypographyStyles.textXsMedium.copy(color = color),
    )
}
