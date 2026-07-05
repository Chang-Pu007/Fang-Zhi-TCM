package com.tcm.casebook.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 通用富文本工具栏，支持加粗、斜体、下划线、删除线、颜色、字号、引用、背景高亮。
 * 通过包装/插入标记语法来操作 TextFieldValue。
 */
@Composable
fun RichTextToolbar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }
    var showSizePicker by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }

    val textColor = Color(0xFF666666)
    val activeColor = Color(0xFF5A9E8F)
    val dividerColor = Color(0xFFEEEEEE)

    fun wrapTag(tag: String, endTag: String = "[/$tag]") {
        val sel = value.selection
        if (sel.start < 0 || sel.end > value.text.length) return
        val start = sel.start.coerceAtMost(sel.end)
        val end = sel.start.coerceAtLeast(sel.end)
        val before = value.text.substring(0, start)
        val selected = if (start != end) value.text.substring(start, end) else ""
        val after = value.text.substring(end)
        val open = "[$tag]"
        val close = endTag
        val newText = if (selected.isNotEmpty()) "$before$open$selected$close$after" else "$before$open$close$after"
        val newCursor = if (selected.isNotEmpty()) start + open.length + selected.length + close.length else start + open.length
        onValueChange(value.copy(text = newText, selection = TextRange(newCursor)))
    }

    fun toggleTag(tag: String, endTag: String = "[/$tag]") {
        val sel = value.selection
        if (sel.start < 0 || sel.end > value.text.length) return
        val start = sel.start.coerceAtMost(sel.end)
        val end = sel.start.coerceAtLeast(sel.end)
        val open = "[$tag]"
        val close = endTag
        val text = value.text

        if (start == end) {
            // 光标模式：检查是否在空标签对内
            val beforeText = text.substring(0, start)
            val lastOpen = beforeText.lastIndexOf(open)
            val lastClose = beforeText.lastIndexOf(close)
            if (lastOpen > lastClose) {
                val nextClose = text.indexOf(close, start)
                if (nextClose >= 0 && nextClose == start) {
                    // 移除空标签
                    val newText = text.substring(0, lastOpen) + text.substring(nextClose + close.length)
                    onValueChange(value.copy(text = newText, selection = TextRange(lastOpen)))
                    return
                }
            }
            wrapTag(tag, endTag)
            return
        }

        val selectedText = text.substring(start, end)

        // 1) 选中的文字本身被该标签直接包裹 -> 移除
        if (selectedText.startsWith(open) && selectedText.endsWith(close)) {
            val inner = selectedText.removePrefix(open).removeSuffix(close)
            val newText = text.substring(0, start) + inner + text.substring(end)
            onValueChange(value.copy(text = newText, selection = TextRange(start, start + inner.length)))
            return
        }

        // 2) 从 start 往前搜索，找第一个其 close 在 end 之后（含）的 open 标签
        //    说明选中区域被该标签对覆盖，移除整个标签对
        var openPos = text.lastIndexOf(open, start)
        while (openPos >= 0) {
            val closePos = text.indexOf(close, openPos + open.length)
            if (closePos < 0) break
            if (closePos >= end) {
                val inner = text.substring(openPos + open.length, closePos)
                val newText = text.substring(0, openPos) + inner + text.substring(closePos + close.length)
                val newCursor = openPos
                onValueChange(value.copy(text = newText, selection = TextRange(newCursor, newCursor + inner.length)))
                return
            }
            // 该 close 在 end 之前，继续往前找
            openPos = text.lastIndexOf(open, openPos - 1)
        }

        // 3) 选中的文字刚好紧贴在外层标签之间 -> 移除
        val before = text.substring(0, start)
        val after = text.substring(end)
        if (before.endsWith(open) && after.startsWith(close)) {
            val newText = before.removeSuffix(open) + selectedText + after.removePrefix(close)
            val newCursor = start - open.length
            onValueChange(value.copy(text = newText, selection = TextRange(newCursor, newCursor + selectedText.length)))
            return
        }

        wrapTag(tag, endTag)
    }

    fun wrapWithParam(tag: String, param: String) {
        val sel = value.selection
        if (sel.start < 0 || sel.end > value.text.length) return
        val start = sel.start.coerceAtMost(sel.end)
        val end = sel.start.coerceAtLeast(sel.end)
        val before = value.text.substring(0, start)
        val selected = if (start != end) value.text.substring(start, end) else ""
        val after = value.text.substring(end)
        val open = "[$tag:$param]"
        val close = "[/$tag]"
        val newText = if (selected.isNotEmpty()) "$before$open$selected$close$after" else "$before$open$close$after"
        val newCursor = if (selected.isNotEmpty()) start + open.length + selected.length + close.length else start + open.length
        onValueChange(value.copy(text = newText, selection = TextRange(newCursor)))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarButton("B", isBold = true, onClick = { toggleTag("b") })
            ToolbarButton("I", isItalic = true, onClick = { toggleTag("i") })
            ToolbarButton("U", isUnderline = true, onClick = { toggleTag("u") })
            ToolbarButton("S", isStrikethrough = true, onClick = { toggleTag("del", "[/del]") })

            Box(modifier = Modifier.height(20.dp).width(1.dp).background(dividerColor))

            ToolbarButton("A", onClick = { showColorPicker = !showColorPicker; showSizePicker = false; showBgPicker = false })
            ToolbarButton("T", isSmall = true, onClick = { showSizePicker = !showSizePicker; showColorPicker = false; showBgPicker = false })
            ToolbarButton("\"", onClick = { wrapTag("quote", "[/quote]") })
            ToolbarButton("✎", onClick = { showBgPicker = !showBgPicker; showColorPicker = false; showSizePicker = false })
        }

        if (showColorPicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("#333333", "#E74C3C", "#5A9E8F", "#4A90E2", "#B87333", "#9B59B6").forEach { hex ->
                    val c = Color(android.graphics.Color.parseColor(hex))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(0.5.dp, Color.LightGray, CircleShape)
                            .clickable {
                                wrapWithParam("c", hex)
                                showColorPicker = false
                            }
                    )
                }
            }
        }

        if (showSizePicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(12, 14, 16, 18, 20, 24).forEach { size ->
                    TextButton(
                        onClick = {
                            wrapWithParam("s", size.toString())
                            showSizePicker = false
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(size.toString(), fontSize = 12.sp, color = textColor)
                    }
                }
            }
        }

        if (showBgPicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("#FFF3CD", "#D4EDDA", "#D1ECF1", "#F8D7DA", "#E2E3E5", "#FFF8E1").forEach { hex ->
                    val c = Color(android.graphics.Color.parseColor(hex))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(c)
                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(3.dp))
                            .clickable {
                                wrapWithParam("bg", hex)
                                showBgPicker = false
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarButton(
    text: String,
    onClick: () -> Unit,
    isBold: Boolean = false,
    isItalic: Boolean = false,
    isUnderline: Boolean = false,
    isStrikethrough: Boolean = false,
    isSmall: Boolean = false
) {
    val annotated = buildAnnotatedString {
        withStyle(
            SpanStyle(
                fontSize = if (isSmall) 11.sp else 14.sp,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (isItalic) FontStyle.Italic else null,
                color = Color(0xFF666666),
                textDecoration = when {
                    isUnderline -> TextDecoration.Underline
                    isStrikethrough -> TextDecoration.LineThrough
                    else -> null
                }
            )
        ) {
            append(text)
        }
    }
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Text(annotated)
    }
}
