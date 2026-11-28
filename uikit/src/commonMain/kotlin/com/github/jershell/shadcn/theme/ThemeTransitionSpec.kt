package com.github.jershell.shadcn.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color

/**
 * Default transition used when the theme switches between color schemes (light/dark):
 * a 300 ms tween applied to every color token and the default content color.
 *
 * Pass a custom [AnimationSpec] to `ShadcnTheme` / `ShadcnUI` via the
 * `colorSchemeTransitionSpec` parameter; `null` falls back to this value.
 */
public val DefaultColorSchemeTransitionSpec: AnimationSpec<Color> = tween(durationMillis = 300)
