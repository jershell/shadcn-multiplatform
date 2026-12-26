package com.github.jershell.shadcn.components.picker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.drawer.Drawer
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.picker_done
import com.github.jershell.shadcn.theme.TwDimensions
import org.jetbrains.compose.resources.stringResource

sealed interface PickerPresentation {
    data object Popup : PickerPresentation

    data class BottomSheet(
        val showCloseButton: Boolean = true,
        val dismissOnBackPress: Boolean = true,
        val dismissOnClickOutside: Boolean = false,
        val dismissOnSwipe: Boolean = true,
    ) : PickerPresentation {
        internal val canDismiss: Boolean
            get() = showCloseButton || dismissOnBackPress || dismissOnClickOutside || dismissOnSwipe
    }
}

/** Controls how DatePicker and Select open in this subtree. The host decides when to use a sheet. */
val LocalPickerPresentation = compositionLocalOf<PickerPresentation> { PickerPresentation.Popup }

@Composable
internal fun PickerSheet(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    presentation: PickerPresentation.BottomSheet,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val safeBottom = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val safeHorizontal = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    val actions: (@Composable () -> Unit)? = if (footer != null || presentation.canDismiss) {
        footer
    } else {
        {
            Button(onClick = { onOpenChange(false) }) {
                ButtonText(stringResource(Res.string.picker_done))
            }
        }
    }
    Drawer(
        open = open,
        onOpenChange = onOpenChange,
        draggable = presentation.dismissOnSwipe,
        showCloseButton = presentation.showCloseButton,
        dismissOnBackPress = presentation.dismissOnBackPress,
        dismissOnClickOutside = presentation.dismissOnClickOutside,
        offsetForIme = true,
        bottomSheetFooter = actions?.let {
            {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .windowInsetsPadding(safeHorizontal)
                        .windowInsetsPadding(safeBottom)
                        .padding(TwDimensions.paddingPxToken3),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { it() }
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .windowInsetsPadding(safeHorizontal)
                .then(if (actions == null) Modifier.windowInsetsPadding(safeBottom) else Modifier)
                .padding(TwDimensions.paddingPxToken3),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}
