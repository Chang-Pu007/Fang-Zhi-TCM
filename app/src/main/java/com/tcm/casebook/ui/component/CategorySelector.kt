package com.tcm.casebook.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorySelector(
    categories: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onAddCategory: ((String) -> Unit)? = null,
    showAllOption: Boolean = false
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategory by remember { mutableStateOf("") }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showAllOption) {
            ChoiceChip(
                text = "全部",
                selected = selected.isBlank(),
                onClick = { onSelect("") }
            )
        }
        categories.forEach { c ->
            ChoiceChip(
                text = c,
                selected = selected == c,
                onClick = { onSelect(c) }
            )
        }
        if (onAddCategory != null) {
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加分类")
            }
        }
    }

    if (showAddDialog && onAddCategory != null) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; newCategory = "" },
            title = { Text("添加自定义分类") },
            text = {
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    label = { Text("分类名称") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newCategory.isNotBlank()) {
                            onAddCategory(newCategory.trim())
                            showAddDialog = false
                            newCategory = ""
                        }
                    }
                ) { Text("添加") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; newCategory = "" }) { Text("取消") }
            }
        )
    }
}
