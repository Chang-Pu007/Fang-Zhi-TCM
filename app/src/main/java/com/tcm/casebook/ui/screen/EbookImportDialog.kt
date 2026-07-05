@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tcm.casebook.data.entity.EbookChapter
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.util.EbookImporter
import com.tcm.casebook.util.MarkdownUtil

@Composable
fun EbookImportDialog(
    preview: EbookImporter.ImportPreview,
    onDismiss: () -> Unit,
    onConfirm: (title: String, author: String, chapters: List<EbookChapter>) -> Unit
) {
    var title by remember { mutableStateOf(preview.title) }
    var author by remember { mutableStateOf(preview.author) }

    val chapterStates = remember(preview.chapters) {
        preview.chapters.map { candidate ->
            mutableStateOf(candidate.title)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("导入确认", fontSize = 18.sp) },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "取消")
                            }
                        },
                        actions = {
                            TextButton(
                                onClick = {
                                    val chapters = preview.chapters.mapIndexed { index, candidate ->
                                        val contentHtml = when {
                                            candidate.contentMarkdown != null -> MarkdownUtil.toHtml(candidate.contentMarkdown)
                                            candidate.contentText != null -> textToHtml(candidate.contentText)
                                            else -> ""
                                        }
                                        EbookChapter(
                                            title = chapterStates.getOrNull(index)?.value?.trim()?.ifBlank { candidate.title } ?: candidate.title,
                                            sequence = index,
                                            level = 1,
                                            content = contentHtml
                                        )
                                    }
                                    onConfirm(title.trim().ifBlank { preview.title }, author.trim(), chapters)
                                },
                                enabled = title.isNotBlank() && chapterStates.all { it.value.isNotBlank() }
                            ) { Text("确认导入") }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(horizontal = 16.dp)
                        .fillMaxSize()
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("书名") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("作者") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "章节列表（共 ${preview.chapters.size} 章）",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(preview.chapters) { index, candidate ->
                            OutlinedTextField(
                                value = chapterStates[index].value,
                                onValueChange = { chapterStates[index].value = it },
                                label = { Text("第 ${index + 1} 章") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val chapters = preview.chapters.mapIndexed { index, candidate ->
                                val contentHtml = when {
                                    candidate.contentMarkdown != null -> MarkdownUtil.toHtml(candidate.contentMarkdown)
                                    candidate.contentText != null -> textToHtml(candidate.contentText)
                                    else -> ""
                                }
                                EbookChapter(
                                    title = chapterStates.getOrNull(index)?.value?.trim()?.ifBlank { candidate.title } ?: candidate.title,
                                    sequence = index,
                                    level = 1,
                                    content = contentHtml
                                )
                            }
                            onConfirm(title.trim().ifBlank { preview.title }, author.trim(), chapters)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = title.isNotBlank() && chapterStates.all { it.value.isNotBlank() },
                        colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                    ) { Text("确认导入") }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun textToHtml(text: String): String {
    return text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\r\n", "\n")
        .replace("\r", "\n")
        .split("\n")
        .filter { it.isNotBlank() }
        .joinToString("") { "<p>$it</p>" }
}
