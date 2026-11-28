package com.github.jershell.shadcn.components.bottomnavbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens

/**
 * Resolved colors for a [BottomNavBar] item.
 */
internal data class BottomNavBarColors(
    val tint: Color,
    val badgeBackground: Color,
    val badgeContent: Color,
)

@Composable
internal fun resolveBottomNavBarColors(
    selected: Boolean,
    isHovered: Boolean,
): BottomNavBarColors {
    val foreground = Theme[ColorProps][ColorTokens.foreground]
    val mutedForeground = Theme[ColorProps][ColorTokens.mutedForeground]
    val destructive = Theme[ColorProps][ColorTokens.destructive]
    val primaryForeground = Theme[ColorProps][ColorTokens.primaryForeground]

    val tint = when {
        selected -> foreground
        isHovered -> foreground.copy(alpha = 0.7f)
        else -> mutedForeground
    }

    return BottomNavBarColors(
        tint = tint,
        badgeBackground = destructive,
        badgeContent = primaryForeground,
    )
}
