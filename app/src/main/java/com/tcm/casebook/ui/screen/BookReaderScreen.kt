@file:OptIn(ExperimentalFoundationApi::class)

package com.tcm.casebook.ui.screen

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.BookContent
import com.tcm.casebook.data.entity.BookCorrection
import com.tcm.casebook.data.entity.BookNote
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LabeledTextField
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun BookReaderScreen(
    navController: NavController,
    bookId: Long,
    chapterId: Long,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val contents by viewModel.repo.getContentsByChapter(chapterId).collectAsState(initial = emptyList())
    val chapter by produceState<com.tcm.casebook.data.entity.BookChapter?>(initialValue = null) {
        value = viewModel.repo.getChapter(chapterId)
    }

    var selectedContent by remember { mutableStateOf<BookContent?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showCorrectionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = chapter?.title ?: "阅读",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("book_search/") }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                    IconButton(onClick = { /* TODO settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { padding ->
        if (contents.isEmpty()) {
            EmptyState("本章暂无内容")
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                items(contents.sortedBy { it.sequence }, key = { it.contentId }) { content ->
                    ContentParagraph(
                        content = content,
                        onLongPress = {
                            selectedContent = content
                            showMenu = true
                        }
                    )
                }
            }
        }
    }

    if (showMenu && selectedContent != null) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text("操作") },
            text = { Text("对选中的原文进行操作") },
            confirmButton = {
                Column {
                    TextButton(
                        onClick = {
                            showMenu = false
                            showNoteDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("添加笔记") }
                    TextButton(
                        onClick = {
                            showMenu = false
                            showCorrectionDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("添加订正") }
                    TextButton(
                        onClick = {
                            showMenu = false
                            Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("复制") }
                    TextButton(
                        onClick = {
                            showMenu = false
                            selectedContent?.let { content ->
                                navController.previousBackStackEntry?.savedStateHandle?.set("quote_result", content.originalText)
                            }
                            navController.popBackStack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("引用") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showMenu = false }) { Text("取消") }
            }
        )
    }

    if (showNoteDialog && selectedContent != null) {
        NoteEditDialog(
            onDismiss = { showNoteDialog = false },
            onSave = { noteText ->
                scope.launch {
                    viewModel.repo.saveNote(
                        BookNote(
                            bookId = bookId,
                            chapterId = chapterId,
                            contentId = selectedContent!!.contentId,
                            anchorText = selectedContent!!.originalText,
                            noteText = noteText
                        )
                    )
                    showNoteDialog = false
                    Toast.makeText(context, "笔记已保存", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showCorrectionDialog && selectedContent != null) {
        CorrectionEditDialog(
            originalText = selectedContent!!.originalText,
            onDismiss = { showCorrectionDialog = false },
            onSave = { userText, reason ->
                scope.launch {
                    viewModel.repo.saveCorrection(
                        BookCorrection(
                            contentId = selectedContent!!.contentId,
                            originalPresetText = selectedContent!!.originalText,
                            userText = userText,
                            reason = reason
                        )
                    )
                    showCorrectionDialog = false
                    Toast.makeText(context, "订正已保存", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun ContentParagraph(content: BookContent, onLongPress: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onLongPress() }
                )
            }
    ) {
        Text(
            content.originalText,
            fontSize = 17.sp,
            lineHeight = 28.sp
        )
        if (content.annotation.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("注：${content.annotation}", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
        }
        if (content.translation.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("译：${content.translation}", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
        }
    }
}

@Composable
fun NoteEditDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var noteText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加笔记") },
        text = {
            LabeledTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = "笔记内容",
                minLines = 3
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteText) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = noteText.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
fun CorrectionEditDialog(
    originalText: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var userText by remember { mutableStateOf(originalText) }
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加订正") },
        text = {
            Column {
                LabeledTextField(
                    value = userText,
                    onValueChange = { userText = it },
                    label = "订正文本",
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                LabeledTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "订正理由",
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(userText, reason) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = userText.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
