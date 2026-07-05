@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import android.widget.TextView as AndroidTextView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.EbookBook
import com.tcm.casebook.data.entity.EbookChapter
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.RicePaper
import com.tcm.casebook.ui.theme.SecondaryText
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.EbookExportUtil
import com.tcm.casebook.util.EbookHtmlUtil
import com.tcm.casebook.util.SearchResultItem
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EbookSearchScreen(
    navController: NavController,
    ebookId: Long,
    query: String = "",
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf(query) }
    var results by remember { mutableStateOf<List<EbookChapter>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var book by remember { mutableStateOf<EbookBook?>(null) }

    val keywords = remember(searchQuery) {
        searchQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    LaunchedEffect(ebookId) {
        book = viewModel.repo.getEbook(ebookId)
    }

    LaunchedEffect(query) {
        searchQuery = query
        if (query.isNotBlank()) doSearch(viewModel, ebookId, query) { list, loading ->
            results = list
            isSearching = loading
        }
    }

    BackHandler { navController.popBackStack() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "书籍内检索",
                onBack = { navController.popBackStack() },
                actions = {
                    TextButton(
                        onClick = {
                            if (results.isEmpty()) return@TextButton
                            exportAndShare(context, scope, viewModel, ebookId, searchQuery, results, keywords)
                        },
                        enabled = results.isNotEmpty()
                    ) {
                        Text(
                            text = "导出结果",
                            color = if (results.isNotEmpty()) Ochre else SecondaryText
                        )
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
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("输入关键词，空格分隔", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        doSearch(viewModel, ebookId, searchQuery) { list, loading ->
                            results = list
                            isSearching = loading
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ochre,
                    focusedLeadingIconColor = Ochre
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isSearching -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Ochre)
                    }
                }

                results.isNotEmpty() -> {
                    Text(
                        text = "共 ${results.size} 个结果",
                        fontSize = 14.sp,
                        color = SecondaryText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results, key = { it.chapterId }) { chapter ->
                            BookSearchResultCard(
                                chapter = chapter,
                                keywords = keywords,
                                onClick = {
                                    navController.navigate(
                                        "ebook_reader/$ebookId?chapterId=${chapter.chapterId}&query=${Uri.encode(searchQuery.trim())}"
                                    )
                                }
                            )
                        }
                    }
                }

                searchQuery.isNotBlank() -> EmptyState("未找到结果")
            }
        }
    }
}

private fun doSearch(
    viewModel: MainViewModel,
    ebookId: Long,
    query: String,
    onState: (List<EbookChapter>, Boolean) -> Unit
) {
    val q = query.trim()
    if (q.isBlank()) {
        onState(emptyList(), false)
        return
    }
    onState(emptyList(), true)
    viewModel.viewModelScope.launch {
        val list = viewModel.repo.searchEbookChaptersByBook(ebookId, q)
        onState(list, false)
    }
}

@Composable
private fun BookSearchResultCard(
    chapter: EbookChapter,
    keywords: List<String>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = chapter.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            HighlightSnippet(chapter = chapter, keywords = keywords)
        }
    }
}

@Composable
private fun HighlightSnippet(chapter: EbookChapter, keywords: List<String>) {
    val plainText = HtmlCompat.fromHtml(chapter.content, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
    val snippet = EbookHtmlUtil.extractSnippet(plainText, keywords)
    val highlighted = EbookHtmlUtil.highlightSnippet(snippet, keywords)
    val html = highlighted.replace(
        Regex("<span class=\"search-highlight\">(.*?)</span>", RegexOption.IGNORE_CASE),
        "<font color=\"#8B4513\"><b>\$1</b></font>"
    )
    val spanned = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
    AndroidView(
        factory = { ctx ->
            AndroidTextView(ctx).apply {
                textSize = 14f
                setTextColor(SecondaryText.toArgb())
                maxLines = 5
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
        },
        update = { it.text = spanned }
    )
}

private fun exportAndShare(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    viewModel: MainViewModel,
    ebookId: Long,
    query: String,
    results: List<EbookChapter>,
    keywords: List<String>
) {
    scope.launch {
        val book = viewModel.repo.getEbook(ebookId)
        val items = results.map { chapter ->
            val plain = HtmlCompat.fromHtml(chapter.content, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
            val snippet = EbookHtmlUtil.extractSnippet(plain, keywords)
            SearchResultItem(
                bookTitle = book?.title ?: "",
                author = book?.author ?: "",
                chapterTitle = chapter.title,
                snippet = snippet,
                keywords = keywords
            )
        }
        val mdFile = withContext(kotlinx.coroutines.Dispatchers.IO) {
            EbookExportUtil.exportToMarkdown(context, query, items)
        }
        val docxFile = EbookExportUtil.exportToDocx(context, query, items)
        val files = listOfNotNull(mdFile, docxFile)
        if (files.isEmpty()) {
            Toast.makeText(context, "导出失败", Toast.LENGTH_SHORT).show()
            return@launch
        }
        EbookExportUtil.shareFiles(context, files)
    }
}
