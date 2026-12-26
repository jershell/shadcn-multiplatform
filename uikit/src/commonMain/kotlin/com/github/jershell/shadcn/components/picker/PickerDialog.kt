package com.github.jershell.shadcn.components.picker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.composeunstyled.DialogProperties
import com.github.jershell.shadcn.components.dialog.Dialog
import com.github.jershell.shadcn.components.dialog.DialogFooter
import com.github.jershell.shadcn.components.dialog.DialogTitle
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.TwDimensions

@Composable
internal fun PickerDialog(
    title: String,
    onDismissRequest: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    val onOpenChange: (Boolean) -> Unit = { if (!it) onDismissRequest() }
    when (val presentation = LocalPickerPresentation.current) {
        PickerPresentation.Popup -> Dialog(
            open = true,
            onOpenChange = onOpenChange,
            properties = DialogProperties(dismissOnClickOutside = false),
            maxWidth = BaseTokens.token384,
            contentPadding = TwDimensions.paddingPxToken4,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken4)) {
                DialogTitle(title, Modifier.padding(end = BaseTokens.token32))
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) { content() }
                DialogFooter(content = actions)
            }
        }
        is PickerPresentation.BottomSheet -> PickerSheet(
            open = true,
            onOpenChange = onOpenChange,
            presentation = presentation,
            footer = { DialogFooter(Modifier.widthIn(max = BaseTokens.token384), content = actions) },
        ) {
            Column(
                modifier = Modifier.widthIn(max = BaseTokens.token384).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken4),
            ) {
                DialogTitle(title)
                content()
            }
        }
    }
}
