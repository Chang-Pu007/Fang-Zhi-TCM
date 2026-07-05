package com.tcm.casebook.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RichTextEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 4
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue(value)) }
    var isInternalChange by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(Color(0xFF333333)) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showCardDialog by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(value) {
        if (!isInternalChange && textFieldValue.text != value) {
            textFieldValue = TextFieldValue(value, selection = TextRange(value.length))
        }
        isInternalChange = false
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = {
                textFieldValue = wrapSelection(textFieldValue, "[b]", "[/b]")
                isInternalChange = true
                onValueChange(textFieldValue.text)
            }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.FormatBold, contentDescription = "粗体", modifier = Modifier.size(18.dp), tint = Color(0xFF666666))
            }
            IconButton(onClick = { showColorPicker = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.FormatColorFill, contentDescription = "颜色", modifier = Modifier.size(18.dp), tint = selectedColor)
            }
            IconButton(onClick = {
                textFieldValue = wrapSelection(textFieldValue, "[s:20]", "[/s]")
                isInternalChange = true
                onValueChange(textFieldValue.text)
            }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.FormatSize, contentDescription = "字号", modifier = Modifier.size(18.dp), tint = Color(0xFF666666))
            }
            IconButton(onClick = { showCardDialog = "处方" }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Medication, contentDescription = "处方卡片", modifier = Modifier.size(18.dp), tint = Color(0xFF5A9E8F))
            }
            IconButton(onClick = { showCardDialog = "空白" }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = "空白卡片", modifier = Modifier.size(18.dp), tint = Color(0xFF666666))
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
        Spacer(modifier = Modifier.height(8.dp))

        // 编辑器（无框）—— 移除 clickable，让 BasicTextField 自己处理触摸事件
        BasicTextField(
            value = textFieldValue,
            onValueChange = {
                isInternalChange = true
                textFieldValue = it
                onValueChange(it.text)
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            textStyle = TextStyle(fontSize = 16.sp, color = Color(0xFF333333), lineHeight = 26.sp),
            cursorBrush = SolidColor(Color(0xFF5A9E8F)),
            decorationBox = { innerTextField ->
                Box {
                    if (textFieldValue.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(placeholder, fontSize = 16.sp, color = Color.Gray, lineHeight = 26.sp)
                    }
                    innerTextField()
                }
            }
        )

        if (showColorPicker) {
            AlertDialog(
                onDismissRequest = { showColorPicker = false },
                title = { Text("选择颜色") },
                text = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Color(0xFF333333), Color.Red, Color(0xFF5A9E8F),
                            Color.Blue, Color(0xFFB87333), Color(0xFF666666)
                        ).forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(c, RoundedCornerShape(4.dp))
                                    .border(0.5.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                    .clickable {
                                        selectedColor = c
                                        val hex = String.format("#%06X", (c.value shr 32).toInt() and 0xFFFFFF)
                                        textFieldValue = wrapSelection(textFieldValue, "[c:$hex]", "[/c]")
                                        isInternalChange = true
                                        onValueChange(textFieldValue.text)
                                        showColorPicker = false
                                    }
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showColorPicker = false }) { Text("取消") }
                }
            )
        }

        showCardDialog?.let { cardType ->
            CardInsertDialog(
                cardType = cardType,
                onDismiss = { showCardDialog = null },
                onInsert = { title, content ->
                    val markup = "\n[${cardType}:${title}:${content}]\n"
                    textFieldValue = insertAtCursor(textFieldValue, markup)
                    isInternalChange = true
                    onValueChange(textFieldValue.text)
                    showCardDialog = null
                }
            )
        }
    }
}

@Composable
private fun CardInsertDialog(
    cardType: String,
    onDismiss: () -> Unit,
    onInsert: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("插入${cardType}卡片") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (cardType == "处方") "方名" else "标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(if (cardType == "处方") "药物组成" else "内容") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onInsert(title, content) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A9E8F))
            ) { Text("插入") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

private fun wrapSelection(tf: TextFieldValue, prefix: String, suffix: String): TextFieldValue {
    val sel = tf.selection
    val before = tf.text.substring(0, sel.start)
    val selected = if (sel.start < sel.end) tf.text.substring(sel.start, sel.end) else ""
    val after = tf.text.substring(sel.end)
    val newText = if (selected.isNotEmpty()) "$before$prefix$selected$suffix$after" else "$before$prefix$suffix$after"
    val newCursor = if (selected.isNotEmpty()) sel.end + prefix.length + suffix.length else sel.start + prefix.length
    return tf.copy(text = newText, selection = TextRange(newCursor))
}

private fun insertAtCursor(tf: TextFieldValue, text: String): TextFieldValue {
    val pos = tf.selection.start.coerceAtLeast(0)
    val newText = tf.text.substring(0, pos) + text + tf.text.substring(pos)
    val newCursor = pos + text.length
    return tf.copy(text = newText, selection = TextRange(newCursor))
}
