package com.github.jershell.shadcn.components.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composeunstyled.UnstyledIcon
import com.composeunstyled.UnstyledTriStateCheckbox
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.theme.TwDimensions
import com.github.jershell.shadcn.theme.TypographyStyles

/**
 * A checkbox styled after shadcn/ui.
 *
 * The whole row is clickable when a [label] is provided. For a partial selection use the [ToggleableState] overload.
 *
 * @param checked Whether the checkbox is checked.
 * @param onCheckedChange Called when the checked state changes.
 * @param enabled Whether the checkbox is interactive.
 * @param label Optional text label rendered next to the checkbox.
 * @param accessibilityLabel Label announced by screen readers; defaults to [label].
 *   Use it alone (without [label]) for icon-only checkboxes, e.g. row selection in a
 *   table (shadcn `aria-label`), where no text must be rendered.
 */
@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    accessibilityLabel: String? = label,
) {
    Checkbox(
        state = ToggleableState(checked),
        onClick = { onCheckedChange(!checked) },
        modifier = modifier,
        enabled = enabled,
        label = label,
        accessibilityLabel = accessibilityLabel,
    )
}

/** Displays a minus for [ToggleableState.Indeterminate]. The caller decides what a click selects. */
@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    accessibilityLabel: String? = label,
) {
    val checked = state != ToggleableState.Off
    val colors = resolveCheckboxColors()
    val radius = Theme[DimProps][DimTokens.radiusSm]
    val shape = RoundedCornerShape(radius)
    val borderWidth = Theme[DimProps][DimTokens.borderWidth]

    UnstyledTriStateCheckbox(
        value = state,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        accessibilityLabel = accessibilityLabel,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(TwDimensions.heightHToken4)
                    .alpha(if (enabled) 1f else 0.5f)
                    .clip(shape)
                    .border(
                        width = borderWidth,
                        color = if (checked) Color.Transparent else colors.border,
                        shape = shape,
                    )
                    .background(
                        if (checked) colors.checkedBackground else colors.background,
                        shape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    UnstyledIcon(
                        imageVector = if (state == ToggleableState.Indeterminate) Lucide.Minus else Lucide.Check,
                        contentDescription = null,
                        modifier = Modifier.size(TwDimensions.heightHToken3),
                        tint = colors.checkedContent,
                    )
                }
            }

            if (label != null) {
                BasicText(
                    text = label,
                    style = TypographyStyles.textSmRegular.copy(
                        color = if (enabled) colors.content else colors.content.copy(alpha = 0.5f),
                    ),
                )
            }
        }
    }
}
