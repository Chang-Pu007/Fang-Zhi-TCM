package com.tcm.casebook.ui.screen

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.BookChapter
import com.tcm.casebook.data.entity.MedicalBook
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun BookCatalogScreen(navController: NavController, bookId: Long, viewModel: MainViewModel = viewModel()) {
    val books by viewModel.allBooks.collectAsState()
    val chapters by viewModel.repo.getChaptersByBook(bookId).collectAsState(initial = emptyList())
    val book = remember(books) { books.find { it.bookId == bookId } }

    Scaffold(
        topBar = {
            AppTopBar(
                title = book?.name ?: "典籍目录",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("book_search/") }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (chapters.isEmpty()) {
                EmptyState("暂无目录")
            } else {
                LazyColumn {
                    items(chapters.sortedBy { it.sequence }, key = { it.chapterId }) { chapter ->
                        ChapterTreeItem(chapter, 0) {
                            navController.navigate("book_reader/$bookId/${chapter.chapterId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterTreeItem(chapter: BookChapter, level: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width((level * 16).dp))
            Text(
                chapter.title,
                modifier = Modifier.weight(1f),
                fontSize = if (level == 0) 17.sp else 15.sp,
                fontWeight = if (level == 0) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
            )
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "阅读")
        }
    }
}
