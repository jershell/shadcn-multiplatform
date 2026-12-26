package com.github.jershell.shadcn.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
internal actual fun isPhoneDevice(): Boolean =
    hasPhoneScreen(LocalConfiguration.current.smallestScreenWidthDp)
