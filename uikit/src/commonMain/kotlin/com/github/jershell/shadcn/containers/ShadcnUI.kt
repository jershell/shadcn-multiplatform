package com.github.jershell.shadcn.containers

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.composeunstyled.ModalHost
import com.composeunstyled.PortalHost
import com.composeunstyled.TooltipHost
import com.github.jershell.shadcn.components.dialog.DialogHost
import com.github.jershell.shadcn.components.toast.ToastHost
import com.github.jershell.shadcn.components.toast.ToasterConfig
import com.github.jershell.shadcn.theme.Mode
import com.github.jershell.shadcn.theme.ShadcnPreset
import com.github.jershell.shadcn.theme.ShadcnTheme

/** Application root with the default dialog and toast queues. */
@Composable
fun ShadcnUI(
    mode: Mode = if (isSystemInDarkTheme()) Mode.Dark else Mode.Light,
    onModeChanged: @Composable (mode: Mode) -> Unit = {},
    preset: ShadcnPreset? = null,
    colorSchemeTransitionSpec: AnimationSpec<Color>? = null,
    content: @Composable () -> Unit,
) {
    ShadcnUI(
        mode = mode,
        onModeChanged = onModeChanged,
        preset = preset,
        colorSchemeTransitionSpec = colorSchemeTransitionSpec,
        toasterConfig = ToasterConfig(),
        content = content,
    )
}

/**
 * Application root with configurable overlays. [toastHost] receives [toasterConfig].
 * Each slot replaces its default host. Pass null to omit that host without clearing its queue.
 * Tooltips, portals and modals remain available to [content] in all configurations.
 */
@Composable
fun ShadcnUI(
    mode: Mode = if (isSystemInDarkTheme()) Mode.Dark else Mode.Light,
    onModeChanged: @Composable (mode: Mode) -> Unit = {},
    preset: ShadcnPreset? = null,
    colorSchemeTransitionSpec: AnimationSpec<Color>? = null,
    toasterConfig: ToasterConfig = ToasterConfig(),
    dialogHost: (@Composable () -> Unit)? = { DialogHost() },
    toastHost: (@Composable (config: ToasterConfig) -> Unit)? = { ToastHost(config = it) },
    content: @Composable () -> Unit,
) {
    ShadcnTheme(
        preset = preset,
        mode = mode,
        onModeChanged = onModeChanged,
        colorSchemeTransitionSpec = colorSchemeTransitionSpec,
    ) {
        TooltipHost {
            ModalHost {
                PortalHost(modifier = Modifier.fillMaxSize()) {
                    content()
                }
                dialogHost?.invoke()
                toastHost?.invoke(toasterConfig)
            }
        }
    }
}
