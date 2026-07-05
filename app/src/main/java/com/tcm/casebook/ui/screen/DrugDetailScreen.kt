@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Drug
import com.tcm.casebook.data.entity.Herb
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// 本草汇言卡片数据结构
private data class AnnotationCard(
    val book: String,
    val author: String,
    val content: String,
    var isMarked: Boolean = false,
    var isExpanded: Boolean = true
)

private fun parseAnnotationCards(jsonText: String): List<AnnotationCard> {
    return try {
        val array = JSONArray(jsonText)
        List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            AnnotationCard(
                book = obj.optString("book", ""),
                author = obj.optString("author", ""),
                content = obj.optString("content", ""),
                isMarked = obj.optBoolean("isMarked", false),
                isExpanded = obj.optBoolean("isExpanded", true)
            )
        }
    } catch (_: Exception) {
        // 兼容旧格式：非JSON或简单数组格式，整体作为一张卡片
        emptyList()
    }
}

private fun cardsToJson(cards: List<AnnotationCard>): String {
    val array = JSONArray()
    cards.forEach { card ->
        val obj = JSONObject()
        obj.put("book", card.book)
        obj.put("author", card.author)
        obj.put("content", card.content)
        obj.put("isMarked", card.isMarked)
        obj.put("isExpanded", card.isExpanded)
        array.put(obj)
    }
    return array.toString()
}

@Composable
fun DrugDetailScreen(navController: NavController, drugId: Long, viewModel: MainViewModel = viewModel()) {
    val scope = rememberCoroutineScope()
    val drugs by viewModel.allDrugs.collectAsState()
    val herbs by viewModel.allHerbs.collectAsState()

    val existing = remember(drugId, drugs) { drugs.find { it.drugId == drugId } }
    var isEditing by remember { mutableStateOf(drugId == 0L) }

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var drugIntroduction by remember { mutableStateOf(existing?.drugIntroduction ?: "") }
    var classicAnnotations by remember { mutableStateOf(existing?.classicAnnotations ?: "") }
    var modernResearch by remember { mutableStateOf(existing?.modernResearch ?: "") }

    val linkedHerb = remember(existing, herbs) {
        existing?.let { herbs.find { h -> h.name == it.name } }
    }

    var syncMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            category = it.category
            drugIntroduction = it.drugIntroduction
            classicAnnotations = it.classicAnnotations
            modernResearch = it.modernResearch
        }
    }

    LaunchedEffect(syncMessage) {
        if (syncMessage != null) {
            kotlinx.coroutines.delay(2000)
            syncMessage = null
        }
    }

    // 编辑模式下新增的空白卡片列表
    var editingCards by remember { mutableStateOf(listOf<AnnotationCard>()) }
    LaunchedEffect(isEditing, classicAnnotations) {
        if (isEditing) {
            val parsed = parseAnnotationCards(classicAnnotations)
            editingCards = if (parsed.isEmpty() && classicAnnotations.isNotBlank()) {
                // 旧格式整体作为一张卡片
                listOf(AnnotationCard(book = "", author = "", content = classicAnnotations))
            } else {
                parsed.ifEmpty { listOf(AnnotationCard(book = "", author = "", content = "")) }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = if (existing == null) "新增本草" else name,
                onBack = { navController.popBackStack() },
                actions = {
                    if (existing != null) {
                        IconButton(onClick = {
                            if (isEditing && editingCards.isNotEmpty()) {
                                // 保存前把卡片列表序列化为JSON
                                classicAnnotations = cardsToJson(editingCards.filter { it.book.isNotBlank() || it.content.isNotBlank() })
                            }
                            isEditing = !isEditing
                        }) {
                            Icon(
                                if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                                contentDescription = if (isEditing) "保存" else "编辑"
                            )
                        }
                    }
                    if (existing != null && !isEditing) {
                        IconButton(onClick = {
                            scope.launch {
                                viewModel.repo.softDeleteDrug(existing.drugId)
                                navController.popBackStack()
                            }
                        }) { Icon(Icons.Default.Delete, contentDescription = "删除") }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isEditing) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FloatingActionButton(
                        onClick = {
                            editingCards = editingCards + AnnotationCard(book = "", author = "", content = "")
                        },
                        containerColor = Color(0xFFF5F5F5)
                    ) { Icon(Icons.Default.Add, contentDescription = "添加卡片", tint = Ochre) }
                    FloatingActionButton(
                        onClick = {
                            scope.launch {
                                classicAnnotations = cardsToJson(editingCards.filter { it.book.isNotBlank() || it.content.isNotBlank() })
                                val drug = Drug(
                                    drugId = existing?.drugId ?: 0,
                                    name = name,
                                    category = category,
                                    drugIntroduction = drugIntroduction,
                                    classicAnnotations = classicAnnotations,
                                    modernResearch = modernResearch,
                                    isMarked = existing?.isMarked ?: false,
                                    sortOrder = existing?.sortOrder ?: drugs.size
                                )
                                if (existing == null) viewModel.repo.saveDrug(drug) else viewModel.repo.updateDrug(drug)
                                isEditing = false
                            }
                        },
                        containerColor = Ochre
                    ) { Icon(Icons.Default.Save, contentDescription = "保存", tint = Color.White) }
                }
            }
        }
    ) { padding ->
        if (isEditing) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .background(Color.White)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("药名") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("药物分类") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = drugIntroduction, onValueChange = { drugIntroduction = it }, label = { Text("药物介绍") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                Spacer(modifier = Modifier.height(16.dp))

                Text("本草汇言", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ochre)
                Spacer(modifier = Modifier.height(8.dp))
                editingCards.forEachIndexed { index, card ->
                    AnnotationCardEditor(
                        card = card,
                        onUpdate = { updated ->
                            editingCards = editingCards.toMutableList().apply { set(index, updated) }
                        },
                        onDelete = {
                            editingCards = editingCards.toMutableList().apply { removeAt(index) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = modernResearch, onValueChange = { modernResearch = it }, label = { Text("现代药理研究") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .background(Color.White)
            ) {
                if (existing == null) {
                    Text("未找到该本草", color = Color.Gray)
                } else {
                    if (existing.category.isNotBlank()) {
                        AssistChip(onClick = {}, label = { Text(existing.category) })
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (existing.drugIntroduction.isNotBlank()) {
                        SectionTitle("药物介绍")
                        SelectionContainer { Text(existing.drugIntroduction, fontSize = 15.sp, lineHeight = 22.sp) }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 本草汇言 — 卡片样式
                    if (existing.classicAnnotations.isNotBlank()) {
                        SectionTitle("本草汇言")
                        ClassicAnnotationsCardList(
                            jsonText = existing.classicAnnotations,
                            onUpdateCards = { updatedJson ->
                                scope.launch {
                                    val updatedDrug = existing.copy(classicAnnotations = updatedJson)
                                    viewModel.repo.updateDrug(updatedDrug)
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (existing.modernResearch.isNotBlank()) {
                        SectionTitle("现代药理研究")
                        SelectionContainer { Text(existing.modernResearch, fontSize = 15.sp, lineHeight = 22.sp) }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 兜底：若新字段为空，回退展示旧字段
                    if (existing.drugIntroduction.isBlank() && existing.classicAnnotations.isBlank() && existing.modernResearch.isBlank()) {
                        if (existing.property.isNotBlank() || existing.flavor.isNotBlank() || existing.meridian.isNotBlank()) {
                            SectionTitle("性味归经")
                            SelectionContainer {
                                Text(
                                    buildString {
                                        if (existing.property.isNotBlank()) append(existing.property)
                                        if (existing.flavor.isNotBlank()) { if (isNotBlank()) append("，"); append(existing.flavor) }
                                        if (existing.meridian.isNotBlank()) { if (isNotBlank()) append("，归"); append(existing.meridian) }
                                    },
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (existing.usageDosage.isNotBlank()) {
                            SectionTitle("用法用量")
                            SelectionContainer { Text(existing.usageDosage, fontSize = 15.sp) }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (existing.efficacy.isNotBlank()) {
                            SectionTitle("功效")
                            SelectionContainer { Text(existing.efficacy, fontSize = 15.sp) }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (existing.precautions.isNotBlank()) {
                            SectionTitle("注意事项 / 禁忌")
                            SelectionContainer { Text(existing.precautions, fontSize = 15.sp) }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    if (linkedHerb != null) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val updatedHerb = linkedHerb.copy(
                                        usageDetail = existing.usageDosage,
                                        efficacy = existing.efficacy,
                                        contraindications = existing.precautions
                                    )
                                    viewModel.repo.updateHerb(updatedHerb)
                                    syncMessage = "已同步到中药库：${linkedHerb.name}"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("同步到中药库")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {},
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("中药库中无对应记录")
                        }
                    }
                }
            }
        }

        syncMessage?.let { msg ->
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
                Snackbar(
                    modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                    containerColor = Ochre
                ) { Text(msg, color = Color.White) }
            }
        }
    }
}

// ===== 编辑模式：单张卡片编辑器 =====
@Composable
private fun AnnotationCardEditor(
    card: AnnotationCard,
    onUpdate: (AnnotationCard) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            OutlinedTextField(
                value = card.book,
                onValueChange = { onUpdate(card.copy(book = it)) },
                label = { Text("书名") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = card.author,
                onValueChange = { onUpdate(card.copy(author = it)) },
                label = { Text("作者/朝代") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = card.content,
                onValueChange = { onUpdate(card.copy(content = it)) },
                label = { Text("原文内容") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = WarningRed)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("删除此卡片")
            }
        }
    }
}

// ===== 详情模式：卡片列表（可折叠+收藏+置顶） =====
@Composable
private fun ClassicAnnotationsCardList(
    jsonText: String,
    onUpdateCards: (String) -> Unit
) {
    var cards by remember(jsonText) {
        mutableStateOf(parseAnnotationCards(jsonText).let { parsed ->
            if (parsed.isEmpty() && jsonText.isNotBlank()) {
                listOf(AnnotationCard(book = "", author = "", content = jsonText))
            } else {
                parsed
            }
        })
    }

    // 按收藏状态排序：收藏的置顶
    val sortedCards = remember(cards) {
        cards.sortedWith(compareByDescending<AnnotationCard> { it.isMarked }.thenBy { it.book })
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        sortedCards.forEach { card ->
            val originalIndex = cards.indexOfFirst { it.book == card.book && it.content == card.content }
            AnnotationCardItem(
                card = card,
                onToggleExpand = {
                    if (originalIndex >= 0) {
                        val updated = cards.toMutableList().apply { set(originalIndex, card.copy(isExpanded = !card.isExpanded)) }
                        cards = updated
                        onUpdateCards(cardsToJson(updated))
                    }
                },
                onToggleMark = {
                    if (originalIndex >= 0) {
                        val updated = cards.toMutableList().apply { set(originalIndex, card.copy(isMarked = !card.isMarked)) }
                        cards = updated
                        onUpdateCards(cardsToJson(updated))
                    }
                }
            )
        }
    }
}

@Composable
private fun AnnotationCardItem(
    card: AnnotationCard,
    onToggleExpand: () -> Unit,
    onToggleMark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = MaterialTheme.shapes.medium, clip = false)
            .clip(MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (card.book.isNotBlank()) {
                        Text(
                            card.book,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF333333)
                        )
                    }
                    if (card.author.isNotBlank()) {
                        Text(
                            card.author,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
                Row {
                    // 收藏按钮
                    IconButton(onClick = onToggleMark, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (card.isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (card.isMarked) "已收藏" else "收藏",
                            tint = if (card.isMarked) Ochre else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // 折叠按钮
                    IconButton(onClick = onToggleExpand, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (card.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (card.isExpanded) "折叠" else "展开",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (card.isExpanded && card.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))
                SelectionContainer {
                    Text(
                        card.content,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF444444)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 16.sp, color = Ochre, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(6.dp))
}
