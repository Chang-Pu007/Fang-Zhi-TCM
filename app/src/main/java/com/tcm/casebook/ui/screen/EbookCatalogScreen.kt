package com.tcm.casebook.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.EbookChapter
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.RicePaper
import com.tcm.casebook.ui.theme.SecondaryText
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun EbookCatalogScreen(
    navController: NavController,
    ebookId: Long,
    viewModel: MainViewModel = viewModel()
) {
    val chapters by viewModel.repo.getEbookChapters(ebookId).collectAsState(initial = emptyList())

    BackHandler { navController.popBackStack() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "目录",
                onBack = { navController.popBackStack() }
            )
        },
        containerColor = RicePaper
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (chapters.isEmpty()) {
                EmptyState("暂无章节")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(chapters.sortedBy { it.sequence }, key = { it.chapterId }) { chapter ->
                        CatalogChapterItem(chapter = chapter) {
                            navController.navigate("ebook_reader/$ebookId?chapterId=${chapter.chapterId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogChapterItem(chapter: EbookChapter, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Book,
                contentDescription = null,
                tint = Ochre,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = chapter.title,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "第 ${chapter.sequence + 1} 章",
                fontSize = 13.sp,
                color = SecondaryText
            )
        }
    }
}
