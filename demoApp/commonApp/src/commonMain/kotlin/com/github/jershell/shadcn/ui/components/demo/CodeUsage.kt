package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.Lucide
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.scroll.HorizontalScrollbar
import com.github.jershell.shadcn.components.scroll.rememberCoalescedScrollbarState
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.button_usage
import com.github.jershell.shadcn.demoapp.generated.resources.code_usage_copied
import com.github.jershell.shadcn.demoapp.generated.resources.code_usage_copy
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownCodeBlock
import com.mikepenz.markdown.compose.elements.MarkdownCodeFence
import com.mikepenz.markdown.compose.elements.MarkdownHighlightedCode
import com.mikepenz.markdown.model.DefaultMarkdownColors
import com.mikepenz.markdown.model.DefaultMarkdownTypography
import dev.snipme.highlights.Highlights
import dev.snipme.highlights.model.SyntaxThemes
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CodeUsage(markdown: String, modifier: Modifier = Modifier) {
    val colors = Theme[ColorProps]
    val text = TypographyStyles.textSmRegular.copy(color = colors[ColorTokens.foreground])
    val code = text.copy(fontFamily = FontFamily.Monospace)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(BaseTokens.token8)) {
        Muted(stringResource(Res.string.button_usage))
        Markdown(
            content = markdown.trimIndent(),
            modifier = Modifier.fillMaxWidth(),
            colors = DefaultMarkdownColors(
                text = text.color,
                codeBackground = colors[ColorTokens.muted],
                inlineCodeBackground = colors[ColorTokens.muted],
                dividerColor = colors[ColorTokens.border],
                tableBackground = colors[ColorTokens.background],
            ),
            typography = DefaultMarkdownTypography(
                h1 = TypographyStyles.textN3xlBold,
                h2 = TypographyStyles.textN2xlSemiBold,
                h3 = TypographyStyles.textXlSemiBold,
                h4 = TypographyStyles.textLgSemiBold,
                h5 = TypographyStyles.textBaseSemiBold,
                h6 = TypographyStyles.textSmSemiBold,
                text = text,
                code = code,
                inlineCode = code,
                quote = text,
                paragraph = text,
                ordered = text,
                bullet = text,
                list = text,
                textLink = TextLinkStyles(style = SpanStyle(color = colors[ColorTokens.primary])),
                table = text,
            ),
            components = markdownComponents(
                codeFence = { MarkdownCodeFence(it.content, it.node, it.typography.code, ::UsageCodeBlock) },
                codeBlock = { MarkdownCodeBlock(it.content, it.node, it.typography.code, ::UsageCodeBlock) },
            ),
        )
    }
}

@Composable
private fun UsageCodeBlock(code: String, language: String?, style: TextStyle) {
    val scroll = rememberScrollState()
    val background = Theme[ColorProps][ColorTokens.muted]
    val dark = background.luminance() < style.color.luminance()
    Column(
        Modifier.fillMaxWidth()
            .background(background, RoundedCornerShape(Theme[DimProps][DimTokens.radiusMd]))
            .padding(horizontal = BaseTokens.token8)
            .padding(bottom = BaseTokens.token8),
    ) {
        SelectionContainer {
            Box(Modifier.fillMaxWidth().horizontalScroll(scroll).width(IntrinsicSize.Max)) {
                // The renderer caches highlights by code alone.
                key(code, language, dark) {
                    MarkdownHighlightedCode(
                        code = code,
                        language = language,
                        style = style,
                        highlightsBuilder = remember { Highlights.Builder().theme(SyntaxThemes.atom(dark)) },
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                HorizontalScrollbar(rememberCoalescedScrollbarState(scroll))
            }
            CopyCodeButton(code)
        }
    }
}

@Composable
private fun CopyCodeButton(code: String) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(code) { mutableStateOf(false) }
    if (copied) {
        LaunchedEffect(code) {
            delay(1500)
            copied = false
        }
    }
    Button(
        onClick = {
            clipboard.setText(AnnotatedString(code))
            copied = true
        },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
    ) {
        ButtonIcon(
            imageVector = if (copied) Lucide.Check else Lucide.Copy,
            contentDescription = stringResource(if (copied) Res.string.code_usage_copied else Res.string.code_usage_copy),
        )
    }
}
