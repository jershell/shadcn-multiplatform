package com.github.jershell.shadcn.components.separator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.separator_description

enum class SeparatorOrientation {
    Horizontal,
    Vertical,
}

/**
 * Line style of a [Separator], mirroring CSS `border-style`.
 */
enum class SeparatorStyle {
    /** Dotted line (`border-style: dotted`). */
    Dot,

    /** Continuous line (`border-style: solid`). Default. */
    Solid,

    /** Dashed line (`border-style: dashed`). */
    Dash,
}

/**
 * A visual separator styled after shadcn/ui.
 *
 * @param modifier Modifier applied to the separator.
 * @param orientation Line direction.
 * @param style Line style: [SeparatorStyle.Solid], [SeparatorStyle.Dash] or
 *   [SeparatorStyle.Dot].
 * @param decorative If false, exposes basic accessibility label.
 * @param thickness Line thickness.
 */
@Composable
fun Separator(
    modifier: Modifier = Modifier,
    orientation: SeparatorOrientation = SeparatorOrientation.Horizontal,
    style: SeparatorStyle = SeparatorStyle.Solid,
    decorative: Boolean = true,
    thickness: Dp = Theme[DimProps][DimTokens.borderWidth],
) {
    val color = Theme[ColorProps][ColorTokens.border]
    val separatorDescription = stringResource(Res.string.separator_description)
    val semanticsModifier = if (decorative) {
        Modifier
    } else {
        Modifier.semantics { contentDescription = separatorDescription }
    }

    val lineModifier = when (orientation) {
        SeparatorOrientation.Horizontal -> Modifier
            .fillMaxWidth()
            .height(thickness)
        SeparatorOrientation.Vertical -> Modifier
            .fillMaxHeight()
            .width(thickness)
    }

    Box(
        modifier = modifier
            .then(semanticsModifier)
            .then(lineModifier)
            .drawBehind {
                val strokeWidth = thickness.toPx()
                val (cap, pathEffect) = when (style) {
                    SeparatorStyle.Solid -> StrokeCap.Butt to null
                    SeparatorStyle.Dash -> StrokeCap.Butt to PathEffect.dashPathEffect(
                        floatArrayOf(4f * strokeWidth, 4f * strokeWidth),
                    )
                    SeparatorStyle.Dot -> StrokeCap.Round to PathEffect.dashPathEffect(
                        floatArrayOf(0f, 2f * strokeWidth),
                    )
                }
                val (start, end) = when (orientation) {
                    SeparatorOrientation.Horizontal ->
                        Offset(0f, size.height / 2f) to Offset(size.width, size.height / 2f)
                    SeparatorOrientation.Vertical ->
                        Offset(size.width / 2f, 0f) to Offset(size.width / 2f, size.height)
                }
                drawLine(
                    color = color,
                    start = start,
                    end = end,
                    strokeWidth = strokeWidth,
                    cap = cap,
                    pathEffect = pathEffect,
                )
            },
    )
}
