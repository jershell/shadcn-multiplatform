package com.github.jershell.shadcn.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.composeunstyled.DialogProperties
import com.composeunstyled.PortalHost
import com.composeunstyled.ThumbVisibility
import com.composeunstyled.rememberScrollbarState
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.drawer.DragHandle
import com.github.jershell.shadcn.components.drawer.ModalSheet
import com.github.jershell.shadcn.components.scroll.VerticalScrollbar
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.dialog_close
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.TwDimensions
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DialogSurface(
    open: Boolean,
    title: String,
    description: String?,
    onDismissRequest: () -> Unit,
    presentation: DialogPresentation,
    dismissPolicy: DialogDismissPolicy,
    modifier: Modifier,
    maxWidth: Dp,
    contentPadding: Dp,
    scrollContent: Boolean,
    actions: (@Composable FlowRowScope.() -> Unit)?,
    content: (@Composable DialogScope.() -> Unit)?,
) {
    val sheet = presentation == DialogPresentation.BottomSheet
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    val scope = remember {
        object : DialogScope {
            override fun close() = currentDismiss()
        }
    }
    val layout: @Composable () -> Unit = {
        DialogFormLayout(
            title = title,
            description = description,
            sheet = sheet,
            dismissPolicy = dismissPolicy,
            padding = contentPadding,
            scrollContent = scrollContent,
            scope = scope,
            actions = actions,
            content = content,
        )
    }

    if (sheet) {
        ModalSheet(
            open = open,
            onDismiss = onDismissRequest,
            modifier = Modifier.safeDrawingPadding().then(modifier).onKeyEvent { event ->
                if (dismissPolicy.dismissOnBackPress && event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Escape || event.key == Key.Back)
                ) {
                    currentDismiss()
                    true
                } else false
            },
            draggable = dismissPolicy.dismissOnSwipe,
            dismissOnBackPress = dismissPolicy.dismissOnBackPress,
            dismissOnClickOutside = dismissPolicy.dismissOnClickOutside,
            controlled = true,
        ) {
            PortalHost { layout() }
        }
    } else {
        Dialog(
            open = open,
            onOpenChange = { if (!it) currentDismiss() },
            modifier = Modifier.safeDrawingPadding().then(modifier),
            maxWidth = maxWidth,
            contentPadding = contentPadding,
            showCloseButton = dismissPolicy.showCloseButton,
            properties = DialogProperties(
                dismissOnBackPress = dismissPolicy.dismissOnBackPress,
                dismissOnClickOutside = dismissPolicy.dismissOnClickOutside,
            ),
        ) { layout() }
    }
}

@Composable
private fun DialogFormLayout(
    title: String,
    description: String?,
    sheet: Boolean,
    dismissPolicy: DialogDismissPolicy,
    padding: Dp,
    scrollContent: Boolean,
    scope: DialogScope,
    actions: (@Composable FlowRowScope.() -> Unit)?,
    content: (@Composable DialogScope.() -> Unit)?,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxHeight < BaseTokens.token160
        val gap = if (compact) BaseTokens.token4 else TwDimensions.gapGapToken3
        val sheetPadding = if (compact) minOf(padding, BaseTokens.token4) else padding
        val close = dismissPolicy.showCloseButton
        val handle = sheet && dismissPolicy.dismissOnSwipe && !compact
        Column(
            modifier = if (sheet) Modifier.padding(
                start = padding,
                top = if (handle) BaseTokens.token0 else sheetPadding,
                end = padding,
                bottom = sheetPadding,
            ) else Modifier,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (handle) DragHandle()
            if (title.isNotBlank() || (sheet && close)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (title.isNotBlank()) {
                            DialogTitle(title, if (!sheet && close) Modifier.padding(end = BaseTokens.token32) else Modifier)
                        }
                    }
                    if (sheet && close) {
                        Button(onClick = scope::close, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm) {
                            ButtonIcon(Lucide.X, stringResource(Res.string.dialog_close))
                        }
                    }
                }
            }
            if (!description.isNullOrBlank() || content != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    horizontalArrangement = Arrangement.spacedBy(BaseTokens.token4),
                ) {
                    Column(
                        modifier = Modifier.weight(1f).then(
                            if (scrollContent) Modifier.verticalScroll(scroll) else Modifier,
                        ),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        if (!description.isNullOrBlank()) DialogDescription(description)
                        content?.invoke(scope)
                    }
                    if (scrollContent && scroll.viewportSize > 0 && (scroll.canScrollForward || scroll.canScrollBackward)) {
                        VerticalScrollbar(
                            scrollbarState = rememberScrollbarState(scroll),
                            thumbVisibility = ThumbVisibility.AlwaysVisible,
                        )
                    }
                }
            }
            if (actions != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken2, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(BaseTokens.token4),
                    content = actions,
                )
            }
        }
    }
}
