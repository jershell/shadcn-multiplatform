package com.github.jershell.shadcn.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

@Composable
internal actual fun isPhoneDevice(): Boolean = remember {
    isPhoneBrowser(
        userAgent = window.navigator.userAgent,
        mobileHint = browserReportsMobile(),
        hasTouch = window.navigator.maxTouchPoints > 0,
        screenWidth = window.screen.width,
        screenHeight = window.screen.height,
    )
}

private fun browserReportsMobile(): Boolean = js("navigator.userAgentData?.mobile === true")

internal fun isPhoneBrowser(
    userAgent: String,
    mobileHint: Boolean,
    hasTouch: Boolean,
    screenWidth: Int,
    screenHeight: Int,
): Boolean {
    val agent = userAgent.lowercase()
    return when {
        "ipad" in agent || "tablet" in agent || "kindle" in agent || "silk/" in agent -> false
        mobileHint || "iphone" in agent || "ipod" in agent || "windows phone" in agent -> true
        "android" in agent && "mobile" in agent -> true
        else -> hasTouch && hasPhoneScreen(minOf(screenWidth, screenHeight))
    }
}
