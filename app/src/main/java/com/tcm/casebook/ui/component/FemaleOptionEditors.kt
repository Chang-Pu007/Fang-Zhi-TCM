@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.ui.theme.Ochre

/**
 * 女性专区单选项目组件：预置选项 + 该分类下自定义标签 + 新增标签。
 *
 * @param label 项目标题
 * @param category 标签分类，用于存储和读取用户新增选项
 * @param presets 预置选项，不会写入标签库
 * @param selected 当前选中的值
 * @param allTags 全部标签库，会根据 category 过滤出该字段的自定义选项
 * @param categoryColor 该字段标签颜色
 * @param onAddTag 新增标签回调
 * @param onSelect 选项切换回调；再次点击已选项可清空
 */
@Composable
fun CustomizableSingleSelectRow(
    label: String,
    category: String,
    presets: List<String>,
    selected: String,
    allTags: List<Tag>,
    categoryColor: String = "#FFB6C1",
    onAddTag: (Tag) -> Unit,
    onSelect: (String) -> Unit
) {
    val customTagNames = remember(allTags, category) {
        allTags.filter { !it.isDeleted && it.category == category }.map { it.name }.distinct()
    }
    val allOptions = remember(presets, customTagNames) {
        presets + customTagNames.filter { it !in presets }
    }

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 14.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            allOptions.forEach { option ->
                ChoiceChip(
                    text = option,
                    selected = selected == option,
                    onClick = { onSelect(if (selected == option) "" else option) }
                )
            }
            AddOptionChip(category = category, categoryColor = categoryColor, onAddTag = onAddTag) {
                onSelect(it)
            }
        }
    }
}

/**
 * 女性专区多选项目组件：预置选项 + 该分类下自定义标签 + 新增标签。
 */
@Composable
fun CustomizableMultiSelectRow(
    label: String,
    category: String,
    presets: List<String>,
    selected: List<String>,
    allTags: List<Tag>,
    categoryColor: String = "#FFB6C1",
    onAddTag: (Tag) -> Unit,
    onChange: (List<String>) -> Unit
) {
    val customTagNames = remember(allTags, category) {
        allTags.filter { !it.isDeleted && it.category == category }.map { it.name }.distinct()
    }
    val allOptions = remember(presets, customTagNames) {
        presets + customTagNames.filter { it !in presets }
    }

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 14.sp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            allOptions.forEach { option ->
                ChoiceChip(
                    text = option,
                    selected = option in selected,
                    onClick = {
                        onChange(if (option in selected) selected - option else selected + option)
                    }
                )
            }
            AddOptionChip(category = category, categoryColor = categoryColor, onAddTag = onAddTag) {
                onChange(selected + it)
            }
        }
    }
}

/**
 * 女性专区文本/数字项目的快捷标签：预置选项 + 该分类下自定义标签 + 新增标签。
 * 点击标签即可将值填入关联文本框，适合初潮年龄、周期天数、经期天数等字段。
 */
@Composable
fun CustomizableTextQuickTags(
    category: String,
    presets: List<String>,
    currentValue: String,
    allTags: List<Tag>,
    categoryColor: String = "#FFB6C1",
    onAddTag: (Tag) -> Unit,
    onSelect: (String) -> Unit
) {
    val customTagNames = remember(allTags, category) {
        allTags.filter { !it.isDeleted && it.category == category }.map { it.name }.distinct()
    }
    val allOptions = remember(presets, customTagNames) {
        presets + customTagNames.filter { it !in presets }
    }

    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            allOptions.forEach { option ->
                ChoiceChip(
                    text = option,
                    selected = currentValue == option,
                    onClick = { onSelect(option) }
                )
            }
            AddOptionChip(category = category, categoryColor = categoryColor, onAddTag = onAddTag) {
                onSelect(it)
            }
        }
    }
}

@Composable
private fun AddOptionChip(
    category: String,
    categoryColor: String,
    onAddTag: (Tag) -> Unit,
    onSelected: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    ChoiceChip(
        text = "+",
        selected = false,
        onClick = { showAdd = true }
    )

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("新增选项") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("选项名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isNotBlank()) {
                            onAddTag(
                                Tag(
                                    name = trimmed,
                                    category = category,
                                    color = categoryColor,
                                    sourceType = "自定义"
                                )
                            )
                            onSelected(trimmed)
                            newName = ""
                            showAdd = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                    enabled = newName.trim().isNotBlank()
                ) { Text("添加并选中") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("取消") } }
        )
    }
}
