package com.github.jershell.shadcn.components.table

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.table_select_all
import org.jetbrains.compose.resources.stringResource

/**
 * Selects or clears [rowKeys] in a [Table] header. Keys outside this page or filter
 * stay selected. Clicking a partial selection adds the remaining rows.
 */
@Composable
fun <K : Any> TableSelectAllCheckbox(
    rowKeys: Set<K>,
    selectedKeys: Set<K>,
    onSelectionChange: (Set<K>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accessibilityLabel: String = stringResource(Res.string.table_select_all),
) {
    val state = selectionState(rowKeys.count { it in selectedKeys }, rowKeys.size)
    Checkbox(
        state = state,
        onClick = {
            onSelectionChange(if (state == ToggleableState.On) selectedKeys - rowKeys else selectedKeys + rowKeys)
        },
        modifier = modifier,
        enabled = enabled && rowKeys.isNotEmpty(),
        accessibilityLabel = accessibilityLabel,
    )
}

internal fun selectionState(selected: Int, total: Int): ToggleableState = when (selected) {
    0 -> ToggleableState.Off
    total -> ToggleableState.On
    else -> ToggleableState.Indeterminate
}
