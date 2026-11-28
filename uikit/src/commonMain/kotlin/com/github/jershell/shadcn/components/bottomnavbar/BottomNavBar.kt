package com.github.jershell.shadcn.components.bottomnavbar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composeunstyled.UnstyledButton
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.icon.ShadcnIcon
import com.github.jershell.shadcn.components.icon.ShadcnIconContent
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.TypographyStyles

private val NavBarHeight = 64.dp
private val NavBarHorizontalPadding = 8.dp
private val NavBarVerticalPadding = 6.dp
private val NavItemSpacing = 4.dp
private val ItemVerticalPadding = 4.dp
private val ItemContentGap = 2.dp
private val ItemIconSize = 24.dp
private val BadgeMinWidth = 18.dp
private val BadgeHorizontalPadding = 5.dp
private val BadgeVerticalPadding = 1.dp
private val BadgeOffsetX = 10.dp
private val BadgeOffsetY = (-8).dp
private val DotSize = 8.dp
private val DotOffsetX = 10.dp
private val DotOffsetY = (-4).dp
private const val PressedScale = 0.90f

/**
 * A bottom navigation bar: a row of [BottomNavBarItem] entries, each an icon with a
 * label underneath, sharing the available width equally.
 *
 * Selection is controlled by the caller through [BottomNavBarItem.selected]; the bar
 * itself is a pure container.
 *
 * @param modifier Modifier applied to the bar container.
 * @param content The items; add them with [BottomNavBarItem].
 */
@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(NavBarHeight)
            .background(Theme[ColorProps][ColorTokens.background])
            .padding(horizontal = NavBarHorizontalPadding, vertical = NavBarVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(NavItemSpacing),
        content = content,
    )
}

/**
 * A single [BottomNavBar] entry: an icon, a label, and optionally a count [badgeCount]
 * or a [showDot] indicator over the icon. Must be composed within a [BottomNavBar].
 *
 * The item scales down slightly while pressed and tints its icon/label by selection and
 * hover state (selected → `foreground`, hovered → `foreground/70`, otherwise
 * `mutedForeground`).
 *
 * @param selected Whether this item is the currently selected one.
 * @param onClick Called when the item is clicked.
 * @param icon The item icon.
 * @param label The item label, also used as the icon content description.
 * @param modifier Modifier applied to the item.
 * @param badgeCount When not null, shows a count badge over the icon (capped at `+99`).
 * @param showDot When true (and [badgeCount] is null), shows a dot over the icon.
 */
@Composable
fun RowScope.BottomNavBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ShadcnIcon,
    label: String,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
    showDot: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (pressed) PressedScale else 1f, label = "bottomNavPress")

    val colors = resolveBottomNavBarColors(selected = selected, isHovered = hovered)

    UnstyledButton(
        onClick = onClick,
        interactionSource = interactionSource,
        indication = null,
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(vertical = ItemVerticalPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ItemContentGap),
        ) {
            Box(contentAlignment = Alignment.Center) {
                ShadcnIconContent(
                    icon = icon,
                    contentDescription = label,
                    modifier = Modifier.size(ItemIconSize),
                    tint = colors.tint,
                )
                when {
                    badgeCount != null -> CountBadge(
                        count = badgeCount,
                        background = colors.badgeBackground,
                        content = colors.badgeContent,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                    showDot -> DotBadge(
                        background = colors.badgeBackground,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
            BasicText(
                text = label,
                style = TypographyStyles.textXsMedium.copy(color = colors.tint),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CountBadge(
    count: Int,
    background: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .offset(x = BadgeOffsetX, y = BadgeOffsetY)
            .widthIn(BadgeMinWidth)
            .background(background, CircleShape)
            .padding(horizontal = BadgeHorizontalPadding, vertical = BadgeVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = if (count > 99) "+99" else count.toString(),
            style = TypographyStyles.textXsMedium.copy(color = content),
            maxLines = 1,
        )
    }
}

@Composable
private fun DotBadge(
    background: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .offset(x = DotOffsetX, y = DotOffsetY)
            .size(DotSize)
            .background(background, CircleShape),
    )
}
