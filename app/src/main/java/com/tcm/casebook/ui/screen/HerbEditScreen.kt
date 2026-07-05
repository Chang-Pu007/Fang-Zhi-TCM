@file:OptIn(ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Drug
import com.tcm.casebook.data.entity.Herb
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray

// 中药饮片默认分类顺序
val DEFAULT_HERB_CATEGORIES = listOf(
    "解表药", "清热药", "泻下药", "祛风湿药", "化湿药",
    "利水渗湿药", "温里药", "理气药", "消食药", "驱虫药",
    "止血药", "活血化瘀药", "化痰止咳平喘药", "安神药", "平肝息风药",
    "开窍药", "补虚药", "收涩药", "涌吐药", "攻毒杀虫止痒药",
    "拔毒化腐生肌药", "其他"
)

@Composable
fun HerbEditScreen(navController: NavController, herbId: Long, viewModel: MainViewModel = viewModel()) {
    val herbs by viewModel.allHerbs.collectAsState()
    val drugs by viewModel.allDrugs.collectAsState()
    val existing = remember(herbs) { herbs.find { it.herbId == herbId } }
    val scope = rememberCoroutineScope()

    val linkedDrug = remember(existing, drugs) {
        existing?.let { drugs.find { d -> d.name == it.name } }
    }

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var property by remember { mutableStateOf(existing?.property ?: "") }
    var flavor by remember { mutableStateOf(existing?.flavor ?: "") }
    var meridian by remember { mutableStateOf(existing?.meridian ?: "") }
    var efficacy by remember { mutableStateOf(existing?.efficacy ?: "") }
    var usageDetail by remember { mutableStateOf(existing?.usageDetail ?: "") }
    var dosageMin by remember { mutableStateOf(existing?.dosageMin?.toString() ?: "") }
    var dosageMax by remember { mutableStateOf(existing?.dosageMax?.toString() ?: "") }
    var contraindications by remember { mutableStateOf(existing?.contraindications ?: "") }
    var toxicity by remember { mutableStateOf(existing?.toxicity ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    var showClassicAnnotations by remember { mutableStateOf(false) }
    var showModernResearch by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            category = it.category
            property = it.property
            flavor = it.flavor
            meridian = it.meridian
            efficacy = it.efficacy
            usageDetail = it.usageDetail
            dosageMin = it.dosageMin.toString()
            dosageMax = it.dosageMax.toString()
            contraindications = it.contraindications
            toxicity = it.toxicity
            notes = it.notes
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (herbId == 0L) "新增中药饮片" else "编辑中药饮片", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledTextField(value = name, onValueChange = { name = it }, label = "药物名称 *")
            Spacer(modifier = Modifier.height(8.dp))

            // 类别
            Text("类别", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val allCats = (DEFAULT_HERB_CATEGORIES + category).distinct()
                allCats.forEach { cat ->
                    ChoiceChip(
                        text = cat,
                        selected = category == cat,
                        onClick = { category = if (category == cat) "" else cat }
                    )
                }
            }
            OutlinedTextField(
                value = if (category !in DEFAULT_HERB_CATEGORIES) category else "",
                onValueChange = { category = it },
                label = { Text("自定义类别") },
                modifier = Modifier.fillMaxWidth(),
                enabled = category !in DEFAULT_HERB_CATEGORIES || category.isBlank()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 药性
            Text("药性")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("大寒", "寒", "微寒", "凉", "微凉", "平", "微温", "温", "大热", "热").forEach { p ->
                    ChoiceChip(
                        text = p,
                        selected = property == p,
                        onClick = { property = if (property == p) "" else p }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // 药味
            Text("药味")
            MultiChoiceChips(
                options = listOf("辛", "微辛", "甘", "微甘", "酸", "微酸", "苦", "微苦", "咸", "微咸", "淡", "微淡", "涩", "微涩"),
                selected = flavor.split(",").filter { it.isNotBlank() },
                onToggle = {
                    val list = flavor.split(",").filter { it.isNotBlank() }.toMutableList()
                    if (list.contains(it)) list.remove(it) else list.add(it)
                    flavor = list.joinToString(",")
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 归经
            Text("归经")
            MultiChoiceChips(
                options = listOf("心", "肝", "脾", "肺", "肾", "胃", "胆", "大肠", "小肠", "膀胱", "心包", "三焦"),
                selected = meridian.split(",").filter { it.isNotBlank() },
                onToggle = {
                    val list = meridian.split(",").filter { it.isNotBlank() }.toMutableList()
                    if (list.contains(it)) list.remove(it) else list.add(it)
                    meridian = list.joinToString(",")
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 功效
            LabeledTextField(value = efficacy, onValueChange = { efficacy = it }, label = "功效", minLines = 3)
            Spacer(modifier = Modifier.height(8.dp))

            // 用法用量
            LabeledTextField(value = usageDetail, onValueChange = { usageDetail = it }, label = "用法用量", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))

            // 剂量范围
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dosageMin,
                    onValueChange = { dosageMin = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("最小剂量(g)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = dosageMax,
                    onValueChange = { dosageMax = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("最大剂量(g)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // 注意事项/禁忌
            LabeledTextField(value = contraindications, onValueChange = { contraindications = it }, label = "注意事项/禁忌", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))

            // 毒性（文本选择）
            Text("毒性", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("无", "有小毒", "有毒", "大毒", "剧毒").forEach { option ->
                    AssistChip(
                        onClick = { toxicity = option },
                        label = { Text(option) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (toxicity == option) WarningRed.copy(alpha = 0.2f) else Color.Transparent,
                            labelColor = if (toxicity == option) WarningRed else Color.Gray
                        ),
                        border = BorderStroke(1.dp, if (toxicity == option) WarningRed else Color.LightGray)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // 个人备注
            LabeledTextField(value = notes, onValueChange = { notes = it }, label = "个人备注", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))

            // 历代本草汇解折叠区域
            if (linkedDrug != null) {
                Spacer(modifier = Modifier.height(8.dp))
                ClassicAnnotationsFoldable(drug = linkedDrug, expanded = showClassicAnnotations, onToggle = { showClassicAnnotations = !showClassicAnnotations })
                Spacer(modifier = Modifier.height(12.dp))
                ModernResearchFoldable(drug = linkedDrug, expanded = showModernResearch, onToggle = { showModernResearch = !showModernResearch })
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val herb = Herb(
                        herbId = existing?.herbId ?: 0,
                        name = name,
                        category = category,
                        property = property,
                        flavor = flavor,
                        meridian = meridian,
                        dosageMin = dosageMin.toFloatOrNull() ?: 0f,
                        dosageMax = dosageMax.toFloatOrNull() ?: 0f,
                        usageDetail = usageDetail,
                        efficacy = efficacy,
                        contraindications = contraindications,
                        toxicity = toxicity,
                        notes = notes,
                        isToxic = toxicity.isNotBlank() && toxicity != "无",
                        sourceType = if (existing?.sourceType == "自定义" || herbId == 0L) "自定义" else "预置",
                        presetId = if (herbId != 0L && existing?.sourceType == "预置") existing.herbId else existing?.presetId,
                        updatedAt = System.currentTimeMillis()
                    )
                    scope.launch {
                        if (herbId != 0L && existing?.sourceType == "预置") {
                            viewModel.repo.softDeleteHerb(existing.herbId)
                            viewModel.repo.saveHerb(herb.copy(herbId = 0, sourceType = "自定义", presetId = existing.herbId))
                        } else {
                            viewModel.repo.saveHerb(herb)
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = name.isNotBlank()
            ) { Text("保存") }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ClassicAnnotationsFoldable(drug: Drug, expanded: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF8F0)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Ochre, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("历代本草汇解", fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Ochre)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "折叠" else "展开",
                    tint = Ochre
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                if (drug.classicAnnotations.isNotBlank()) {
                    ClassicAnnotationsContent(drug.classicAnnotations)
                } else if (drug.usageDosage.isNotBlank() || drug.efficacy.isNotBlank() || drug.precautions.isNotBlank()) {
                    if (drug.usageDosage.isNotBlank()) {
                        SectionTitleSmall("用法用量")
                        SelectionContainer { Text(drug.usageDosage, fontSize = 14.sp) }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (drug.efficacy.isNotBlank()) {
                        SectionTitleSmall("功效")
                        SelectionContainer { Text(drug.efficacy, fontSize = 14.sp) }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (drug.precautions.isNotBlank()) {
                        SectionTitleSmall("注意事项/禁忌")
                        SelectionContainer { Text(drug.precautions, fontSize = 14.sp) }
                    }
                } else {
                    Text("暂无本草汇解", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

private data class HerbClassicEntry(val book: String, val content: String)

private fun parseHerbClassicAnnotations(jsonText: String): List<HerbClassicEntry> {
    return try {
        val array = JSONArray(jsonText)
        List(array.length()) { i ->
            val obj = array.getJSONObject(i)
            HerbClassicEntry(
                book = obj.optString("book", ""),
                content = obj.optString("content", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

@Composable
private fun ClassicAnnotationsContent(jsonText: String) {
    val entries = remember(jsonText) { parseHerbClassicAnnotations(jsonText) }
    if (entries.isNotEmpty()) {
        entries.forEachIndexed { i, entry ->
            if (entry.book.isNotBlank()) {
                Text(entry.book, fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Ochre)
                Spacer(modifier = Modifier.height(2.dp))
            }
            if (entry.content.isNotBlank()) {
                SelectionContainer { Text(entry.content, fontSize = 14.sp) }
            }
            if (i < entries.size - 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    } else {
        SelectionContainer { Text(jsonText, fontSize = 14.sp) }
    }
}

@Composable
private fun ModernResearchFoldable(drug: Drug, expanded: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F8FF)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFF2E8B57), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("现代药理学研究", fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color(0xFF2E8B57))
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "折叠" else "展开",
                    tint = Color(0xFF2E8B57)
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                if (drug.modernResearch.isNotBlank()) {
                    SelectionContainer { Text(drug.modernResearch, fontSize = 14.sp) }
                } else {
                    Text("暂无现代药理学研究", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionTitleSmall(text: String) {
    Text(text, fontSize = 13.sp, color = Ochre, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    Spacer(modifier = Modifier.height(4.dp))
}
