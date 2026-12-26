package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.components.switch.Switch
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.pickers_use_sheet
import com.github.jershell.shadcn.theme.BaseTokens
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PickerDemo(content: @Composable () -> Unit) {
    val inherited = LocalPickerPresentation.current
    var useSheet by remember(inherited) { mutableStateOf(inherited is PickerPresentation.BottomSheet) }
    val label = stringResource(Res.string.pickers_use_sheet)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BaseTokens.token8)) {
        Switch(useSheet, { useSheet = it }, Modifier.semantics { contentDescription = label })
        P(label)
    }
    val presentation = if (useSheet) PickerPresentation.BottomSheet() else PickerPresentation.Popup
    CompositionLocalProvider(LocalPickerPresentation provides presentation, content = content)
}
