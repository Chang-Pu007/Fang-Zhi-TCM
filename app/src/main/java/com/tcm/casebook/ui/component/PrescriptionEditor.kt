@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tcm.casebook.data.entity.Herb
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.data.model.MedicineItem
import com.tcm.casebook.data.model.PrescriptionPatentItem
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.ParsedPrescriptionItem
import com.tcm.casebook.util.PrescriptionParser

@Composable
fun PrescriptionEditor(
    medicines: List<MedicineItem>,
    onAdd: () -> Unit,
    onInsertBelow: (index: Int) -> Unit,
    onRemove: (index: Int) -> Unit,
    onReorder: (from: Int, to: Int) -> Unit,
    onMedicineChange: (index: Int, item: MedicineItem) -> Unit,
    onAddMedicines: (List<MedicineItem>) -> Unit = {},
    patentMedicines: List<PrescriptionPatentItem> = emptyList(),
    onAddPatent: () -> Unit,
    onRemovePatent: (index: Int) -> Unit,
    warnings: List<String> = emptyList(),
    herbs: List<Herb> = emptyList(),
    onCallFormulaLibrary: () -> Unit = {},
    onCallFavoriteFormulas: () -> Unit = {}
) {
    val context = LocalContext.current
    var showSmartPaste by remember { mutableStateOf(false) }
    var showConvert by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 工具栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onCallFormulaLibrary,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
            ) { Text("方剂库") }
            OutlinedButton(
                onClick = { showSmartPaste = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
            ) { Text("智能粘贴") }
            OutlinedButton(
                onClick = { showConvert = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
            ) { Text("剂量换算") }
            OutlinedButton(
                onClick = onCallFavoriteFormulas,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
            ) { Text("常用方笺") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 中药饮片
        Text("中药饮片", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (medicines.isEmpty()) {
            Text("暂无药物，点击下方按钮添加或从方剂库/粘贴导入", fontSize = 14.sp, color = Color.Gray)
        } else {
            ReorderableLazyColumn(
                items = medicines,
                onMove = { from, to -> onReorder(from, to) },
                modifier = Modifier.heightIn(max = 600.dp)
            ) { medicine, isDragging, dragHandle ->
                val index = medicines.indexOf(medicine)
                MedicineEditRow(
                    index = index,
                    medicine = medicine,
                    herbs = herbs,
                    warning = warnings.getOrNull(index),
                    isDragging = isDragging,
                    dragHandle = dragHandle,
                    onChange = { onMedicineChange(index, it) },
                    onInsertBelow = { onInsertBelow(index) },
                    onRemove = { onRemove(index) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        OutlinedButton(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
        ) { Text("+ 添加一味药") }

        Spacer(modifier = Modifier.height(16.dp))

        // 中成药
        Text("中成药", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (patentMedicines.isEmpty()) {
            Text("暂无中成药", fontSize = 14.sp, color = Color.Gray)
        }

        patentMedicines.forEachIndexed { index, item ->
            PatentEditRow(
                item = item,
                onRemove = { onRemovePatent(index) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedButton(
            onClick = onAddPatent,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
        ) { Text("+ 添加中成药") }
    }

    if (showSmartPaste) {
        SmartPasteDialog(
            herbs = herbs,
            onDismiss = { showSmartPaste = false },
            onConfirm = { parsed ->
                val items = parsed.map { item ->
                    MedicineItem(
                        name = item.matchedHerbName ?: item.name,
                        dosage = item.dosage.toFloat(),
                        unit = "g"
                    )
                }
                onAddMedicines(items)
                showSmartPaste = false
            }
        )
    }

    if (showConvert) {
        ConvertToolDialog(
            onDismiss = { showConvert = false },
            initialMode = ConvertMode.Dose
        )
    }
}

@Composable
private fun MedicineEditRow(
    index: Int,
    medicine: MedicineItem,
    herbs: List<Herb>,
    warning: String?,
    isDragging: Boolean,
    dragHandle: Modifier,
    onChange: (MedicineItem) -> Unit,
    onInsertBelow: () -> Unit,
    onRemove: () -> Unit
) {
    var nameQuery by remember(medicine.name) { mutableStateOf(medicine.name) }
    var showProcessing by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    val herbNames = remember(herbs) { herbs.map { it.name } }
    val suggestions = remember(nameQuery, herbNames) {
        herbNames
            .filter { it.contains(nameQuery) && nameQuery.isNotBlank() && it != nameQuery }
            .sortedWith(
                compareByDescending<String> {
                    when {
                        it == nameQuery -> 3
                        it.startsWith(nameQuery) -> 2
                        else -> 1
                    }
                }.thenBy { it }
            )
    }
    val matchedHerb = remember(nameQuery, herbs) {
        PrescriptionParser.fuzzyMatchHerb(nameQuery, herbs)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(dragHandle),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isDragging -> Ochre.copy(alpha = 0.12f)
                warning != null -> WarningRed.copy(alpha = 0.08f)
                else -> Color.White
            }
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = when {
                isDragging -> Ochre
                warning != null -> WarningRed
                else -> Color.LightGray
            }
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DragHandle(modifier = Modifier.size(32.dp))
                Text("${index + 1}.", fontSize = 14.sp, modifier = Modifier.width(24.dp))
                // 药名输入 + 自动完成
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = nameQuery,
                        onValueChange = {
                            nameQuery = it
                            showSuggestions = true
                            onChange(medicine.copy(name = it))
                        },
                        label = { Text("药名") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showSuggestions && suggestions.isNotEmpty()) {
                        DropdownMenu(
                            expanded = true,
                            onDismissRequest = { showSuggestions = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .heightIn(max = 400.dp)
                                .background(Color.White)
                        ) {
                            suggestions.forEach { suggestion ->
                                DropdownMenuItem(
                                    text = { Text(suggestion) },
                                    onClick = {
                                        nameQuery = suggestion
                                        showSuggestions = false
                                        onChange(medicine.copy(name = suggestion))
                                    }
                                )
                            }
                        }
                    }
                }
                if (matchedHerb != null && matchedHerb.second < 1.0) {
                    Text(
                        "${matchedHerb.first.name}",
                        fontSize = 12.sp,
                        color = Ochre,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clickable {
                                nameQuery = matchedHerb.first.name
                                showSuggestions = false
                                onChange(medicine.copy(name = matchedHerb.first.name))
                            }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                // 剂量
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = if (medicine.dosage > 0) medicine.dosage.toString() else "",
                        onValueChange = {
                            val filtered = it.filter { c -> c.isDigit() || c == '.' }
                            onChange(medicine.copy(dosage = filtered.toFloatOrNull() ?: 0f))
                        },
                        label = { Text("剂量") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(72.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("g", fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // 炮制选择
                Box {
                    OutlinedButton(
                        onClick = { showProcessing = true },
                        modifier = Modifier.width(80.dp)
                    ) { Text(medicine.processing.ifBlank { "生" }) }
                    DropdownMenu(
                        expanded = showProcessing,
                        onDismissRequest = { showProcessing = false }
                    ) {
                        listOf("生", "炙", "炒", "煅", "炭", "酒制", "醋制", "盐制", "姜制").forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    onChange(medicine.copy(processing = p))
                                    showProcessing = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 特殊煎服（支持自定义标签，如捣碎、先煎、后下等）
                val mainViewModel: MainViewModel = viewModel()
                val allTags by mainViewModel.allTags.collectAsState()
                TagInputCloud(
                    tags = allTags.filter { it.category == "herb_special" },
                    selected = medicine.specialDecoction.toSet(),
                    categoryColor = "#87CEFA",
                    onToggle = { name ->
                        val list = medicine.specialDecoction.toMutableList()
                        if (list.contains(name)) list.remove(name) else list.add(name)
                        onChange(medicine.copy(specialDecoction = list))
                    },
                    onAddTag = { name ->
                        if (allTags.none { it.category == "herb_special" && it.name == name }) {
                            mainViewModel.saveTag(Tag(name = name, category = "herb_special", color = "#87CEFA", sourceType = "自定义"))
                        }
                        true
                    }
                )
            }

            if (warning != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(warning, fontSize = 12.sp, color = WarningRed)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onInsertBelow) {
                    Icon(Icons.Default.AddCircle, contentDescription = "下方插入", tint = Ochre)
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Close, contentDescription = "删除", tint = WarningRed)
                }
            }
        }
    }
}

@Composable
private fun PatentEditRow(
    item: PrescriptionPatentItem,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold)
                if (item.specification.isNotBlank()) {
                    Text("规格：${item.specification}", fontSize = 13.sp, color = Color.Gray)
                }
                if (item.usage.isNotBlank()) {
                    Text("用法：${item.usage}", fontSize = 13.sp, color = Color.Gray)
                }
                if (item.dosageNote.isNotBlank()) {
                    Text("备注：${item.dosageNote}", fontSize = 13.sp, color = Color.Gray)
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, contentDescription = "删除", tint = WarningRed)
            }
        }
    }
}

@Composable
private fun SmartPasteDialog(
    herbs: List<Herb>,
    onDismiss: () -> Unit,
    onConfirm: (List<ParsedPrescriptionItem>) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var parsed by remember { mutableStateOf<List<ParsedPrescriptionItem>>(emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("智能粘贴处方") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        parsed = PrescriptionParser.parse(it, herbs)
                    },
                    label = { Text("粘贴处方文本") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("支持：桂枝 10g，白芍 15克，炙甘草 6g，大枣 5枚", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                if (parsed.isNotEmpty()) {
                    Text("解析预览（已统一换算为克）", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    parsed.forEach { item ->
                        val confidenceText = when {
                            item.confidence >= 0.95 -> ""
                            item.confidence >= 0.7 -> "（近似匹配）"
                            else -> "（未匹配本草库）"
                        }
                        Text(
                            "${item.matchedHerbName ?: item.name} ${item.dosage}g${confidenceText}",
                            fontSize = 13.sp,
                            color = if (item.confidence >= 0.7) Color.DarkGray else WarningRed
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsed) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = parsed.isNotEmpty()
            ) { Text("确认填充 (${parsed.size}味)") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
