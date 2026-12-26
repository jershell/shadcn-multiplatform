package com.github.jershell.shadcn.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.theme.BaseTokens

@Composable
internal expect fun isPhoneDevice(): Boolean

internal fun hasPhoneScreen(shortSide: Int): Boolean =
    shortSide > 0 && shortSide.dp < BaseTokens.token600
