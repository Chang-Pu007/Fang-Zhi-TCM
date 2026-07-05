@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.graphics.Typeface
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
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
fun EbookGlobalSearchScreen(
    navController: NavController,
    query: String = "",
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf(query) }
    var results by remember { mutableStateOf<List<EbookChapter>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var groupStates by remember { mutableStateOf<Map<Long, GroupState>>(emptyMap()) }

    val allEbooks by viewModel.repo.getAllEbooks().collectAsState(initial = emptyList())
    val ebookMap = remember(allEbooks) { allEbooks.associateBy { it.ebookId } }

    val keywords = remember(searchQuery) {
        searchQuery.split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    val grouped = remember(results) {
        results.groupBy { it.ebookId }.toList()
    }

    LaunchedEffect(results) {
        groupStates = results.groupBy { it.ebookId }.keys.associateWith { GroupState() }
    }

    LaunchedEffect(query) {
        searchQuery = query
        if (query.isNotBlank()) doGlobalSearch(viewModel, query) { list, loading ->
            results = list
            isSearching = loading
        }
    }

    BackHandler { navController.popBackStack() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "典籍全文检索",
                onBack = { navController.popBackStack() },
                actions = {
                    TextButton(
                        onClick = {
                            if (results.isEmpty()) return@TextButton
                            exportAndShareGlobal(context, scope, ebookMap, searchQuery, results, keywords)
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
                placeholder = { Text("跨书籍搜索，如：桂枝 芍药", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        doGlobalSearch(viewModel, searchQuery) { list, loading ->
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(grouped, key = { it.first }) { (ebookId, chapters) ->
                            val book = ebookMap[ebookId]
                            val state = groupStates[ebookId] ?: GroupState()
                            BookResultGroup(
                                book = book,
                                chapters = chapters,
                                keywords = keywords,
                                expanded = state.expanded,
                                showAll = state.showAll,
                                onToggleExpanded = {
                                    groupStates = groupStates.toMutableMap().apply {
                                        put(ebookId, state.copy(expanded = !state.expanded))
                                    }
                                },
                                onToggleShowAll = {
                                    groupStates = groupStates.toMutableMap().apply {
                                        put(ebookId, state.copy(showAll = !state.showAll))
                                    }
                                },
                                onChapterClick = { chapter ->
                                    navController.navigate(
                                        "ebook_reader/${chapter.ebookId}?chapterId=${chapter.chapterId}&query=${Uri.encode(searchQuery.trim())}"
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

private fun doGlobalSearch(
    viewModel: MainViewModel,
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
        val list = viewModel.repo.searchEbookChapters(q)
        onState(list, false)
    }
}

@Composable
private fun BookResultGroup(
    book: EbookBook?,
    chapters: List<EbookChapter>,
    keywords: List<String>,
    expanded: Boolean,
    showAll: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleShowAll: () -> Unit,
    onChapterClick: (EbookChapter) -> Unit
) {
    val titleFont = bookTitleFontFamily()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpanded() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = book?.title ?: "未知书籍",
                        fontFamily = titleFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (!book?.author.isNullOrBlank()) append("${book?.author}  ·  ")
                            append("命中 ${chapters.size} 次")
                        },
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "折叠" else "展开",
                    tint = SecondaryText
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                val displayChapters = if (showAll) chapters else chapters.take(3)
                displayChapters.forEach { chapter ->
                    GlobalSearchResultItem(
                        chapter = chapter,
                        keywords = keywords,
                        onClick = { onChapterClick(chapter) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (chapters.size > 3) {
                    TextButton(
                        onClick = onToggleShowAll,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (showAll) "收起" else "展开全部 ${chapters.size} 条",
                            color = Ochre
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchResultItem(
    chapter: EbookChapter,
    keywords: List<String>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = RicePaper),
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = chapter.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            HighlightSnippet(chapter = chapter, keywords = keywords)
        }
    }
}

@Composable
private fun bookTitleFontFamily(): FontFamily {
    val context = LocalContext.current
    return remember {
        val typeface = try {
            Typeface.createFromAsset(context.assets, "fonts/FangSong.ttf")
        } catch (e: Exception) {
            Typeface.SERIF
        }
        FontFamily(typeface)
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
                textSize = 13f
                setTextColor(SecondaryText.toArgb())
                maxLines = 4
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
        },
        update = { it.text = spanned }
    )
}

private fun exportAndShareGlobal(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    ebookMap: Map<Long, EbookBook>,
    query: String,
    results: List<EbookChapter>,
    keywords: List<String>
) {
    scope.launch {
        val items = results.map { chapter ->
            val book = ebookMap[chapter.ebookId]
            val plain = HtmlCompat.fromHtml(chapter.content, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
            val snippet = EbookHtmlUtil.extractSnippet(plain, keywords)
            SearchResultItem(
                bookTitle = book?.title ?: "未知书籍",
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

private data class GroupState(
    val expanded: Boolean = true,
    val showAll: Boolean = false
)
