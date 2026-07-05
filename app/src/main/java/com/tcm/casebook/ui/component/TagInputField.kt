package com.tcm.casebook.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.ui.theme.Ochre

/**
 * 标签化输入组件。
 * 用户输入文字后按回车/完成，自动生成标签 Chip，点击 Chip 可删除。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagInputField(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null
) {
    var input by remember { mutableStateOf("") }

    fun addTag(tag: String) {
        val trimmed = tag.trim().replace(",", "").replace("，", "")
        if (trimmed.isNotBlank() && !tags.contains(trimmed)) {
            onTagsChange(tags + trimmed)
        }
        input = ""
    }

    fun removeTag(tag: String) {
        onTagsChange(tags - tag)
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = input,
            onValueChange = {
                // 支持粘贴逗号分隔的多个标签
                if (it.contains(",") || it.contains("，")) {
                    val parts = it.split(",", "，")
                    parts.forEachIndexed { index, part ->
                        if (index == parts.lastIndex && !it.endsWith(",") && !it.endsWith("，")) {
                            input = part
                        } else {
                            addTag(part)
                        }
                    }
                } else {
                    input = it
                }
            },
            label = label,
            placeholder = placeholder,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { addTag(input) })
        )

        if (tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    TagChip(tag = tag, onRemove = { removeTag(tag) })
                }
            }
        }
    }
}

@Composable
private fun TagChip(tag: String, onRemove: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Ochre.copy(alpha = 0.12f))
            .border(1.dp, Ochre.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(start = 12.dp, end = 4.dp)
    ) {
        Text(
            text = tag,
            fontSize = 13.sp,
            color = Ochre,
            modifier = Modifier.padding(end = 2.dp)
        )
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "删除",
            tint = Ochre.copy(alpha = 0.7f),
            modifier = Modifier
                .size(18.dp)
                .clickable { onRemove() }
        )
    }
}
