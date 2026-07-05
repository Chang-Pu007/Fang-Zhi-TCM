package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.BookContent
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun BookSearchScreen(navController: NavController, keyword: String = "", viewModel: MainViewModel = viewModel()) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf(keyword) }
    var results by remember { mutableStateOf(emptyList<BookContent>()) }

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            viewModel.repo.searchContents(query).collect { results = it }
        } else {
            results = emptyList()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "典籍搜索",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("搜索原文") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { /* search triggered by query change */ }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (query.isBlank()) {
                EmptyState("输入关键词搜索典籍原文")
            } else if (results.isEmpty()) {
                EmptyState("未找到相关内容")
            } else {
                LazyColumn {
                    items(results, key = { it.contentId }) { content ->
                        BookSearchResultItem(
                            content = content,
                            viewModel = viewModel,
                            onClick = {
                                scope.launch {
                                    val chapter = viewModel.repo.getChapter(content.chapterId)
                                    chapter?.let {
                                        navController.navigate("book_reader/${it.bookId}/${it.chapterId}")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookSearchResultItem(
    content: BookContent,
    viewModel: MainViewModel,
    onClick: () -> Unit
) {
    val chapter by produceState<com.tcm.casebook.data.entity.BookChapter?>(initialValue = null) {
        value = viewModel.repo.getChapter(content.chapterId)
    }
    val book by produceState<com.tcm.casebook.data.entity.MedicalBook?>(initialValue = null) {
        value = chapter?.bookId?.let { viewModel.repo.getBook(it) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${book?.name ?: ""} · ${chapter?.title ?: ""}",
                fontSize = 13.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(content.originalText, fontSize = 16.sp, lineHeight = 24.sp)
        }
    }
}
