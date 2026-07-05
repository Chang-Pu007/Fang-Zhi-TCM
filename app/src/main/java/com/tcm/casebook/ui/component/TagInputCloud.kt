@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.ui.theme.Ochre

/**
 * 从全局标签库读取并支持实时新增的标签云输入组件。
 *
 * @param tags 当前分类下的所有标签
 * @param selected 已选中的标签名集合
 * @param categoryColor 该分类默认颜色
 * @param onToggle 选择/取消选择回调
 * @param onAddTag 实时新增标签回调，返回 true 表示添加成功
 */
@Composable
fun TagInputCloud(
    tags: List<Tag>,
    selected: Set<String>,
    categoryColor: String,
    onToggle: (String) -> Unit,
    onAddTag: (String) -> Boolean
) {
    var showAdd by remember { mutableStateOf(false) }
    var newTagName by remember { mutableStateOf("") }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.filter { !it.isDeleted }.forEach { tag ->
            val isSelected = tag.name in selected
            TagInputChip(
                name = tag.name,
                color = parseColor(tag.color, categoryColor),
                selected = isSelected,
                onClick = { onToggle(tag.name) }
            )
        }
        AddTagChip { showAdd = true }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("新增标签") },
            text = {
                OutlinedTextField(
                    value = newTagName,
                    onValueChange = { newTagName = it },
                    label = { Text("标签名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTagName.trim().isNotBlank() && onAddTag(newTagName.trim())) {
                            onToggle(newTagName.trim())
                            newTagName = ""
                            showAdd = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                    enabled = newTagName.trim().isNotBlank()
                ) { Text("添加并选中") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun TagInputChip(
    name: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .defaultMinSize(minWidth = 56.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (selected) color.copy(alpha = 0.25f) else color.copy(alpha = 0.1f))
            .border(1.dp, if (selected) color else Color.LightGray, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            fontSize = 13.sp,
            color = if (selected) Color.DarkGray else Color.Gray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddTagChip(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .width(48.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Color.White)
            .border(1.dp, Color.LightGray, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "新增标签",
            tint = Ochre,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun parseColor(value: String, fallback: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(value.ifBlank { fallback }))
    } catch (_: Exception) {
        Ochre
    }
}
