package com.tcm.casebook.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RICH_TEXT_TAG_PATTERN = Regex("""\[(/?)(b|i|u|del|quote|c(?::#?[0-9A-Fa-f]{6})?|s(?::\d+)?|bg(?::#?[0-9A-Fa-f]{6})?)\]""")

/**
 * VisualTransformation：隐藏富文本标记字符，使 TextField 只显示纯文本内容。
 * 例如 [b]Hello[/b] 在输入框中显示为 Hello，光标位置自动映射。
 * 使用单例避免每次输入都创建新实例。
 */
object RichTextVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        val matches = RICH_TEXT_TAG_PATTERN.findAll(original).toList()

        if (matches.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val transformed = original.replace(RICH_TEXT_TAG_PATTERN, "")
        val transformedLen = transformed.length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, original.length)
                var tCount = 0
                var oPos = 0
                var matchIdx = 0
                while (oPos < clamped) {
                    if (matchIdx < matches.size && matches[matchIdx].range.first == oPos) {
                        oPos = matches[matchIdx].range.last + 1
                        matchIdx++
                    } else {
                        tCount++
                        oPos++
                    }
                }
                return tCount.coerceIn(0, transformedLen)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, transformedLen)
                var tCount = 0
                var oPos = 0
                var matchIdx = 0
                while (oPos < original.length && tCount < clamped) {
                    if (matchIdx < matches.size && matches[matchIdx].range.first == oPos) {
                        oPos = matches[matchIdx].range.last + 1
                        matchIdx++
                    } else {
                        tCount++
                        oPos++
                    }
                }
                return oPos.coerceIn(0, original.length)
            }
        }

        return TransformedText(AnnotatedString(transformed), mapping)
    }
}

/**
 * 所见即所得编辑器。
 * 底层显示格式化预览（RichTextPreview），上层覆盖一个透明 BasicTextField 接收输入，只保留光标。
 * 通过 VisualTransformation 保证光标位置与底层预览完全对齐。
 */
@Composable
fun WysiwygTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    baseFontSize: TextUnit = 16.sp,
    placeholder: String = ""
) {
    val lineHeight = baseFontSize * 1.6f

    Box(modifier = modifier) {
        // 底层：格式化预览
        RichTextPreview(
            text = value.text,
            modifier = Modifier.fillMaxWidth(),
            baseFontSize = baseFontSize,
            baseLineHeight = lineHeight
        )

        // 上层：透明输入层，只保留光标和选择交互
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.matchParentSize(),
            textStyle = TextStyle(
                fontSize = baseFontSize,
                lineHeight = lineHeight,
                color = Color.Transparent
            ),
            cursorBrush = SolidColor(Color(0xFF5A9E8F)),
            visualTransformation = RichTextVisualTransformation,
            decorationBox = { innerTextField ->
                Box {
                    if (value.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = baseFontSize,
                            lineHeight = lineHeight,
                            color = Color.Gray
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
