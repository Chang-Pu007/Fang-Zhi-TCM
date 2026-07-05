package com.tcm.casebook.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.BookChapter
import com.tcm.casebook.data.entity.BookContent
import com.tcm.casebook.data.entity.MedicalBook
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.PresetDataImporter
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Composable
fun BookShelfScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val books by viewModel.allBooks.collectAsState()

    var menuExpanded by remember { mutableStateOf(false) }
    var pendingTxtChapters by remember { mutableStateOf<List<String>?>(null) }
    var txtBookName by remember { mutableStateOf("") }
    var bookToDelete by remember { mutableStateOf<MedicalBook?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val mime = context.contentResolver.getType(uri)
            when {
                mime == "application/json" || uri.toString().endsWith(".json", ignoreCase = true) -> {
                    importBookFromJson(context, uri, viewModel.repo)
                }
                mime == "text/plain" || uri.toString().endsWith(".txt", ignoreCase = true) -> {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return@launch
                    val parts = text.split(Regex("\n[\t\n ]*\n")).map { it.trim() }.filter { it.isNotBlank() }
                    txtBookName = uri.lastPathSegment?.removeSuffix(".txt") ?: "导入书籍"
                    pendingTxtChapters = parts
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "典籍阅览室",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("book_search/") }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "菜单")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("导入书籍") },
                                onClick = {
                                    menuExpanded = false
                                    importLauncher.launch("*/*")
                                },
                                leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            val visibleBooks = books.filter { !it.isDeleted }
            if (visibleBooks.isEmpty()) {
                EmptyState("暂无典籍")
            } else {
                LazyColumn {
                    items(visibleBooks, key = { it.bookId }) { book ->
                        BookShelfCard(
                            book = book,
                            onClick = { navController.navigate("book_catalog/${book.bookId}") },
                            onDelete = { bookToDelete = book }
                        )
                    }
                }
            }
        }
    }

    pendingTxtChapters?.let { chapters ->
        TxtImportDialog(
            bookName = txtBookName,
            chapters = chapters,
            onDismiss = { pendingTxtChapters = null },
            onConfirm = { selected ->
                pendingTxtChapters = null
                scope.launch {
                    importBookFromChapters(viewModel.repo, txtBookName, selected)
                }
            }
        )
    }

    bookToDelete?.let { book ->
        AlertDialog(
            onDismissRequest = { bookToDelete = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除《${book.name}》吗？此操作不可恢复。") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch { viewModel.repo.deleteBook(book) }
                        bookToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { bookToDelete = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun TxtImportDialog(
    bookName: String,
    chapters: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val selected = remember(chapters) { chapters.toMutableList() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("确认导入：$bookName") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                items(chapters.size) { index ->
                    val title = chapters[index].lines().firstOrNull()?.take(30) ?: "章节 ${index + 1}"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$title (${chapters[index].length} 字)", fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("确认导入") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
fun BookShelfCard(book: MedicalBook, onClick: () -> Unit, onDelete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isCustom = book.sourceType != "预置"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(book.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 20.sp)
                Text("${book.dynasty} · ${book.author}  [${book.category}]", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Text("结构：${book.structureType}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
                LinearProgressIndicator(
                    progress = 0f,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    color = Ochre
                )
                Text("阅读进度 0%", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "操作")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    if (isCustom) {
                        DropdownMenuItem(
                            text = { Text("删除") },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("预置书籍不可删除") },
                            onClick = { menuExpanded = false },
                            enabled = false
                        )
                    }
                }
            }
        }
    }
}

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

private suspend fun importBookFromJson(context: android.content.Context, uri: Uri, repo: com.tcm.casebook.data.repository.AppRepository) {
    try {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return
        val data = json.decodeFromString<PresetDataImporter.PresetWrapper<PresetDataImporter.BookPreset>>(text)
        data.items.forEach { b ->
            val bookId = repo.saveBook(
                MedicalBook(
                    name = b.name,
                    author = b.author,
                    dynasty = b.dynasty,
                    category = b.category,
                    structureType = b.structureType,
                    sourceType = "自定义"
                )
            )
            importChaptersRecursive(repo, bookId, b.chapters)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private suspend fun importChaptersRecursive(
    repo: com.tcm.casebook.data.repository.AppRepository,
    bookId: Long,
    chapters: List<PresetDataImporter.ChapterPreset>,
    parentId: Long? = null
) {
    chapters.forEachIndexed { index, chapter ->
        val chapterId = repo.saveChapter(
            BookChapter(
                bookId = bookId,
                parentChapterId = parentId,
                title = chapter.title,
                sequence = if (chapter.sequence == 0) index else chapter.sequence,
                level = chapter.level
            )
        )
        val contents = chapter.contents.mapIndexed { i, c ->
            BookContent(
                chapterId = chapterId,
                sequence = if (c.sequence == 0) i else c.sequence,
                originalText = c.originalText,
                annotation = c.annotation,
                translation = c.translation
            )
        }
        if (contents.isNotEmpty()) repo.saveContents(contents)
        if (chapter.children.isNotEmpty()) {
            importChaptersRecursive(repo, bookId, chapter.children, chapterId)
        }
    }
}

private suspend fun importBookFromChapters(
    repo: com.tcm.casebook.data.repository.AppRepository,
    bookName: String,
    chapters: List<String>
) {
    val bookId = repo.saveBook(
        MedicalBook(
            name = bookName,
            author = "",
            dynasty = "",
            category = "个人",
            structureType = "卷篇章",
            sourceType = "自定义"
        )
    )
    chapters.forEachIndexed { index, text ->
        val title = text.lines().firstOrNull()?.take(30) ?: "章节 ${index + 1}"
        val body = text.lines().drop(1).joinToString("\n").trim()
        val chapterId = repo.saveChapter(
            BookChapter(
                bookId = bookId,
                title = title,
                sequence = index,
                level = 1
            )
        )
        repo.saveContent(
            BookContent(
                chapterId = chapterId,
                sequence = 0,
                originalText = body,
                annotation = "",
                translation = ""
            )
        )
    }
}
