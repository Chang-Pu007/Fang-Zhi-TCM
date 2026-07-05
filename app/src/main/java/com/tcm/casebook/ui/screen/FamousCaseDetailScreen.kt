@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.tcm.casebook.data.entity.FamousDoctorCase
import com.tcm.casebook.data.model.MedicineItem
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil
import kotlinx.serialization.Serializable

@Serializable
data class CaseNote(
    val text: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

private fun parseNotes(json: String): List<CaseNote> {
    return try {
        if (json.trimStart().startsWith("[")) {
            JsonUtil.fromJsonList<CaseNote>(json)
        } else if (json.isNotBlank()) {
            listOf(CaseNote(text = json, createdAt = System.currentTimeMillis()))
        } else {
            emptyList()
        }
    } catch (_: Exception) {
        if (json.isNotBlank()) listOf(CaseNote(text = json, createdAt = System.currentTimeMillis())) else emptyList()
    }
}

private fun serializeNotes(notes: List<CaseNote>): String {
    return if (notes.isEmpty()) "" else JsonUtil.toJson(notes)
}

@Composable
fun FamousCaseDetailScreen(
    navController: NavController,
    caseId: Long,
    highlightKeyword: String = "",
    viewModel: MainViewModel = viewModel()
) {
    val cases by viewModel.allFamousDoctorCases.collectAsState()
    val case = cases.find { it.caseId == caseId }

    if (case == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("医案不存在", color = Color.Gray)
        }
        return
    }

    var fontSizeIndex by remember { mutableIntStateOf(1) }
    val fontSize = when (fontSizeIndex) { 0 -> 16.sp; 1 -> 18.sp; else -> 20.sp }
    val lineHeight = fontSize * 1.6f

    var showTermSheet by remember { mutableStateOf(false) }
    var showAnnotationListSheet by remember { mutableStateOf(false) }
    var selectedTerm by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var annotations by remember { mutableStateOf(loadAnnotations(context, caseId)) }
    var showAnnotationsInline by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf(parseNotes(case.personalNote)) }
    var editingNoteIndex by remember { mutableStateOf(-1) }
    var noteDraft by remember { mutableStateOf("") }
    var showNoteEditor by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val medicineNames = remember(case.prescriptionComposition) {
        runCatching {
            JsonUtil.fromJsonList<MedicineItem>(case.prescriptionComposition).map { it.name }
        }.getOrElse { emptyList() }
    }

    val symptomKeywords = remember {
        listOf("发热", "恶寒", "头痛", "汗出", "口渴", "脉浮", "脉沉", "脉数", "脉迟", "脉弦", "脉滑", "脉细", "脉弱", "脉洪", "脉紧", "胸闷", "咳嗽", "呕吐", "腹泻", "便秘", "失眠", "眩晕", "乏力", "纳差", "口苦", "咽干", "咽痛", "腹痛", "腰痛", "关节痛", "皮疹", "浮肿")
    }

    val formulaNames = remember(case.prescriptionName) {
        if (case.prescriptionName.isNotBlank()) listOf(case.prescriptionName) else emptyList()
    }

    val blocks = remember(case.caseText) {
        case.caseText.split("\n").filter { it.isNotBlank() }.map { line ->
            when {
                line.startsWith("[处方:") && line.endsWith("]") -> {
                    val content = line.removePrefix("[处方:").removeSuffix("]")
                    val baseAndStyle = content.split("|", limit = 2)
                    val base = baseAndStyle[0].split(":", limit = 2)
                    val styles = if (baseAndStyle.size > 1) parseCardStyleMap(baseAndStyle[1]) else emptyMap()
                    TextBlock.Prescription(
                        name = base.getOrElse(0) { "" },
                        composition = base.getOrElse(1) { "" },
                        bgColor = styles["bgColor"] ?: "#F5F5F5",
                        titleColor = styles["titleColor"] ?: "#333333",
                        titleSize = styles["titleSize"]?.toIntOrNull() ?: 14,
                        titleBold = styles["titleBold"] != "false",
                        contentColor = styles["contentColor"] ?: "#666666",
                        contentSize = styles["contentSize"]?.toIntOrNull() ?: 13,
                        contentBold = styles["contentBold"] == "true"
                    )
                }
                line.startsWith("[空白:") && line.endsWith("]") -> {
                    val content = line.removePrefix("[空白:").removeSuffix("]")
                    val baseAndStyle = content.split("|", limit = 2)
                    val base = baseAndStyle[0].split(":", limit = 2)
                    val styles = if (baseAndStyle.size > 1) parseCardStyleMap(baseAndStyle[1]) else emptyMap()
                    TextBlock.BlankCard(
                        title = base.getOrElse(0) { "" },
                        content = base.getOrElse(1) { "" },
                        bgColor = styles["bgColor"] ?: "#FAFAFA",
                        titleColor = styles["titleColor"] ?: "#333333",
                        titleSize = styles["titleSize"]?.toIntOrNull() ?: 14,
                        titleBold = styles["titleBold"] != "false",
                        contentColor = styles["contentColor"] ?: "#666666",
                        contentSize = styles["contentSize"]?.toIntOrNull() ?: 13,
                        contentBold = styles["contentBold"] == "true"
                    )
                }
                else -> TextBlock.Paragraph(line)
            }
        }
    }

    LaunchedEffect(highlightKeyword) {
        if (highlightKeyword.isNotBlank()) {
            val targetIndex = blocks.indexOfFirst {
                it is TextBlock.Paragraph && it.text.contains(highlightKeyword, ignoreCase = true)
            }
            if (targetIndex >= 0) {
                listState.animateScrollToItem(targetIndex + 1)
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        case.title.ifBlank { "医案详情" },
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("famous_case_edit/${case.caseId}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Color(0xFF5A9E8F))
                    }
                    TextButton(onClick = { fontSizeIndex = (fontSizeIndex + 1) % 3 }) {
                        Text("AA", fontSize = 14.sp, color = Color(0xFF5A9E8F))
                    }
                    IconButton(onClick = { viewModel.toggleFamousDoctorCaseMark(case) }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "收藏",
                            tint = if (case.isMarked) Color(0xFFFFB300) else Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
            if (highlightKeyword.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE8F5F2))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("定位到：'$highlightKeyword'", fontSize = 13.sp, color = Color(0xFF5A9E8F))
                    IconButton(onClick = { }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF5A9E8F))
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFEEEEEE))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            editingNoteIndex = -1
                            noteDraft = ""
                            showNoteEditor = true
                        }) {
                            Text("写笔记", color = Color(0xFF5A9E8F), fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { showAnnotationsInline = !showAnnotationsInline }) {
                            Text(if (showAnnotationsInline) "隐藏批注" else "显示批注", color = Color(0xFF666666), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { showAnnotationListSheet = true }) {
                            Text("批注列表(${annotations.size})", color = Color(0xFF666666), fontSize = 12.sp)
                        }
                    }
                    if (case.prescriptionName.isNotBlank() || case.prescriptionComposition.isNotBlank()) {
                        OutlinedButton(
                            onClick = { importToFavoriteFormula(case, viewModel) },
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF5A9E8F)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5A9E8F))
                        ) {
                            Text("导入常用方笺", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp),
            state = listState
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                MetaInfoSection(
                    case = case,
                    onTagDelete = { tag ->
                        val newTags = case.tags.split(",").map { it.trim() }.filter { it != tag }.joinToString(",")
                        viewModel.updateFamousDoctorCase(case.copy(tags = newTags))
                    },
                    onAddTag = { tag ->
                        val newTags = if (case.tags.isBlank()) tag else "${case.tags},$tag"
                        viewModel.updateFamousDoctorCase(case.copy(tags = newTags))
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(blocks.size, key = { it }) { index ->
                val block = blocks[index]
                when (block) {
                    is TextBlock.Paragraph -> {
                        ParagraphBlockItem(
                            paragraphIndex = index,
                            paragraph = block.text,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            medicineNames = medicineNames,
                            formulaNames = formulaNames,
                            symptomKeywords = symptomKeywords,
                            highlightKeyword = highlightKeyword,
                            annotations = if (showAnnotationsInline) annotations else emptyList(),
                            onAnnotationsChange = { newList ->
                                annotations = newList
                                saveAnnotations(context, caseId, newList)
                            },
                            onTermClick = { term ->
                                val meds = runCatching {
                                    JsonUtil.fromJsonList<MedicineItem>(case.prescriptionComposition).map { it.name }
                                }.getOrElse { emptyList() }
                                if (meds.contains(term)) {
                                    coroutineScope.launch {
                                        val herb = viewModel.repo.herbDao.getByName(term)
                                        if (herb != null) {
                                            navController.navigate("herb_edit/${herb.herbId}")
                                        } else {
                                            selectedTerm = term
                                            showTermSheet = true
                                        }
                                    }
                                } else {
                                    selectedTerm = term
                                    showTermSheet = true
                                }
                            }
                        )
                    }
                    is TextBlock.Prescription -> {
                        PrescriptionCardInFlow(
                            block = block,
                            onImport = {
                                val formula = com.tcm.casebook.data.entity.FavoriteFormula(
                                    name = block.name,
                                    sourceCaseId = case.caseId,
                                    sourceCaseTitle = case.title,
                                    sourceDoctor = "${case.doctorName} · ${case.dynasty}",
                                    sourceBook = case.sourceBook,
                                    medicines = block.composition,
                                    customTags = case.tags
                                )
                                viewModel.saveFavoriteFormula(formula) {}
                            }
                        )
                    }
                    is TextBlock.BlankCard -> {
                        BlankCardInFlow(block = block)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 笔记列表
            item {
                if (notes.isNotEmpty() || showNoteEditor) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("笔记", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                notes.forEachIndexed { idx, note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                editingNoteIndex = idx
                                noteDraft = note.text
                                showNoteEditor = true
                            },
                        shape = RoundedCornerShape(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFEEEEEE))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = com.tcm.casebook.ui.component.parseRichTextPreview(note.text),
                                fontSize = 14.sp,
                                color = Color(0xFF333333),
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(note.createdAt)),
                                    fontSize = 11.sp,
                                    color = Color(0xFF999999)
                                )
                                TextButton(
                                    onClick = {
                                        notes = notes.filterIndexed { i, _ -> i != idx }
                                        viewModel.updateFamousDoctorCase(case.copy(personalNote = serializeNotes(notes)))
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("删除", fontSize = 12.sp, color = Color(0xFF999999))
                                }
                            }
                        }
                    }
                }

                // 内联笔记编辑器
                if (showNoteEditor) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val editorKey = editingNoteIndex.toString()
                    key(editorKey) {
                        var noteFieldValue by remember {
                            mutableStateOf(
                                androidx.compose.ui.text.input.TextFieldValue(
                                    text = noteDraft,
                                    selection = androidx.compose.ui.text.TextRange(noteDraft.length)
                                )
                            )
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF5A9E8F))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(if (editingNoteIndex >= 0) "编辑笔记" else "新建笔记", fontSize = 14.sp, color = Color(0xFF5A9E8F))
                                Spacer(modifier = Modifier.height(8.dp))
                                com.tcm.casebook.ui.component.WysiwygTextField(
                                    value = noteFieldValue,
                                    onValueChange = { noteFieldValue = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    baseFontSize = 15.sp,
                                    placeholder = "记录你的心得与思考..."
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                com.tcm.casebook.ui.component.RichTextToolbar(
                                    value = noteFieldValue,
                                    onValueChange = { noteFieldValue = it }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (editingNoteIndex >= 0) {
                                        OutlinedButton(
                                            onClick = {
                                                notes = notes.filterIndexed { i, _ -> i != editingNoteIndex }
                                                viewModel.updateFamousDoctorCase(case.copy(personalNote = serializeNotes(notes)))
                                                showNoteEditor = false
                                                editingNoteIndex = -1
                                                noteDraft = ""
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(4.dp),
                                            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF999999)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF999999))
                                        ) { Text("删除") }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            showNoteEditor = false
                                            editingNoteIndex = -1
                                            noteDraft = ""
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(4.dp),
                                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF999999)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF999999))
                                    ) { Text("取消") }
                                    Button(
                                        onClick = {
                                            val text = noteFieldValue.text
                                            if (text.isNotBlank()) {
                                                val newNote = CaseNote(text = text, createdAt = if (editingNoteIndex >= 0) notes[editingNoteIndex].createdAt else System.currentTimeMillis())
                                                notes = if (editingNoteIndex >= 0) {
                                                    notes.mapIndexed { i, n -> if (i == editingNoteIndex) newNote else n }
                                                } else {
                                                    notes + newNote
                                                }
                                                viewModel.updateFamousDoctorCase(case.copy(personalNote = serializeNotes(notes)))
                                            }
                                            showNoteEditor = false
                                            editingNoteIndex = -1
                                            noteDraft = ""
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A9E8F))
                                    ) { Text("保存") }
                                }
                            }
                        }
                    }
                }

                if (case.sourceBook.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = case.sourceBook,
                        fontSize = 12.sp,
                        color = Color(0xFF999999),
                        lineHeight = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    if (showTermSheet) {
        TermBottomSheet(
            term = selectedTerm,
            onDismiss = { showTermSheet = false }
        )
    }

    if (showAnnotationListSheet) {
        ModalBottomSheet(onDismissRequest = { showAnnotationListSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("批注列表", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                if (annotations.isEmpty()) {
                    Text("暂无批注", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                } else {
                    annotations.sortedBy { it.paragraphIndex * 10000 + it.position }.forEachIndexed { idx, ann ->
                        val modeLabel = if (ann.displayMode == "superscript") "上标" else "正文"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    showAnnotationListSheet = false
                                    showAnnotationsInline = true
                                    coroutineScope.launch {
                                        listState.animateScrollToItem((ann.paragraphIndex + 1).coerceAtLeast(0))
                                    }
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("第${ann.paragraphIndex + 1}段 · $modeLabel", fontSize = 12.sp, color = Color.Gray)
                                    Row {
                                        Text(
                                            text = "删除",
                                            fontSize = 12.sp,
                                            color = Color(0xFFE74C3C),
                                            modifier = Modifier
                                                .clickable {
                                                    annotations = annotations.filter { it.createdAt != ann.createdAt }
                                                    saveAnnotations(context, caseId, annotations)
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ann.text, fontSize = 14.sp, color = Color(0xFF5A9E8F))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private sealed class TextBlock {
    data class Paragraph(val text: String) : TextBlock()
    data class Prescription(
        val name: String,
        val composition: String,
        val bgColor: String = "#F5F5F5",
        val titleColor: String = "#333333",
        val titleSize: Int = 14,
        val titleBold: Boolean = true,
        val contentColor: String = "#666666",
        val contentSize: Int = 13,
        val contentBold: Boolean = false
    ) : TextBlock()
    data class BlankCard(
        val title: String,
        val content: String,
        val bgColor: String = "#FAFAFA",
        val titleColor: String = "#333333",
        val titleSize: Int = 14,
        val titleBold: Boolean = true,
        val contentColor: String = "#666666",
        val contentSize: Int = 13,
        val contentBold: Boolean = false
    ) : TextBlock()
}

private fun parseCardStyleMap(stylePart: String): Map<String, String> {
    return stylePart.split("|")
        .filter { it.contains("=") }
        .associate {
            val kv = it.split("=", limit = 2)
            kv[0] to kv.getOrElse(1) { "" }
        }
}

@Composable
private fun ParagraphBlockItem(
    paragraphIndex: Int,
    paragraph: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    medicineNames: List<String>,
    formulaNames: List<String>,
    symptomKeywords: List<String>,
    highlightKeyword: String,
    annotations: List<CaseAnnotation>,
    onAnnotationsChange: (List<CaseAnnotation>) -> Unit,
    onTermClick: (String) -> Unit
) {
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var showAnnotationEditor by remember { mutableStateOf(false) }
    var editorPosition by remember { mutableStateOf(-1) }
    var editingAnnotation by remember { mutableStateOf<CaseAnnotation?>(null) }
    var annotationDraft by remember { mutableStateOf("") }

    val myAnnotations = remember(annotations, paragraphIndex) {
        annotations.filter { it.paragraphIndex == paragraphIndex }.sortedBy { it.position }
    }

    // 构建带 inline 批注的 AnnotatedString（缓存避免重复构建）
    val annotated = remember(myAnnotations, paragraph, medicineNames, formulaNames, symptomKeywords, highlightKeyword) {
        buildAnnotatedString {
        val breakpoints = mutableListOf<Int>()
        myAnnotations.forEach { breakpoints.add(it.position.coerceIn(0, paragraph.length)) }
        val sortedBreakpoints = breakpoints.distinct().sorted()

        var cursor = 0
        for (bp in sortedBreakpoints) {
            if (bp > cursor) {
                parseRichText(paragraph.substring(cursor, bp), medicineNames, formulaNames, symptomKeywords, highlightKeyword, onTermClick)
            }
            if (bp < paragraph.length) {
                val annsAtPos = myAnnotations.filter { it.position == bp }
                parseRichText(paragraph.substring(bp, bp + 1), medicineNames, formulaNames, symptomKeywords, highlightKeyword, onTermClick)

                for (annAtPos in annsAtPos) {
                    val isSuperscript = annAtPos.displayMode == "superscript"

                    pushStringAnnotation("ANNOTATION", annAtPos.createdAt.toString())
                    if (isSuperscript) {
                        withStyle(SpanStyle(fontSize = 11.sp, color = Color(0xFF5A9E8F), baselineShift = BaselineShift.Superscript)) {
                            append("〔")
                            append(com.tcm.casebook.ui.component.parseRichTextPreview(annAtPos.text))
                            append("〕")
                        }
                    } else {
                        withStyle(SpanStyle(fontSize = 14.sp, color = Color(0xFF5A9E8F), background = Color(0xFFE8F5F2))) {
                            append(" ")
                            append(com.tcm.casebook.ui.component.parseRichTextPreview(annAtPos.text))
                            append(" ")
                        }
                    }
                    pop()
                }
            }
            cursor = bp + 1
        }
        if (cursor < paragraph.length) {
            parseRichText(paragraph.substring(cursor), medicineNames, formulaNames, symptomKeywords, highlightKeyword, onTermClick)
        }
        }
    }

    val density = LocalDensity.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(myAnnotations) {
                    detectTapGestures(
                        onLongPress = { offset ->
                            textLayoutResult?.let { layout ->
                                val position = layout.getOffsetForPosition(offset).coerceIn(0, paragraph.length)
                                editorPosition = position
                                editingAnnotation = null
                                annotationDraft = ""
                                showAnnotationEditor = true
                            }
                        },
                        onTap = { offset ->
                            textLayoutResult?.let { layout ->
                                val position = layout.getOffsetForPosition(offset)
                                // 优先检查是否点击了批注（使用 position+1 确保点击批注任意位置均可命中）
                                val annTag = annotated.getStringAnnotations("ANNOTATION", position, position + 1).firstOrNull()
                                if (annTag != null) {
                                    val createdAt = annTag.item.toLongOrNull()
                                    val ann = createdAt?.let { id -> myAnnotations.find { a -> a.createdAt == id } }
                                    if (ann != null) {
                                        editingAnnotation = ann
                                        editorPosition = ann.position
                                        annotationDraft = ann.text
                                        showAnnotationEditor = true
                                    }
                                } else {
                                    annotated.getStringAnnotations("TERM", position, position + 1).firstOrNull()?.let {
                                        onTermClick(it.item)
                                    }
                                }
                            }
                        }
                    )
                }
        ) {
            Text(
                text = annotated,
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    color = Color(0xFF333333)
                ),
                onTextLayout = { textLayoutResult = it }
            )

            // Caret 光标指示器
            if (showAnnotationEditor && editingAnnotation == null && editorPosition >= 0) {
                textLayoutResult?.let { layout ->
                    if (editorPosition < layout.layoutInput.text.text.length) {
                        val box = layout.getBoundingBox(editorPosition)
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = box.right.toInt(),
                                        y = box.top.toInt()
                                    )
                                }
                                .width(2.dp)
                                .height(with(density) { box.height.toDp() })
                                .background(Color(0xFF5A9E8F))
                        )
                    }
                }
            }
        }

        // Inline 批注编辑器
        if (showAnnotationEditor) {
            val contextAnnotated = remember(editorPosition, paragraph) {
                val start = (editorPosition - 8).coerceAtLeast(0)
                val end = (editorPosition + 8).coerceAtMost(paragraph.length)
                val prefix = if (start > 0) "…" else ""
                val suffix = if (end < paragraph.length) "…" else ""
                val fullText = paragraph.substring(start, end)
                buildAnnotatedString {
                    append(prefix)
                    append(fullText)
                    append(suffix)
                }
            }
            // 使用 key 确保切换不同批注时编辑器状态完全重置，避免残留旧内容
            val editorKey = editingAnnotation?.createdAt ?: -1L
            key(editorKey, editorPosition) {
            var annotationFieldValue by remember {
                mutableStateOf(
                    androidx.compose.ui.text.input.TextFieldValue(
                        text = annotationDraft,
                        selection = androidx.compose.ui.text.TextRange(annotationDraft.length)
                    )
                )
            }
            var displayMode by remember { mutableStateOf(editingAnnotation?.displayMode ?: "superscript") }
            Card(
                modifier = Modifier
                    .padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFDDDDDD))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (editingAnnotation != null) "编辑批注" else "添加批注",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                    Text(
                        text = contextAnnotated,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                    // 所见即所得批注编辑区
                    com.tcm.casebook.ui.component.WysiwygTextField(
                        value = annotationFieldValue,
                        onValueChange = {
                            annotationFieldValue = it
                            annotationDraft = it.text
                        },
                        modifier = Modifier.fillMaxWidth(),
                        baseFontSize = 14.sp,
                        placeholder = "在此输入批注内容..."
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // 统一富文本工具栏（放在下方，避免系统选择菜单遮挡）
                    com.tcm.casebook.ui.component.RichTextToolbar(
                        value = annotationFieldValue,
                        onValueChange = {
                            annotationFieldValue = it
                            annotationDraft = it.text
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // 显示模式切换
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("显示方式：", fontSize = 12.sp, color = Color.Gray)
                        Row {
                            listOf("superscript" to "上标", "inline" to "正文").forEach { (mode, label) ->
                                TextButton(
                                    onClick = { displayMode = mode },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        color = if (displayMode == mode) Color(0xFF5A9E8F) else Color(0xFF999999)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                    ) {
                        if (editingAnnotation != null) {
                            OutlinedButton(
                                onClick = {
                                    onAnnotationsChange(annotations.filter { it.createdAt != editingAnnotation!!.createdAt })
                                    showAnnotationEditor = false
                                    annotationDraft = ""
                                    editingAnnotation = null
                                },
                                shape = RoundedCornerShape(4.dp),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFE74C3C)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE74C3C)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                            ) { Text("删除", fontSize = 13.sp) }
                        }
                        OutlinedButton(
                            onClick = {
                                showAnnotationEditor = false
                                annotationDraft = ""
                                editingAnnotation = null
                            },
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFCCCCCC)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF666666)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                        ) { Text("取消", fontSize = 13.sp) }
                        Button(
                            onClick = {
                                if (annotationDraft.isNotBlank()) {
                                    if (editingAnnotation != null) {
                                        val updated = annotations.map {
                                            if (it.createdAt == editingAnnotation!!.createdAt) {
                                                it.copy(text = annotationDraft, displayMode = displayMode)
                                            } else it
                                        }
                                        onAnnotationsChange(updated)
                                    } else {
                                        onAnnotationsChange(
                                            annotations + CaseAnnotation(
                                                paragraphIndex = paragraphIndex,
                                                position = editorPosition,
                                                text = annotationDraft,
                                                displayMode = displayMode,
                                                createdAt = System.currentTimeMillis()
                                            )
                                        )
                                    }
                                }
                                showAnnotationEditor = false
                                annotationDraft = ""
                                editingAnnotation = null
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A9E8F)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                        ) { Text("保存", fontSize = 13.sp) }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun MetaInfoSection(
    case: FamousDoctorCase,
    onTagDelete: (String) -> Unit,
    onAddTag: (String) -> Unit
) {
    var showTagInput by remember { mutableStateOf(false) }
    var newTag by remember { mutableStateOf("") }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${case.doctorName} · ${case.dynasty}",
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            case.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { tag ->
                var showDelete by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .border(0.5.dp, Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = { showDelete = true }
                            )
                        }
                ) {
                    Text(tag, fontSize = 12.sp, color = Color(0xFF666666))
                }
                if (showDelete) {
                    AlertDialog(
                        onDismissRequest = { showDelete = false },
                        title = { Text("删除标签") },
                        text = { Text("确定删除标签 \"$tag\" 吗？") },
                        confirmButton = {
                            TextButton(onClick = { onTagDelete(tag); showDelete = false }) {
                                Text("删除", color = Color.Red)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDelete = false }) { Text("取消") }
                        }
                    )
                }
            }
            if (showTagInput) {
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it },
                    modifier = Modifier.width(120.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp)
                )
                TextButton(onClick = {
                    if (newTag.isNotBlank()) {
                        onAddTag(newTag.trim())
                    }
                    showTagInput = false
                    newTag = ""
                }) { Text("+", color = Color(0xFF5A9E8F)) }
            } else {
                IconButton(onClick = { showTagInput = true }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "添加标签", tint = Color(0xFF5A9E8F), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.parseRichText(
    text: String,
    medicineNames: List<String>,
    formulaNames: List<String>,
    symptomKeywords: List<String>,
    highlightKeyword: String,
    onTermClick: (String) -> Unit
) {
    var cursor = 0

    while (cursor < text.length) {
        val bStart = text.indexOf("[b]", cursor)
        val cStart = text.indexOf("[c:", cursor)
        val sStart = text.indexOf("[s:", cursor)
        val hlStart = if (highlightKeyword.isNotBlank()) text.indexOf(highlightKeyword, cursor, ignoreCase = true) else -1

        val nextSpecial = listOfNotNull(
            bStart.takeIf { it >= 0 }?.let { it to "b" },
            cStart.takeIf { it >= 0 }?.let { it to "c" },
            sStart.takeIf { it >= 0 }?.let { it to "s" },
            hlStart.takeIf { it >= 0 }?.let { it to "hl" }
        ).minByOrNull { it.first }

        if (nextSpecial == null) {
            appendStyledText(text.substring(cursor), medicineNames, formulaNames, symptomKeywords, onTermClick)
            break
        }

        if (nextSpecial.first > cursor) {
            appendStyledText(text.substring(cursor, nextSpecial.first), medicineNames, formulaNames, symptomKeywords, onTermClick)
        }

        when (nextSpecial.second) {
            "b" -> {
                val end = text.indexOf("[/b]", nextSpecial.first)
                if (end >= 0) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        appendStyledText(text.substring(nextSpecial.first + 3, end), medicineNames, formulaNames, symptomKeywords, onTermClick)
                    }
                    cursor = end + 4
                } else {
                    append("[b]")
                    cursor = nextSpecial.first + 3
                }
            }
            "c" -> {
                val cEnd = text.indexOf("]", nextSpecial.first)
                val end = text.indexOf("[/c]", cEnd)
                if (cEnd >= 0 && end >= 0) {
                    val colorStr = text.substring(nextSpecial.first + 3, cEnd)
                    val color = runCatching { Color(android.graphics.Color.parseColor(colorStr)) }.getOrElse { Color(0xFF333333) }
                    withStyle(SpanStyle(color = color)) {
                        appendStyledText(text.substring(cEnd + 1, end), medicineNames, formulaNames, symptomKeywords, onTermClick)
                    }
                    cursor = end + 4
                } else {
                    append("[c:")
                    cursor = nextSpecial.first + 3
                }
            }
            "s" -> {
                val sEnd = text.indexOf("]", nextSpecial.first)
                val end = text.indexOf("[/s]", sEnd)
                if (sEnd >= 0 && end >= 0) {
                    val size = text.substring(nextSpecial.first + 3, sEnd).toIntOrNull() ?: 16
                    withStyle(SpanStyle(fontSize = size.sp)) {
                        appendStyledText(text.substring(sEnd + 1, end), medicineNames, formulaNames, symptomKeywords, onTermClick)
                    }
                    cursor = end + 4
                } else {
                    append("[s:")
                    cursor = nextSpecial.first + 3
                }
            }
            "hl" -> {
                withStyle(SpanStyle(background = Color(0xFFE8F5F2), color = Color(0xFF5A9E8F), fontWeight = FontWeight.Bold)) {
                    append(text.substring(nextSpecial.first, nextSpecial.first + highlightKeyword.length))
                }
                cursor = nextSpecial.first + highlightKeyword.length
            }
            else -> cursor = nextSpecial.first + 1
        }
    }
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendStyledText(
    text: String,
    medicineNames: List<String>,
    formulaNames: List<String>,
    symptomKeywords: List<String>,
    onTermClick: (String) -> Unit
) {
    var cursor = 0
    while (cursor < text.length) {
        var found: Pair<String, Int>? = null
        var foundType = 0

        for (name in formulaNames) {
            val idx = text.indexOf(name, cursor, ignoreCase = true)
            if (idx >= 0 && (found == null || idx < found.second)) {
                found = name to idx
                foundType = 1
            }
        }
        for (name in medicineNames) {
            val idx = text.indexOf(name, cursor, ignoreCase = true)
            if (idx >= 0 && (found == null || idx < found.second)) {
                found = name to idx
                foundType = 2
            }
        }
        for (kw in symptomKeywords) {
            val idx = text.indexOf(kw, cursor, ignoreCase = true)
            if (idx >= 0 && (found == null || idx < found.second)) {
                found = kw to idx
                foundType = 3
            }
        }

        if (found == null) {
            append(text.substring(cursor))
            break
        }

        if (found.second > cursor) {
            append(text.substring(cursor, found.second))
        }

        val color = when (foundType) {
            1 -> Color(0xFFB87333)
            2 -> Color(0xFF5A9E8F)
            else -> Color(0xFF4A90E2)
        }
        pushStringAnnotation("TERM", found.first)
        withStyle(SpanStyle(color = color, textDecoration = TextDecoration.Underline)) {
            append(found.first)
        }
        pop()
        cursor = found.second + found.first.length
    }
}

@Composable
private fun BlankCardInFlow(block: TextBlock.BlankCard) {
    val bg = runCatching { Color(android.graphics.Color.parseColor(block.bgColor)) }.getOrElse { Color(0xFFFAFAFA) }
    val tColor = runCatching { Color(android.graphics.Color.parseColor(block.titleColor)) }.getOrElse { Color(0xFF333333) }
    val cColor = runCatching { Color(android.graphics.Color.parseColor(block.contentColor)) }.getOrElse { Color(0xFF666666) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFDDDDDD))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (block.title.isNotBlank()) {
                Text(
                    text = block.title,
                    fontSize = block.titleSize.sp,
                    fontWeight = if (block.titleBold) FontWeight.Bold else FontWeight.Normal,
                    color = tColor
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = block.content,
                fontSize = block.contentSize.sp,
                fontWeight = if (block.contentBold) FontWeight.Bold else FontWeight.Normal,
                color = cColor,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun PrescriptionCardInFlow(
    block: TextBlock.Prescription,
    onImport: () -> Unit = {}
) {
    val medicines = remember(block.composition) {
        runCatching { JsonUtil.fromJsonList<MedicineItem>(block.composition) }.getOrElse { emptyList() }
    }
    val bg = runCatching { Color(android.graphics.Color.parseColor(block.bgColor)) }.getOrElse { Color(0xFFF5F5F5) }
    val tColor = runCatching { Color(android.graphics.Color.parseColor(block.titleColor)) }.getOrElse { Color(0xFF333333) }
    val cColor = runCatching { Color(android.graphics.Color.parseColor(block.contentColor)) }.getOrElse { Color(0xFF666666) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFDDDDDD))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = block.name.ifBlank { "医案处方" },
                    fontWeight = if (block.titleBold) FontWeight.Bold else FontWeight.Normal,
                    fontSize = block.titleSize.sp,
                    color = tColor
                )
                TextButton(onClick = onImport) {
                    Text("导入常用方笺", fontSize = 12.sp, color = Color(0xFF5A9E8F))
                }
            }
            if (medicines.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                medicines.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { m ->
                            Text(
                                text = "${m.name} ${m.dosage.toInt()}${m.unit}",
                                fontSize = block.contentSize.sp,
                                fontWeight = if (block.contentBold) FontWeight.Bold else FontWeight.Normal,
                                color = cColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            } else if (block.composition.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    block.composition,
                    fontSize = block.contentSize.sp,
                    fontWeight = if (block.contentBold) FontWeight.Bold else FontWeight.Normal,
                    color = cColor
                )
            }
        }
    }
}

@Composable
private fun TermBottomSheet(term: String, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(term, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF333333))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "关闭")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("释义", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF666666))
            Spacer(modifier = Modifier.height(4.dp))
            Text("此处为 $term 的释义与说明。", fontSize = 14.sp, color = Color(0xFF666666), lineHeight = 20.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("本案作用", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF666666))
            Spacer(modifier = Modifier.height(4.dp))
            Text("该术语在本医案中的具体作用与意义。", fontSize = 14.sp, color = Color(0xFF666666), lineHeight = 20.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("关联医案", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF666666))
            Spacer(modifier = Modifier.height(4.dp))
            Text("查看包含 $term 的其他医案...", fontSize = 14.sp, color = Color(0xFF5A9E8F))
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Serializable
data class CaseAnnotation(
    val paragraphIndex: Int = 0,
    val position: Int = 0,
    val text: String = "",
    val displayMode: String = "superscript", // "superscript" | "inline"
    val createdAt: Long = System.currentTimeMillis()
)

private fun loadAnnotations(context: Context, caseId: Long): List<CaseAnnotation> {
    val prefs = context.getSharedPreferences("case_annotations", Context.MODE_PRIVATE)
    val json = prefs.getString("case_$caseId", "[]") ?: "[]"
    return runCatching { JsonUtil.fromJsonList<CaseAnnotation>(json) }.getOrElse { emptyList() }
}

private fun saveAnnotations(context: Context, caseId: Long, annotations: List<CaseAnnotation>) {
    val prefs = context.getSharedPreferences("case_annotations", Context.MODE_PRIVATE)
    prefs.edit().putString("case_$caseId", JsonUtil.toJson(annotations)).apply()
}

private fun importToFavoriteFormula(case: FamousDoctorCase, viewModel: MainViewModel) {
    val formula = com.tcm.casebook.data.entity.FavoriteFormula(
        name = case.prescriptionName,
        sourceCaseId = case.caseId,
        sourceCaseTitle = case.title,
        sourceDoctor = "${case.doctorName} · ${case.dynasty}",
        sourceBook = case.sourceBook,
        medicines = case.prescriptionComposition,
        customTags = case.tags
    )
    viewModel.saveFavoriteFormula(formula) {}
}
