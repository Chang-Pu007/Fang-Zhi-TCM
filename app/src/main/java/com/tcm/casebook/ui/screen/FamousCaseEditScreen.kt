@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.FamousDoctorCase
import com.tcm.casebook.data.entity.FavoriteFormula
import com.tcm.casebook.data.model.MedicineItem
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.FamousCaseTemplateManager
import com.tcm.casebook.util.JsonUtil

// ---------- 块级数据结构 ----------

sealed class EditorBlock {
    data class TextBlock(var text: String = "") : EditorBlock()
    data class PrescriptionBlock(
        var name: String = "",
        var medicines: String = "",
        var bgColor: String = "#F5F5F5",
        var titleColor: String = "#333333",
        var titleSize: Int = 14,
        var titleBold: Boolean = true,
        var contentColor: String = "#666666",
        var contentSize: Int = 13,
        var contentBold: Boolean = false
    ) : EditorBlock()
    data class BlankBlock(
        var title: String = "",
        var content: String = "",
        var bgColor: String = "#FAFAFA",
        var titleColor: String = "#333333",
        var titleSize: Int = 14,
        var titleBold: Boolean = true,
        var contentColor: String = "#666666",
        var contentSize: Int = 13,
        var contentBold: Boolean = false
    ) : EditorBlock()
}

private fun parseStyleMap(stylePart: String): Map<String, String> {
    return stylePart.split("|")
        .filter { it.contains("=") }
        .associate {
            val kv = it.split("=", limit = 2)
            kv[0] to kv.getOrElse(1) { "" }
        }
}

private fun serializeStyles(vararg pairs: Pair<String, Any>): String {
    return pairs.joinToString("|") { "${it.first}=${it.second}" }
}

private fun parseBlocks(text: String): List<EditorBlock> {
    val result = mutableListOf<EditorBlock>()
    val lines = text.split("\n")
    val textBuffer = StringBuilder()

    fun flushText() {
        if (textBuffer.isNotEmpty()) {
            result.add(EditorBlock.TextBlock(textBuffer.toString()))
            textBuffer.clear()
        }
    }

    for (line in lines) {
        when {
            line.startsWith("[处方:") && line.endsWith("]") -> {
                flushText()
                val content = line.removePrefix("[处方:").removeSuffix("]")
                val baseAndStyle = content.split("|", limit = 2)
                val base = baseAndStyle[0].split(":", limit = 2)
                val styles = if (baseAndStyle.size > 1) parseStyleMap(baseAndStyle[1]) else emptyMap()
                result.add(EditorBlock.PrescriptionBlock(
                    name = base.getOrElse(0) { "" },
                    medicines = base.getOrElse(1) { "" },
                    bgColor = styles["bgColor"] ?: "#F5F5F5",
                    titleColor = styles["titleColor"] ?: "#333333",
                    titleSize = styles["titleSize"]?.toIntOrNull() ?: 14,
                    titleBold = styles["titleBold"] != "false",
                    contentColor = styles["contentColor"] ?: "#666666",
                    contentSize = styles["contentSize"]?.toIntOrNull() ?: 13,
                    contentBold = styles["contentBold"] == "true"
                ))
            }
            line.startsWith("[空白:") && line.endsWith("]") -> {
                flushText()
                val content = line.removePrefix("[空白:").removeSuffix("]")
                val baseAndStyle = content.split("|", limit = 2)
                val base = baseAndStyle[0].split(":", limit = 2)
                val styles = if (baseAndStyle.size > 1) parseStyleMap(baseAndStyle[1]) else emptyMap()
                result.add(EditorBlock.BlankBlock(
                    title = base.getOrElse(0) { "" },
                    content = base.getOrElse(1) { "" },
                    bgColor = styles["bgColor"] ?: "#FAFAFA",
                    titleColor = styles["titleColor"] ?: "#333333",
                    titleSize = styles["titleSize"]?.toIntOrNull() ?: 14,
                    titleBold = styles["titleBold"] != "false",
                    contentColor = styles["contentColor"] ?: "#666666",
                    contentSize = styles["contentSize"]?.toIntOrNull() ?: 13,
                    contentBold = styles["contentBold"] == "true"
                ))
            }
            else -> {
                if (textBuffer.isNotEmpty()) textBuffer.append("\n")
                textBuffer.append(line)
            }
        }
    }
    flushText()
    return result
}

private fun serializeBlocks(blocks: List<EditorBlock>): String {
    val effectiveBlocks = blocks.dropLastWhile {
        it is EditorBlock.TextBlock && it.text.isBlank()
    }
    return effectiveBlocks.joinToString("\n") { block ->
        when (block) {
            is EditorBlock.TextBlock -> block.text
            is EditorBlock.PrescriptionBlock -> {
                val styles = serializeStyles(
                    "bgColor" to block.bgColor,
                    "titleColor" to block.titleColor,
                    "titleSize" to block.titleSize,
                    "titleBold" to block.titleBold,
                    "contentColor" to block.contentColor,
                    "contentSize" to block.contentSize,
                    "contentBold" to block.contentBold
                )
                "[处方:${block.name}:${block.medicines}|$styles]"
            }
            is EditorBlock.BlankBlock -> {
                val styles = serializeStyles(
                    "bgColor" to block.bgColor,
                    "titleColor" to block.titleColor,
                    "titleSize" to block.titleSize,
                    "titleBold" to block.titleBold,
                    "contentColor" to block.contentColor,
                    "contentSize" to block.contentSize,
                    "contentBold" to block.contentBold
                )
                "[空白:${block.title}:${block.content}|$styles]"
            }
        }
    }
}

private fun ensureTrailingEmptyBlock(blocks: List<EditorBlock>): List<EditorBlock> {
    if (blocks.isEmpty()) return listOf(EditorBlock.TextBlock(""))
    val last = blocks.last()
    if (last !is EditorBlock.TextBlock || last.text.isNotBlank()) {
        return blocks + EditorBlock.TextBlock("")
    }
    return blocks
}

@Composable
fun FamousCaseEditScreen(
    navController: NavController,
    caseId: Long? = null,
    viewModel: MainViewModel = viewModel()
) {
    val cases by viewModel.allFamousDoctorCases.collectAsState()
    val existing = caseId?.let { id -> cases.find { it.caseId == id } }

    var initialized by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var doctorName by remember { mutableStateOf("") }
    var dynasty by remember { mutableStateOf("") }
    var sourceBook by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var tagInput by remember { mutableStateOf("") }
    var showTemplatePicker by remember { mutableStateOf(false) }
    var blocks by remember { mutableStateOf<List<EditorBlock>>(listOf(EditorBlock.TextBlock(""))) }
    var showAddBlockMenu by remember { mutableStateOf<Int?>(null) } // index after which to insert
    val context = androidx.compose.ui.platform.LocalContext.current
    val templates = remember { FamousCaseTemplateManager.getTemplates(context) }

    LaunchedEffect(existing) {
        if (!initialized && existing != null) {
            title = existing.title
            doctorName = existing.doctorName
            dynasty = existing.dynasty
            sourceBook = existing.sourceBook
            tags = existing.tags
            blocks = ensureTrailingEmptyBlock(parseBlocks(existing.caseText))
            initialized = true
        }
    }

    val tagList = remember(tags) { tags.split(",").map { it.trim() }.filter { it.isNotBlank() } }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = if (existing == null) "新增名医医案" else "编辑名医医案",
                onBack = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val caseText = serializeBlocks(blocks)
                    val case = (existing ?: FamousDoctorCase()).copy(
                        title = title,
                        doctorName = doctorName,
                        dynasty = dynasty,
                        symptoms = "",
                        syndrome = "",
                        treatment = "",
                        prescriptionName = "",
                        prescriptionComposition = "",
                        caseText = caseText,
                        tags = tags,
                        sourceBook = sourceBook,
                        personalNote = existing?.personalNote ?: "",
                        sourceType = if (existing?.sourceType == "预置") "预置" else "自定义",
                        updatedAt = System.currentTimeMillis()
                    )
                    if (existing == null) viewModel.saveFamousDoctorCase(case) { navController.popBackStack() }
                    else viewModel.updateFamousDoctorCase(case)
                    if (existing != null) navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A9E8F)),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("保存", fontSize = 16.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .imePadding()
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))

                if (existing == null) {
                    OutlinedButton(
                        onClick = { showTemplatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF5A9E8F)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5A9E8F))
                    ) {
                        Text("选择模板")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 病名
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333)),
                    decorationBox = { innerTextField ->
                        if (title.isEmpty()) {
                            Text("病名", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                        innerTextField()
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 医家 · 朝代 · 出处
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = doctorName,
                        onValueChange = { doctorName = it },
                        modifier = Modifier.weight(1.5f),
                        textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF666666)),
                        decorationBox = { innerTextField ->
                            if (doctorName.isEmpty()) Text("医家", fontSize = 14.sp, color = Color.Gray)
                            innerTextField()
                        }
                    )
                    Text("·", fontSize = 14.sp, color = Color(0xFF999999))
                    BasicTextField(
                        value = dynasty,
                        onValueChange = { dynasty = it },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF666666)),
                        decorationBox = { innerTextField ->
                            if (dynasty.isEmpty()) Text("朝代", fontSize = 14.sp, color = Color.Gray)
                            innerTextField()
                        }
                    )
                    Text("·", fontSize = 14.sp, color = Color(0xFF999999))
                    BasicTextField(
                        value = sourceBook,
                        onValueChange = { sourceBook = it },
                        modifier = Modifier.weight(2f),
                        textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF999999)),
                        decorationBox = { innerTextField ->
                            if (sourceBook.isEmpty()) Text("出处", fontSize = 14.sp, color = Color.Gray)
                            innerTextField()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 标签
                val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tagList.forEach { tag ->
                        TagChipEdit(
                            text = tag,
                            onDelete = {
                                tags = tagList.filter { it != tag }.joinToString(",")
                            }
                        )
                    }
                    BasicTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = Color(0xFF666666)),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                            if (tagInput.isNotBlank()) {
                                val newTag = tagInput.trim()
                                if (!tagList.contains(newTag)) {
                                    tags = if (tags.isBlank()) newTag else "$tags,$newTag"
                                }
                                tagInput = ""
                                keyboardController?.hide()
                            }
                        }),
                        decorationBox = { innerTextField ->
                            if (tagInput.isEmpty() && tagList.isEmpty()) {
                                Text("输入标签，回车添加", fontSize = 13.sp, color = Color.Gray)
                            }
                            innerTextField()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 块列表
            itemsIndexed(blocks) { index, block ->
                when (block) {
                    is EditorBlock.TextBlock -> {
                        TextBlockEditor(
                            text = block.text,
                            onTextChange = { newText ->
                                blocks = blocks.mapIndexed { i, b ->
                                    if (i == index) EditorBlock.TextBlock(newText) else b
                                }.let { updated ->
                                    if (index == updated.lastIndex && newText.isNotEmpty()) {
                                        updated + EditorBlock.TextBlock("")
                                    } else {
                                        updated
                                    }
                                }
                            }
                        )
                    }
                    is EditorBlock.PrescriptionBlock -> {
                        PrescriptionBlockEditor(
                            block = block,
                            onChange = { name, medicines ->
                                blocks = blocks.mapIndexed { i, b ->
                                    if (i == index) block.copy(name = name, medicines = medicines) else b
                                }
                            },
                            onDelete = {
                                blocks = blocks.filterIndexed { i, _ -> i != index }
                            },
                            onAddToFavorite = {
                                val formula = FavoriteFormula(
                                    name = block.name,
                                    sourceCaseId = existing?.caseId ?: 0,
                                    sourceCaseTitle = title,
                                    sourceDoctor = "$doctorName · $dynasty",
                                    sourceBook = sourceBook,
                                    medicines = block.medicines,
                                    customTags = tags
                                )
                                viewModel.saveFavoriteFormula(formula) {}
                            },
                            onStyleChange = { styled ->
                                blocks = blocks.mapIndexed { i, b ->
                                    if (i == index) styled else b
                                }
                            }
                        )
                    }
                    is EditorBlock.BlankBlock -> {
                        BlankBlockEditor(
                            block = block,
                            onChange = { t, c ->
                                blocks = blocks.mapIndexed { i, b ->
                                    if (i == index) block.copy(title = t, content = c) else b
                                }
                            },
                            onDelete = {
                                blocks = blocks.filterIndexed { i, _ -> i != index }
                            },
                            onStyleChange = { styled ->
                                blocks = blocks.mapIndexed { i, b ->
                                    if (i == index) styled else b
                                }
                            }
                        )
                    }
                }

                if (index < blocks.size - 1) {
                    BlockDivider(onClick = { showAddBlockMenu = index })
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // 模板选择
    if (showTemplatePicker) {
        AlertDialog(
            onDismissRequest = { showTemplatePicker = false },
            title = { Text("选择模板") },
            text = {
                Column {
                    templates.forEach { template ->
                        TextButton(
                            onClick = {
                                title = template.title
                                doctorName = template.doctorName
                                dynasty = template.dynasty
                                sourceBook = template.sourceBook
                                tags = template.tags
                                blocks = ensureTrailingEmptyBlock(parseBlocks(template.caseText))
                                showTemplatePicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(template.name, color = Color(0xFF333333))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTemplatePicker = false }) { Text("取消") }
            }
        )
    }

    // 添加块菜单
    showAddBlockMenu?.let { afterIndex ->
        AlertDialog(
            onDismissRequest = { showAddBlockMenu = null },
            title = { Text("添加内容") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            val newBlocks = blocks.toMutableList()
                            newBlocks.add(afterIndex + 1, EditorBlock.TextBlock(""))
                            blocks = newBlocks
                            showAddBlockMenu = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("文本段落", color = Color(0xFF333333)) }
                    TextButton(
                        onClick = {
                            val newBlocks = blocks.toMutableList()
                            newBlocks.add(afterIndex + 1, EditorBlock.PrescriptionBlock("", ""))
                            blocks = newBlocks
                            showAddBlockMenu = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("处方卡片", color = Color(0xFF5A9E8F)) }
                    TextButton(
                        onClick = {
                            val newBlocks = blocks.toMutableList()
                            newBlocks.add(afterIndex + 1, EditorBlock.BlankBlock("", ""))
                            blocks = newBlocks
                            showAddBlockMenu = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("空白卡片", color = Color(0xFF666666)) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddBlockMenu = null }) { Text("取消") }
            }
        )
    }
}

// ---------- 块编辑器组件 ----------

@Composable
private fun TextBlockEditor(
    text: String,
    onTextChange: (String) -> Unit
) {
    var textFieldValue by remember {
        mutableStateOf(
            androidx.compose.ui.text.input.TextFieldValue(
                text = text,
                selection = androidx.compose.ui.text.TextRange(text.length)
            )
        )
    }
    // 同步外部 text 变化（保留当前光标/选择位置）
    LaunchedEffect(text) {
        if (text != textFieldValue.text) {
            // 外部 text 变化时，尽量保持光标位置不变
            val oldSel = textFieldValue.selection
            val clampedStart = oldSel.start.coerceIn(0, text.length)
            val clampedEnd = oldSel.end.coerceIn(0, text.length)
            textFieldValue = textFieldValue.copy(
                text = text,
                selection = androidx.compose.ui.text.TextRange(clampedStart, clampedEnd)
            )
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 所见即所得编辑区（底层预览 + 上层透明输入）
        androidx.compose.material3.Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFEEEEEE))
        ) {
            com.tcm.casebook.ui.component.WysiwygTextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    onTextChange(it.text)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                baseFontSize = 16.sp,
                placeholder = "在此输入文本..."
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        // 统一富文本工具栏（放在下方，避免系统选择菜单遮挡）
        com.tcm.casebook.ui.component.RichTextToolbar(
            value = textFieldValue,
            onValueChange = {
                textFieldValue = it
                onTextChange(it.text)
            }
        )
    }
}

@Composable
private fun PrescriptionBlockEditor(
    block: EditorBlock.PrescriptionBlock,
    onChange: (String, String) -> Unit,
    onDelete: () -> Unit,
    onAddToFavorite: () -> Unit,
    onStyleChange: (EditorBlock.PrescriptionBlock) -> Unit = {}
) {
    var showStylePanel by remember { mutableStateOf(false) }
    val bgColor = runCatching { Color(android.graphics.Color.parseColor(block.bgColor)) }.getOrElse { Color(0xFFF5F5F5) }
    val tColor = runCatching { Color(android.graphics.Color.parseColor(block.titleColor)) }.getOrElse { Color(0xFF333333) }
    val cColor = runCatching { Color(android.graphics.Color.parseColor(block.contentColor)) }.getOrElse { Color(0xFF666666) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFDDDDDD))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE8F5F2), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("处方", fontSize = 11.sp, color = Color(0xFF5A9E8F))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { showStylePanel = !showStylePanel },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("样式", fontSize = 12.sp, color = Color(0xFF666666))
                    }
                    TextButton(
                        onClick = onAddToFavorite,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("添加到个人方笺", fontSize = 12.sp, color = Color(0xFF5A9E8F))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(16.dp), tint = Color(0xFF999999))
                    }
                }
            }

            if (showStylePanel) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFEEEEEE))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("背景颜色", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("#F5F5F5", "#FFF8E1", "#E8F5F2", "#FCE4EC", "#E3F2FD", "#FFFFFF").forEach { hex ->
                                val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { Color.White }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(c, RoundedCornerShape(4.dp))
                                        .border(0.5.dp, if (block.bgColor == hex) Color.Black else Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
                                        .clickable { onStyleChange(block.copy(bgColor = hex)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("标题大小", fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(12, 14, 16, 18, 20).forEach { size ->
                                        TextButton(
                                            onClick = { onStyleChange(block.copy(titleSize = size)) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                            modifier = Modifier.height(26.dp)
                                        ) {
                                            Text(size.toString(), fontSize = 11.sp, color = if (block.titleSize == size) Color(0xFF5A9E8F) else Color.Gray)
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("内容大小", fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(11, 13, 14, 16).forEach { size ->
                                        TextButton(
                                            onClick = { onStyleChange(block.copy(contentSize = size)) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                            modifier = Modifier.height(26.dp)
                                        ) {
                                            Text(size.toString(), fontSize = 11.sp, color = if (block.contentSize == size) Color(0xFF5A9E8F) else Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { onStyleChange(block.copy(titleBold = !block.titleBold)) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("标题粗体", fontSize = 12.sp, color = if (block.titleBold) Color(0xFF5A9E8F) else Color.Gray)
                            }
                            TextButton(
                                onClick = { onStyleChange(block.copy(contentBold = !block.contentBold)) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("内容粗体", fontSize = 12.sp, color = if (block.contentBold) Color(0xFF5A9E8F) else Color.Gray)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))
            BasicTextField(
                value = block.name,
                onValueChange = { onChange(it, block.medicines) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = block.titleSize.sp,
                    fontWeight = if (block.titleBold) FontWeight.Bold else FontWeight.Normal,
                    color = tColor
                ),
                decorationBox = { innerTextField ->
                    if (block.name.isEmpty()) Text("方名", fontSize = block.titleSize.sp, color = Color.Gray)
                    innerTextField()
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            BasicTextField(
                value = block.medicines,
                onValueChange = { onChange(block.name, it) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = block.contentSize.sp,
                    fontWeight = if (block.contentBold) FontWeight.Bold else FontWeight.Normal,
                    color = cColor,
                    lineHeight = 20.sp
                ),
                minLines = 2,
                decorationBox = { innerTextField ->
                    if (block.medicines.isEmpty()) Text("药物组成", fontSize = block.contentSize.sp, color = Color.Gray)
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun BlankBlockEditor(
    block: EditorBlock.BlankBlock,
    onChange: (String, String) -> Unit,
    onDelete: () -> Unit,
    onStyleChange: (EditorBlock.BlankBlock) -> Unit = {}
) {
    var showStylePanel by remember { mutableStateOf(false) }
    val bgColor = runCatching { Color(android.graphics.Color.parseColor(block.bgColor)) }.getOrElse { Color(0xFFFAFAFA) }
    val tColor = runCatching { Color(android.graphics.Color.parseColor(block.titleColor)) }.getOrElse { Color(0xFF333333) }
    val cColor = runCatching { Color(android.graphics.Color.parseColor(block.contentColor)) }.getOrElse { Color(0xFF666666) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFDDDDDD))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF0F0F0), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("空白", fontSize = 11.sp, color = Color(0xFF666666))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { showStylePanel = !showStylePanel },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("样式", fontSize = 12.sp, color = Color(0xFF666666))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(16.dp), tint = Color(0xFF999999))
                    }
                }
            }

            if (showStylePanel) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFEEEEEE))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("背景颜色", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("#FAFAFA", "#FFF8E1", "#E8F5F2", "#FCE4EC", "#E3F2FD", "#FFFFFF").forEach { hex ->
                                val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { Color.White }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(c, RoundedCornerShape(4.dp))
                                        .border(0.5.dp, if (block.bgColor == hex) Color.Black else Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
                                        .clickable { onStyleChange(block.copy(bgColor = hex)) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("标题大小", fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(12, 14, 16, 18, 20).forEach { size ->
                                        TextButton(
                                            onClick = { onStyleChange(block.copy(titleSize = size)) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                            modifier = Modifier.height(26.dp)
                                        ) {
                                            Text(size.toString(), fontSize = 11.sp, color = if (block.titleSize == size) Color(0xFF5A9E8F) else Color.Gray)
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("内容大小", fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(11, 13, 14, 16).forEach { size ->
                                        TextButton(
                                            onClick = { onStyleChange(block.copy(contentSize = size)) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                            modifier = Modifier.height(26.dp)
                                        ) {
                                            Text(size.toString(), fontSize = 11.sp, color = if (block.contentSize == size) Color(0xFF5A9E8F) else Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { onStyleChange(block.copy(titleBold = !block.titleBold)) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("标题粗体", fontSize = 12.sp, color = if (block.titleBold) Color(0xFF5A9E8F) else Color.Gray)
                            }
                            TextButton(
                                onClick = { onStyleChange(block.copy(contentBold = !block.contentBold)) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("内容粗体", fontSize = 12.sp, color = if (block.contentBold) Color(0xFF5A9E8F) else Color.Gray)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))
            BasicTextField(
                value = block.title,
                onValueChange = { onChange(it, block.content) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = block.titleSize.sp,
                    fontWeight = if (block.titleBold) FontWeight.Bold else FontWeight.Normal,
                    color = tColor
                ),
                decorationBox = { innerTextField ->
                    if (block.title.isEmpty()) Text("标题", fontSize = block.titleSize.sp, color = Color.Gray)
                    innerTextField()
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            BasicTextField(
                value = block.content,
                onValueChange = { onChange(block.title, it) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = block.contentSize.sp,
                    fontWeight = if (block.contentBold) FontWeight.Bold else FontWeight.Normal,
                    color = cColor,
                    lineHeight = 20.sp
                ),
                minLines = 2,
                decorationBox = { innerTextField ->
                    if (block.content.isEmpty()) Text("内容", fontSize = block.contentSize.sp, color = Color.Gray)
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun BlockDivider(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
        Box(
            modifier = Modifier
                .background(Color.White)
                .clickable { onClick() }
                .padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加",
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF5A9E8F)
            )
        }
    }
}

@Composable
private fun TagChipEdit(text: String, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
            .border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text, fontSize = 12.sp, color = Color(0xFF666666))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "删除",
            modifier = Modifier
                .size(14.dp)
                .clickable { onDelete() },
            tint = Color(0xFF999999)
        )
    }
}
