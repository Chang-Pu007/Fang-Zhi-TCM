@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.EbookBook
import com.tcm.casebook.data.entity.EbookChapter
import com.tcm.casebook.data.entity.EbookComment
import com.tcm.casebook.data.entity.EbookNote
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.OchreLight
import com.tcm.casebook.ui.theme.SecondaryText
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.EbookHtmlUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EbookReaderScreen(
    navController: NavController,
    ebookId: Long,
    chapterId: Long,
    query: String,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ebook_reader", Context.MODE_PRIVATE) }

    var style by remember { mutableStateOf(loadReaderStyle(prefs)) }

    val book by produceState<EbookBook?>(initialValue = null, ebookId) {
        value = viewModel.repo.getEbook(ebookId)
    }
    val chapters by viewModel.repo.getEbookChapters(ebookId).collectAsState(initial = emptyList())
    val sortedChapters = remember(chapters) { chapters.sortedBy { it.sequence } }

    var currentChapterId by remember { mutableLongStateOf(chapterId) }
    var currentChapter by remember { mutableStateOf<EbookChapter?>(null) }

    var activeQuery by remember { mutableStateOf(query) }
    LaunchedEffect(query) { activeQuery = query }

    var barsVisible by remember { mutableStateOf(false) }
    var commentSheetOpen by remember { mutableStateOf(false) }
    var settingsSheetOpen by remember { mutableStateOf(false) }
    var notesSheetOpen by remember { mutableStateOf(false) }
    var addNoteDialogOpen by remember { mutableStateOf(false) }

    val comments by viewModel.repo.getEbookCommentsByChapter(currentChapterId)
        .collectAsState(initial = emptyList())
    val notes by viewModel.repo.getEbookNotesByChapter(currentChapterId)
        .collectAsState(initial = emptyList())
    val commentCount = comments.size
    val noteCount = notes.size

    var webView by remember { mutableStateOf<WebView?>(null) }
    var selectedText by remember { mutableStateOf("") }
    var scrollPercent by remember { mutableFloatStateOf(0f) }

    var showCommentDeleteDialog by remember { mutableStateOf<EbookComment?>(null) }
    var showNoteDeleteDialog by remember { mutableStateOf<EbookNote?>(null) }

    // Auto-hide bars after 3s
    LaunchedEffect(barsVisible) {
        if (barsVisible) {
            delay(4000)
            barsVisible = false
        }
    }

    // Determine initial chapter
    LaunchedEffect(sortedChapters, chapterId) {
        if (sortedChapters.isNotEmpty()) {
            val target = when {
                chapterId != 0L -> chapterId
                book?.lastReadChapterId != null -> book!!.lastReadChapterId!!
                else -> sortedChapters.first().chapterId
            }
            currentChapterId = target
        }
    }

    // Load current chapter
    LaunchedEffect(currentChapterId) {
        if (currentChapterId != 0L) {
            currentChapter = viewModel.repo.getEbookChapter(currentChapterId)
            book?.let { b ->
                if (b.lastReadChapterId != currentChapterId) {
                    viewModel.repo.updateEbook(b.copy(lastReadChapterId = currentChapterId))
                }
            }
        }
    }

    // Reload WebView when chapter/style/query changes
    LaunchedEffect(webView, currentChapter, style, activeQuery) {
        webView?.let { wv ->
            currentChapter?.let { chapter ->
                val html = EbookHtmlUtil.buildHtml(context, chapter, style, activeQuery)
                wv.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
            }
        }
    }

    val chapterTitle = currentChapter?.title ?: "加载中"
    val currentIndex = sortedChapters.indexOfFirst { it.chapterId == currentChapterId }
    val progress = if (sortedChapters.isNotEmpty()) {
        ((currentIndex + 1) * 100 / sortedChapters.size).coerceIn(0, 100)
    } else 0

    fun goBack() {
        when {
            activeQuery.isNotEmpty() -> {
                activeQuery = ""
                barsVisible = false
            }
            addNoteDialogOpen -> addNoteDialogOpen = false
            notesSheetOpen -> notesSheetOpen = false
            commentSheetOpen -> commentSheetOpen = false
            settingsSheetOpen -> settingsSheetOpen = false
            else -> navController.popBackStack()
        }
    }

    BackHandler { goBack() }

    fun goPrevChapter() {
        val idx = sortedChapters.indexOfFirst { it.chapterId == currentChapterId }
        if (idx > 0) {
            currentChapterId = sortedChapters[idx - 1].chapterId
            scrollPercent = 0f
        }
    }

    fun goNextChapter() {
        val idx = sortedChapters.indexOfFirst { it.chapterId == currentChapterId }
        if (idx >= 0 && idx < sortedChapters.size - 1) {
            currentChapterId = sortedChapters[idx + 1].chapterId
            scrollPercent = 0f
        }
    }

    fun saveStyle(newStyle: EbookHtmlUtil.ReaderStyle) {
        style = newStyle
        saveReaderStyle(prefs, newStyle)
    }

    Scaffold(
        topBar = {
            AnimatedVisibility(
                visible = barsVisible,
                enter = slideInVertically { -it },
                exit = slideOutVertically { -it }
            ) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = book?.title ?: "",
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = chapterTitle,
                                    fontSize = 13.sp,
                                    color = SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (commentCount > 0 || noteCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(WarningRed, CircleShape)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { goBack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    actions = {
                        if (selectedText.isNotBlank()) {
                            IconButton(onClick = { addNoteDialogOpen = true }) {
                                Icon(Icons.Default.EditNote, contentDescription = "添加笔记")
                            }
                        }
                        IconButton(onClick = { notesSheetOpen = true }) {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = "笔记")
                        }
                        IconButton(onClick = { navController.navigate("ebook_search/$ebookId") }) {
                            Icon(Icons.Default.Search, contentDescription = "检索")
                        }
                        IconButton(onClick = { commentSheetOpen = true }) {
                            Icon(Icons.Default.Comment, contentDescription = "评论")
                        }
                        IconButton(onClick = { settingsSheetOpen = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "设置")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = barsVisible,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                ReaderBottomBar(
                    progress = progress,
                    chapterTitle = chapterTitle,
                    chapterIndex = currentIndex,
                    chapterCount = sortedChapters.size,
                    isDark = style.isDark,
                    onCatalog = { navController.navigate("ebook_catalog/$ebookId") },
                    onPrev = { goPrevChapter() },
                    onNext = { goNextChapter() },
                    onProgressChange = { targetIndex ->
                        if (targetIndex in sortedChapters.indices) {
                            currentChapterId = sortedChapters[targetIndex].chapterId
                        }
                    },
                    onNightToggle = {
                        saveStyle(style.copy(isDark = !style.isDark))
                    },
                    onSettings = { settingsSheetOpen = true }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(if (style.isDark) Color(0xFF1D2D35) else Color(0xFFF5FAFA))
        ) {
            if (currentChapter == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Ochre)
                }
            } else if (currentChapter?.content.isNullOrBlank()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("本章内容为空", color = SecondaryText)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("请检查导入文件是否包含正文", fontSize = 12.sp, color = SecondaryText)
                    }
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = true
                            settings.allowContentAccess = true
                            settings.builtInZoomControls = false
                            settings.displayZoomControls = false
                            settings.setSupportZoom(false)
                            isVerticalScrollBarEnabled = true
                            isHorizontalScrollBarEnabled = false
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    view?.evaluateJavascript("scrollToPercent($scrollPercent)") {}
                                }
                            }
                            addJavascriptInterface(
                                ReaderBridge(
                                    onSelection = { text ->
                                        selectedText = text
                                    },
                                    onToggleBars = { barsVisible = !barsVisible }
                                ),
                                "AndroidBridge"
                            )
                            webView = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Scroll progress indicator at bottom center when bars hidden
            if (!barsVisible && currentChapter != null) {
                Text(
                    text = "${progress}% · ${chapterTitle}",
                    fontSize = 11.sp,
                    color = SecondaryText,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .background(
                            if (style.isDark) Color(0xFF263C47) else Color.White,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }

    if (commentSheetOpen) {
        CommentBottomSheet(
            chapterTitle = chapterTitle,
            comments = comments,
            onDismiss = { commentSheetOpen = false },
            onAdd = { content ->
                viewModel.viewModelScope.launch {
                    viewModel.repo.saveEbookComment(
                        EbookComment(
                            ebookId = ebookId,
                            chapterId = currentChapterId,
                            content = content
                        )
                    )
                }
            },
            onDelete = { showCommentDeleteDialog = it }
        )
    }

    if (settingsSheetOpen) {
        ReaderSettingsSheet(
            style = style,
            onDismiss = { settingsSheetOpen = false },
            onStyleChange = { saveStyle(it) }
        )
    }

    if (notesSheetOpen) {
        NotesBottomSheet(
            notes = notes,
            onDismiss = { notesSheetOpen = false },
            onDelete = { showNoteDeleteDialog = it }
        )
    }

    if (addNoteDialogOpen && selectedText.isNotBlank()) {
        AddNoteDialog(
            selectedText = selectedText,
            onDismiss = { addNoteDialogOpen = false },
            onConfirm = { content ->
                viewModel.viewModelScope.launch {
                    viewModel.repo.saveEbookNote(
                        EbookNote(
                            ebookId = ebookId,
                            chapterId = currentChapterId,
                            selectedText = selectedText,
                            noteContent = content
                        )
                    )
                    selectedText = ""
                    addNoteDialogOpen = false
                }
            }
        )
    }

    showCommentDeleteDialog?.let { comment ->
        AlertDialog(
            onDismissRequest = { showCommentDeleteDialog = null },
            title = { Text("删除评论") },
            text = { Text("确定删除这条评论吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.viewModelScope.launch { viewModel.repo.deleteEbookComment(comment) }
                        showCommentDeleteDialog = null
                    }
                ) { Text("删除", color = WarningRed) }
            },
            dismissButton = {
                TextButton(onClick = { showCommentDeleteDialog = null }) { Text("取消") }
            }
        )
    }

    showNoteDeleteDialog?.let { note ->
        AlertDialog(
            onDismissRequest = { showNoteDeleteDialog = null },
            title = { Text("删除笔记") },
            text = { Text("确定删除这条笔记吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.viewModelScope.launch { viewModel.repo.deleteEbookNote(note) }
                        showNoteDeleteDialog = null
                    }
                ) { Text("删除", color = WarningRed) }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDeleteDialog = null }) { Text("取消") }
            }
        )
    }
}

class ReaderBridge(
    private val onSelection: (String) -> Unit,
    private val onToggleBars: () -> Unit
) {
    @JavascriptInterface
    fun onSelectionChange(text: String) {
        Handler(Looper.getMainLooper()).post { onSelection(text) }
    }

    @JavascriptInterface
    fun toggleBars() {
        Handler(Looper.getMainLooper()).post { onToggleBars() }
    }
}

@Composable
private fun ReaderBottomBar(
    progress: Int,
    chapterTitle: String,
    chapterIndex: Int,
    chapterCount: Int,
    isDark: Boolean,
    onCatalog: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onProgressChange: (Int) -> Unit,
    onNightToggle: () -> Unit,
    onSettings: () -> Unit
) {
    val maxIndex = (chapterCount - 1).coerceAtLeast(0)
    var sliderValue by remember(chapterIndex) { mutableFloatStateOf(chapterIndex.coerceIn(0, maxIndex).toFloat()) }
    Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onCatalog) {
                    Icon(Icons.Default.MenuBook, contentDescription = "目录")
                }
                IconButton(onClick = onPrev, enabled = chapterIndex > 0) {
                    Icon(Icons.Default.NavigateBefore, contentDescription = "上一章")
                }
                Text(
                    text = "${progress}%",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.width(48.dp),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = onNext, enabled = chapterIndex < chapterCount - 1) {
                    Icon(Icons.Default.NavigateNext, contentDescription = "下一章")
                }
                IconButton(onClick = onNightToggle) {
                    Icon(
                        if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "切换日夜"
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "设置")
                }
            }
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onProgressChange(sliderValue.toInt().coerceIn(0, maxIndex)) },
                valueRange = 0f..maxIndex.toFloat(),
                steps = maxIndex,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Ochre,
                    activeTrackColor = Ochre,
                    inactiveTrackColor = OchreLight
                )
            )
            Text(
                text = chapterTitle,
                fontSize = 12.sp,
                color = SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderSettingsSheet(
    style: EbookHtmlUtil.ReaderStyle,
    onDismiss: () -> Unit,
    onStyleChange: (EbookHtmlUtil.ReaderStyle) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("阅读设置", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            // Font size
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("字号", modifier = Modifier.width(60.dp))
                IconButton(onClick = { onStyleChange(style.copy(fontSize = (style.fontSize - 1).coerceAtLeast(12))) }) {
                    Text("A", fontSize = 12.sp)
                }
                Text("${style.fontSize}px", modifier = Modifier.width(52.dp), textAlign = TextAlign.Center)
                IconButton(onClick = { onStyleChange(style.copy(fontSize = (style.fontSize + 1).coerceAtMost(32))) }) {
                    Text("A", fontSize = 20.sp)
                }
            }

            // Font family
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("字体", modifier = Modifier.width(60.dp))
                listOf("仿宋", "霞鹜文楷", "宋体").forEach { name ->
                    FilterChip(
                        selected = style.fontName == name,
                        onClick = { onStyleChange(style.copy(fontName = name)) },
                        label = { Text(name, fontSize = 13.sp) },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Line spacing
            Text("行距 ${String.format("%.1f", style.lineHeight)}")
            Slider(
                value = style.lineHeight,
                onValueChange = { onStyleChange(style.copy(lineHeight = it)) },
                valueRange = 1.2f..2.5f,
                steps = 12,
                colors = SliderDefaults.colors(thumbColor = Ochre, activeTrackColor = Ochre)
            )

            // Paragraph spacing
            Text("段距 ${style.paragraphSpacing}px")
            Slider(
                value = style.paragraphSpacing.toFloat(),
                onValueChange = { onStyleChange(style.copy(paragraphSpacing = it.toInt())) },
                valueRange = 0f..24f,
                steps = 23,
                colors = SliderDefaults.colors(thumbColor = Ochre, activeTrackColor = Ochre)
            )

            // Margin
            Text("边距 ${style.margin}px")
            Slider(
                value = style.margin.toFloat(),
                onValueChange = { onStyleChange(style.copy(margin = it.toInt())) },
                valueRange = 8f..40f,
                steps = 31,
                colors = SliderDefaults.colors(thumbColor = Ochre, activeTrackColor = Ochre)
            )

            // Page turn mode
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("翻页", modifier = Modifier.width(60.dp))
                listOf(
                    EbookHtmlUtil.ReaderStyle.PageTurnMode.VERTICAL_SCROLL to "滚动",
                    EbookHtmlUtil.ReaderStyle.PageTurnMode.TAP_PAGE to "点击翻页"
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = style.pageTurnMode == mode,
                        onClick = { onStyleChange(style.copy(pageTurnMode = mode)) },
                        label = { Text(label, fontSize = 13.sp) },
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Background color presets
            Text("背景")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "#F5FAFA" to "默认",
                    "#FFFFFF" to "白",
                    "#F5F5DC" to "米",
                    "#E8F5E9" to "绿",
                    "#FFF3E0" to "暖",
                    "#1D2D35" to "夜"
                ).forEach { (color, label) ->
                    val isDark = color == "#1D2D35"
                    val selected = style.backgroundColorHex == color || (style.backgroundColorHex == null && color == "#F5FAFA")
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(color)))
                                .then(if (selected) Modifier.background(Color(android.graphics.Color.parseColor(color))) else Modifier)
                                .then(if (selected) Modifier.padding(2.dp).background(Color.Transparent) else Modifier)
                                .clickable { onStyleChange(style.copy(backgroundColorHex = color, isDark = isDark, textColorHex = if (isDark) "#E8F0F2" else null)) }
                        )
                        Text(label, fontSize = 11.sp, color = SecondaryText)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentBottomSheet(
    chapterTitle: String,
    comments: List<EbookComment>,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
    onDelete: (EbookComment) -> Unit
) {
    var input by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$chapterTitle 评论（${comments.size}）", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { if (input.isNotBlank()) { onAdd(input); input = "" } }) {
                    Text("发送", color = Ochre)
                }
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("写评论...") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                items(comments, key = { it.commentId }) { comment ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(comment.content)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(DateUtil.formatDateTime(comment.createdAt), fontSize = 12.sp, color = SecondaryText)
                            TextButton(onClick = { onDelete(comment) }) {
                                Text("删除", fontSize = 12.sp, color = WarningRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesBottomSheet(
    notes: List<EbookNote>,
    onDismiss: () -> Unit,
    onDelete: (EbookNote) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text("本章笔记（${notes.size}）", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            if (notes.isEmpty()) {
                Text("暂无笔记，选中正文即可添加", color = SecondaryText)
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                    items(notes, key = { it.noteId }) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = OchreLight.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("\"${note.selectedText}\"", fontSize = 14.sp, color = Ochre)
                                if (note.noteContent.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(note.noteContent, fontSize = 14.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(DateUtil.formatDateTime(note.createdAt), fontSize = 11.sp, color = SecondaryText)
                                    TextButton(onClick = { onDelete(note) }) {
                                        Text("删除", fontSize = 12.sp, color = WarningRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddNoteDialog(
    selectedText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var content by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加笔记") },
        text = {
            Column {
                Text("\"${selectedText}\"", fontSize = 14.sp, color = Ochre)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("写下你的想法...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(content) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

private fun loadReaderStyle(prefs: SharedPreferences): EbookHtmlUtil.ReaderStyle {
    return EbookHtmlUtil.ReaderStyle(
        fontName = prefs.getString("fontName", "仿宋") ?: "仿宋",
        fontSize = prefs.getInt("fontSize", 18),
        lineHeight = prefs.getFloat("lineHeight", 1.8f),
        paragraphSpacing = prefs.getInt("paragraphSpacing", 12),
        margin = prefs.getInt("margin", 16),
        letterSpacing = prefs.getFloat("letterSpacing", 0f),
        isDark = prefs.getBoolean("isDark", false),
        pageTurnMode = EbookHtmlUtil.ReaderStyle.PageTurnMode.valueOf(
            prefs.getString("pageTurnMode", EbookHtmlUtil.ReaderStyle.PageTurnMode.VERTICAL_SCROLL.name)
                ?: EbookHtmlUtil.ReaderStyle.PageTurnMode.VERTICAL_SCROLL.name
        ),
        backgroundColorHex = prefs.getString("backgroundColorHex", null),
        textColorHex = prefs.getString("textColorHex", null)
    )
}

private fun saveReaderStyle(prefs: SharedPreferences, style: EbookHtmlUtil.ReaderStyle) {
    prefs.edit().apply {
        putString("fontName", style.fontName)
        putInt("fontSize", style.fontSize)
        putFloat("lineHeight", style.lineHeight)
        putInt("paragraphSpacing", style.paragraphSpacing)
        putInt("margin", style.margin)
        putFloat("letterSpacing", style.letterSpacing)
        putBoolean("isDark", style.isDark)
        putString("pageTurnMode", style.pageTurnMode.name)
        putString("backgroundColorHex", style.backgroundColorHex)
        putString("textColorHex", style.textColorHex)
        apply()
    }
}
