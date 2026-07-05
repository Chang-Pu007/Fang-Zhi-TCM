package com.tcm.casebook.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * 将标记文本解析为 AnnotatedString 用于预览显示。
 * 支持的标记：[b], [i], [u], [del], [c:#RRGGBB], [s:NN], [bg:#RRGGBB], [quote]
 */
fun parseRichTextPreview(text: String): androidx.compose.ui.text.AnnotatedString {
    return buildAnnotatedString {
        val tagPattern = Regex("""\[(/?)(b|i|u|del|quote|c(?::#?[0-9A-Fa-f]{6})?|s(?::\d+)?|bg(?::#?[0-9A-Fa-f]{6})?)\]""")
        val matches = tagPattern.findAll(text).toList()

        if (matches.isEmpty()) {
            append(text)
            return@buildAnnotatedString
        }

        data class StyleFrame(
            val bold: Boolean = false,
            val italic: Boolean = false,
            val underline: Boolean = false,
            val strikethrough: Boolean = false,
            val color: Color? = null,
            val fontSize: TextUnit? = null,
            val bgColor: Color? = null,
            val quote: Boolean = false
        )

        val stack = mutableListOf<StyleFrame>()
        var current = StyleFrame()
        var pos = 0

        fun pushFrame(tag: String) {
            stack.add(current)
            current = when {
                tag == "b" -> current.copy(bold = true)
                tag == "i" -> current.copy(italic = true)
                tag == "u" -> current.copy(underline = true)
                tag == "del" -> current.copy(strikethrough = true)
                tag == "quote" -> current.copy(quote = true)
                tag.startsWith("c:") -> {
                    val hex = tag.removePrefix("c:")
                    current.copy(color = parseColorSafe(hex))
                }
                tag.startsWith("s:") -> {
                    val size = tag.removePrefix("s:").toIntOrNull() ?: 14
                    current.copy(fontSize = size.sp)
                }
                tag.startsWith("bg:") -> {
                    val hex = tag.removePrefix("bg:")
                    current.copy(bgColor = parseColorSafe(hex))
                }
                else -> current
            }
        }

        fun popFrame() {
            if (stack.isNotEmpty()) {
                current = stack.removeAt(stack.size - 1)
            }
        }

        fun applyStyle(block: () -> Unit) {
            val style = SpanStyle(
                fontWeight = if (current.bold) FontWeight.Bold else null,
                fontStyle = if (current.italic) FontStyle.Italic else null,
                color = current.color ?: Color.Unspecified,
                fontSize = current.fontSize ?: TextUnit.Unspecified,
                background = current.bgColor ?: Color.Unspecified,
                textDecoration = when {
                    current.underline && current.strikethrough -> TextDecoration.Underline + TextDecoration.LineThrough
                    current.underline -> TextDecoration.Underline
                    current.strikethrough -> TextDecoration.LineThrough
                    else -> null
                }
            )
            if (current.quote) {
                withStyle(style.copy(background = Color(0xFFF5F5F5))) {
                    append("│ ")
                    block()
                }
            } else {
                withStyle(style) {
                    block()
                }
            }
        }

        for (match in matches) {
            if (match.range.first > pos) {
                val plain = text.substring(pos, match.range.first)
                applyStyle { append(plain) }
            }
            val fullTag = match.groupValues[2]
            val isClose = match.groupValues[1] == "/"
            if (isClose) {
                popFrame()
            } else {
                pushFrame(fullTag)
            }
            pos = match.range.last + 1
        }
        if (pos < text.length) {
            val plain = text.substring(pos)
            applyStyle { append(plain) }
        }
    }
}

private fun parseColorSafe(hex: String): Color {
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { Color(0xFF333333) }
}

@Composable
fun RichTextPreview(
    text: String,
    modifier: Modifier = Modifier,
    baseFontSize: TextUnit = 16.sp,
    baseLineHeight: TextUnit = 26.sp
) {
    val annotated = parseRichTextPreview(text)
    Text(
        text = annotated,
        modifier = modifier,
        style = androidx.compose.ui.text.TextStyle(
            fontSize = baseFontSize,
            lineHeight = baseLineHeight,
            color = Color(0xFF333333)
        )
    )
}
