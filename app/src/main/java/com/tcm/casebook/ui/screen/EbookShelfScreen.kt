@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.EbookBook
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.RicePaper
import com.tcm.casebook.ui.theme.SecondaryText
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.EbookImporter
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun EbookShelfScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val ebooks by viewModel.allEbooks.collectAsState()
    val query by viewModel.ebookSearchQuery.collectAsState()

    var filter by remember { mutableStateOf("全部") }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    var importPreview by remember { mutableStateOf<EbookImporter.ImportPreview?>(null) }
    var bookToDelete by remember { mutableStateOf<EbookBook?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val preview = EbookImporter.preview(context, uri)
            if (preview != null) {
                importPreview = preview
            } else {
                Toast.makeText(context, "无法读取文件", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val filteredBooks = remember(ebooks, filter) {
        when (filter) {
            "最近阅读" -> ebooks.filter { it.lastReadChapterId != null }
                .sortedByDescending { it.importDate }

            "已下载" -> ebooks.filter { it.filePath.isNotBlank() || it.sourceType == "导入" }
            else -> ebooks
        }
    }

    BackHandler { navController.popBackStack() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "典籍库",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { importLauncher.launch("*/*") }) {
                        Icon(Icons.Default.Download, contentDescription = "导入")
                    }
                }
            )
        },
        containerColor = RicePaper
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.setEbookSearchQuery(it) },
                placeholder = { Text("搜索书名、作者、关键词", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (query.isNotBlank()) {
                            navController.navigate("ebook_global_search?query=${Uri.encode(query)}")
                        }
                    }
                ),
                trailingIcon = {
                    Box {
                        IconButton(onClick = { filterMenuExpanded = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "筛选")
                        }
                        DropdownMenu(
                            expanded = filterMenuExpanded,
                            onDismissRequest = { filterMenuExpanded = false }
                        ) {
                            listOf("全部", "最近阅读", "已下载").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        filter = option
                                        filterMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ochre,
                    focusedLeadingIconColor = Ochre,
                    focusedTrailingIconColor = Ochre
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredBooks.isEmpty()) {
                EmptyState("暂无电子书")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredBooks, key = { it.ebookId }) { book ->
                        EbookBookItem(
                            book = book,
                            onClick = { navController.navigate("ebook_reader/${book.ebookId}") },
                            onRead = { navController.navigate("ebook_reader/${book.ebookId}") },
                            onDelete = { bookToDelete = book },
                            onExportNotes = {
                                Toast.makeText(context, "功能开发中", Toast.LENGTH_SHORT).show()
                            },
                            onSearchInside = { navController.navigate("ebook_search/${book.ebookId}") }
                        )
                    }
                }
            }
        }
    }

    importPreview?.let { preview ->
        EbookImportDialog(
            preview = preview,
            onDismiss = { importPreview = null },
            onConfirm = { title, author, chapters ->
                    importPreview = null
                    scope.launch {
                        val bookId = viewModel.repo.saveEbook(
                            EbookBook(
                                title = title,
                                author = author,
                                totalChapters = chapters.size,
                                filePath = preview.fileName,
                                sourceType = "导入"
                            )
                        )
                        viewModel.repo.saveEbookChapters(chapters.map { it.copy(ebookId = bookId) })
                        Toast.makeText(context, "导入成功", Toast.LENGTH_SHORT).show()
                    }
                }
        )
    }

    bookToDelete?.let { book ->
        AlertDialog(
            onDismissRequest = { bookToDelete = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除《${book.title}》吗？相关章节与评论将一并删除。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteEbook(book)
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
private fun EbookBookItem(
    book: EbookBook,
    onClick: () -> Unit,
    onRead: () -> Unit,
    onDelete: () -> Unit,
    onExportNotes: () -> Unit,
    onSearchInside: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val coverColor = remember(book.title) { coverColorFor(book.title) }
    val firstChar = remember(book.title) { book.title.trim().firstOrNull()?.toString() ?: "书" }
    val progressText = remember(book.lastReadPosition, book.lastReadChapterId) {
        if (book.lastReadPosition > 0) {
            "${book.lastReadPosition.coerceIn(0, 100)}%"
        } else if (book.lastReadChapterId != null) {
            "阅读中"
        } else {
            "未读"
        }
    }

    Box(modifier = Modifier.wrapContentSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onClick() },
                        onLongPress = { menuExpanded = true }
                    )
                }
        ) {
            Box {
                Card(
                    modifier = Modifier.size(120.dp, 160.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = coverColor)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = firstChar,
                            fontSize = 30.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "书籍操作",
                        tint = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = book.title,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = book.author.ifBlank { "佚名" },
                fontSize = 14.sp,
                color = SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = progressText,
                fontSize = 12.sp,
                color = SecondaryText
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("阅读") },
                leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onRead()
                }
            )
            DropdownMenuItem(
                text = { Text("书籍内检索") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onSearchInside()
                }
            )
            DropdownMenuItem(
                text = { Text("导出笔记") },
                leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onExportNotes()
                }
            )
            DropdownMenuItem(
                text = { Text("删除") },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                }
            )
        }
    }
}

private fun coverColorFor(title: String): Color {
    val palette = listOf(
        Color(0xFF8B4513),
        Color(0xFFA0522D),
        Color(0xFFCD853F),
        Color(0xFF556B2F),
        Color(0xFF6B8E23),
        Color(0xFF708090),
        Color(0xFF8B7355),
        Color(0xFF9ACD32)
    )
    return palette[abs(title.hashCode()) % palette.size]
}
