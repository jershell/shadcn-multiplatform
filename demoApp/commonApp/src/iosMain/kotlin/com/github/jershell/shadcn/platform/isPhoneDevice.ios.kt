package com.github.jershell.shadcn.platform

import androidx.compose.runtime.Composable
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIDevice
import platform.UIKit.UIUserInterfaceIdiomPhone

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun isPhoneDevice(): Boolean =
    UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPhone
