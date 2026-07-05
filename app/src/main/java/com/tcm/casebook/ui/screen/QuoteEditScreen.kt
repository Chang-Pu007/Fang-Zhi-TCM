package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.ClassicQuote
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun QuoteEditScreen(navController: NavController, quoteId: Long, viewModel: MainViewModel = viewModel()) {
    val quotes by viewModel.allQuotes.collectAsState()
    val existing = remember(quotes) { quotes.find { it.quoteId == quoteId } }
    val scope = rememberCoroutineScope()

    var source by remember { mutableStateOf(existing?.source ?: "") }
    var chapter by remember { mutableStateOf(existing?.chapter ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var keywords by remember { mutableStateOf(existing?.keywords ?: "") }

    LaunchedEffect(existing) {
        existing?.let { source = it.source; chapter = it.chapter; content = it.content; keywords = it.keywords }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (quoteId == 0L) "新增条文" else "编辑条文", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("书名")
            ToggleButtonGroup(listOf("伤寒论", "金匮要略", "温病条辨", "黄帝内经", "其他"), source) { source = it }
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = chapter, onValueChange = { chapter = it }, label = "篇章")
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = content, onValueChange = { content = it }, label = "条文内容", minLines = 8)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { content = content.replace("。", "。\n") }, colors = ButtonDefaults.buttonColors(containerColor = Ochre)) { Text("分段") }
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = keywords, onValueChange = { keywords = it }, label = "检索关键词（逗号分隔）")
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val quote = ClassicQuote(
                        quoteId = existing?.quoteId ?: 0,
                        source = source,
                        chapter = chapter,
                        content = content,
                        keywords = keywords,
                        sourceType = if (existing?.sourceType == "自定义" || quoteId == 0L) "自定义" else "预置",
                        presetId = if (quoteId != 0L && existing?.sourceType == "预置") existing.quoteId else existing?.presetId,
                        updatedAt = System.currentTimeMillis()
                    )
                    scope.launch {
                        if (quoteId != 0L && existing?.sourceType == "预置") {
                            viewModel.repo.softDeleteQuote(existing.quoteId)
                            viewModel.repo.saveQuote(quote.copy(quoteId = 0, sourceType = "自定义", presetId = existing.quoteId))
                        } else {
                            viewModel.repo.saveQuote(quote)
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = source.isNotBlank() && content.isNotBlank()
            ) { Text("保存") }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
