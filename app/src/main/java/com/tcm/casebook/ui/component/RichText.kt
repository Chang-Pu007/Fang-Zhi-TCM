package com.tcm.casebook.ui.component

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * 简易富文本解析器，支持以下标记：
 *   <b>加粗</b>
 *   <i>斜体</i>
 *   <u>下划线</u>
 *   <s>删除线</s>
 *   <color=#RRGGBB>颜色</color>
 *   <size=16>字号</size>
 *   <h1>大标题</h1>
 *   <h2>小标题</h2>
 *   <quote>引用</quote>
 *
 * 同时兼容 Markdown 语法：
 *   **加粗**、*斜体*、# 标题、## 标题
 */
@Composable
fun RichText(
    text: String,
    modifier: Modifier = Modifier,
    baseFontSize: TextUnit = 15.sp,
    baseLineHeight: TextUnit = 24.sp,
    color: Color = Color.Unspecified
) {
    val annotated = parseRichText(text, baseFontSize)
    Text(
        text = annotated,
        modifier = modifier,
        fontSize = baseFontSize,
        lineHeight = baseLineHeight,
        color = color
    )
}

fun parseRichText(text: String, baseFontSize: TextUnit = 15.sp): AnnotatedString {
    val input = text.replace("\r\n", "\n").replace("\r", "\n")
    return buildAnnotatedString {
        // 先按行处理，以支持引用块和列表
        val lines = input.lines()
        lines.forEachIndexed { index, rawLine ->
            val line = rawLine.trimEnd()
            when {
                line.startsWith("> ") -> {
                    // 引用
                    withStyle(
                        SpanStyle(
                            color = Color.Gray,
                            fontStyle = FontStyle.Italic,
                            background = Color(0xFFF5F5F5)
                        )
                    ) {
                        appendInlineTags(line.removePrefix("> ").trimStart(), baseFontSize)
                    }
                }
                line.startsWith("# ") -> {
                    withStyle(SpanStyle(fontSize = baseFontSize * 1.5f, fontWeight = FontWeight.Bold)) {
                        appendInlineTags(line.removePrefix("# ").trimStart(), baseFontSize)
                    }
                }
                line.startsWith("## ") -> {
                    withStyle(SpanStyle(fontSize = baseFontSize * 1.25f, fontWeight = FontWeight.Bold)) {
                        appendInlineTags(line.removePrefix("## ").trimStart(), baseFontSize)
                    }
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    append("• ")
                    appendInlineTags(line.removePrefix("- ").removePrefix("* ").trimStart(), baseFontSize)
                }
                else -> {
                    appendInlineTags(line, baseFontSize)
                }
            }
            if (index < lines.lastIndex) append("\n")
        }
    }
}

private fun AnnotatedString.Builder.appendInlineTags(text: String, baseFontSize: TextUnit) {
    var remaining = text
    while (remaining.isNotEmpty()) {
        val match = findNextTag(remaining)
        if (match == null) {
            appendMarkdownInline(remaining, baseFontSize)
            break
        }
        // 匹配前的普通文本
        if (match.start > 0) {
            appendMarkdownInline(remaining.substring(0, match.start), baseFontSize)
        }
        // 处理标签内容
        val content = match.content
        val style = when (match.tag) {
            "b", "strong" -> SpanStyle(fontWeight = FontWeight.Bold)
            "i", "em" -> SpanStyle(fontStyle = FontStyle.Italic)
            "u" -> SpanStyle(textDecoration = TextDecoration.Underline)
            "s", "del" -> SpanStyle(textDecoration = TextDecoration.LineThrough)
            "h1" -> SpanStyle(fontSize = baseFontSize * 1.5f, fontWeight = FontWeight.Bold)
            "h2" -> SpanStyle(fontSize = baseFontSize * 1.25f, fontWeight = FontWeight.Bold)
            "quote" -> SpanStyle(color = Color.Gray, fontStyle = FontStyle.Italic)
            else -> {
                if (match.tag.startsWith("color=")) {
                    val hex = match.tag.removePrefix("color=")
                    SpanStyle(color = parseHexColor(hex))
                } else if (match.tag.startsWith("size=")) {
                    val size = match.tag.removePrefix("size=").toFloatOrNull() ?: baseFontSize.value
                    SpanStyle(fontSize = size.sp)
                } else {
                    SpanStyle()
                }
            }
        }
        withStyle(style) {
            appendInlineTags(content, baseFontSize)
        }
        remaining = remaining.substring(match.end)
    }
}

private fun AnnotatedString.Builder.appendMarkdownInline(text: String, baseFontSize: TextUnit) {
    var remaining = text
    // 先处理 ***bold+italic***
    val tripleRegex = Regex("\\*\\*\\*([^*]+)\\*\\*\\*")
    val boldRegex = Regex("\\*\\*([^*]+)\\*\\*")
    val italicRegex = Regex("\\*([^*]+)\\*")

    // 使用简单的顺序替换：先处理最复杂的模式
    while (remaining.isNotEmpty()) {
        val triple = tripleRegex.find(remaining)
        val bold = boldRegex.find(remaining)
        val italic = italicRegex.find(remaining)

        val next = listOfNotNull(triple, bold, italic).minByOrNull { it.range.first }
        if (next == null) {
            append(remaining)
            break
        }
        if (next.range.first > 0) {
            append(remaining.substring(0, next.range.first))
        }
        val content = next.groupValues[1]
        val style = when (next) {
            triple -> SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
            bold -> SpanStyle(fontWeight = FontWeight.Bold)
            else -> SpanStyle(fontStyle = FontStyle.Italic)
        }
        withStyle(style) { append(content) }
        remaining = remaining.substring(next.range.last + 1)
    }
}

private data class TagMatch(val start: Int, val end: Int, val tag: String, val content: String)

private fun findNextTag(text: String): TagMatch? {
    val regex = Regex("<(\\w+)(?:=([^>]+))?>(.*?)</\\1>", RegexOption.DOT_MATCHES_ALL)
    val match = regex.find(text) ?: return null
    val fullTag = match.groupValues[1] + (match.groupValues[2].let { if (it.isNotBlank()) "=$it" else "" })
    return TagMatch(
        start = match.range.first,
        end = match.range.last + 1,
        tag = fullTag,
        content = match.groupValues[3]
    )
}

private fun parseHexColor(hex: String): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        when (cleaned.length) {
            6 -> Color(android.graphics.Color.parseColor("#$cleaned"))
            8 -> {
                // ARGB -> RGBA for Compose
                val a = cleaned.substring(0, 2).toInt(16)
                val r = cleaned.substring(2, 4).toInt(16)
                val g = cleaned.substring(4, 6).toInt(16)
                val b = cleaned.substring(6, 8).toInt(16)
                Color(r, g, b, a)
            }
            else -> Color.DarkGray
        }
    } catch (_: Exception) {
        Color.DarkGray
    }
}
