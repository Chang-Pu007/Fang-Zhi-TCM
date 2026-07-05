@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import com.tcm.casebook.data.entity.Formula
import com.tcm.casebook.data.model.FormulaMedicine
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.launch

@Composable
fun FormulaEditScreen(navController: NavController, formulaId: Long, viewModel: MainViewModel = viewModel()) {
    val formulas by viewModel.allFormulas.collectAsState()
    val herbs by viewModel.allHerbs.collectAsState()
    val drugs by viewModel.allDrugs.collectAsState()
    val existing = remember(formulas) { formulas.find { it.formulaId == formulaId } }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var subCategory by remember { mutableStateOf(existing?.subCategory ?: "") }
    var dosageForm by remember { mutableStateOf(existing?.dosageForm ?: "") }
    var source by remember { mutableStateOf(existing?.source ?: "") }
    var formulaSong by remember { mutableStateOf(existing?.formulaSong ?: "") }
    var originalComposition by remember { mutableStateOf(existing?.originalComposition ?: "") }
    var dosagePerTime by remember { mutableStateOf(existing?.dosagePerTime ?: "") }
    var efficacy by remember { mutableStateOf(existing?.efficacy ?: "") }
    var indication by remember { mutableStateOf(existing?.indication ?: "") }
    var differentiationPoints by remember { mutableStateOf(existing?.differentiationPoints ?: "") }
    var composition by remember { mutableStateOf(JsonUtil.fromJson(existing?.composition ?: "", emptyList<FormulaMedicine>())) }

    // 分类选择状态
    var categoryExpanded by remember { mutableStateOf(false) }
    var subCategoryExpanded by remember { mutableStateOf(false) }
    val categoryItem = remember(category) { DEFAULT_CATEGORIES.find { it.name == category } }
    val availableSubCategories = categoryItem?.subCategories ?: emptyList()

    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            category = it.category
            subCategory = it.subCategory
            dosageForm = it.dosageForm
            source = it.source
            formulaSong = it.formulaSong
            originalComposition = it.originalComposition
            dosagePerTime = it.dosagePerTime
            efficacy = it.efficacy
            indication = it.indication
            differentiationPoints = it.differentiationPoints
            composition = JsonUtil.fromJson(it.composition, emptyList<FormulaMedicine>())
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (formulaId == 0L) "新增方剂" else "编辑方剂", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledTextField(value = name, onValueChange = { name = it }, label = "方名 *")
            Spacer(modifier = Modifier.height(8.dp))

            // 功效大分类选择
            Text("功效分类", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("选择大分类") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    DEFAULT_CATEGORIES.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                category = cat.name
                                subCategory = ""
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // 功效小分类选择
            if (availableSubCategories.isNotEmpty()) {
                Text("${category} - 小分类", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = subCategoryExpanded,
                    onExpandedChange = { subCategoryExpanded = !subCategoryExpanded }
                ) {
                    OutlinedTextField(
                        value = subCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("选择小分类") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategoryExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = subCategoryExpanded,
                        onDismissRequest = { subCategoryExpanded = false }
                    ) {
                        availableSubCategories.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub) },
                                onClick = {
                                    subCategory = sub
                                    subCategoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text("剂型")
            ToggleButtonGroup(listOf("汤剂", "丸剂", "散剂", "膏方"), dosageForm) { dosageForm = it }
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = source, onValueChange = { source = it }, label = "出处")
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = formulaSong, onValueChange = { formulaSong = it }, label = "方歌", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = originalComposition, onValueChange = { originalComposition = it }, label = "原组成", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = dosagePerTime, onValueChange = { dosagePerTime = it }, label = "每次服用量（丸散剂）")
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = efficacy, onValueChange = { efficacy = it }, label = "功效", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = indication, onValueChange = { indication = it }, label = "主治", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = differentiationPoints, onValueChange = { differentiationPoints = it }, label = "辩证要点", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            SectionTitle("药物组成")
            composition.forEachIndexed { index, med ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    OutlinedTextField(value = med.name, onValueChange = { v -> composition = composition.toMutableList().apply { set(index, med.copy(name = v)) } }, label = { Text("药名") }, modifier = Modifier.weight(2f))
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = if (med.dosage > 0) med.dosage.toString() else "",
                        onValueChange = { v -> composition = composition.toMutableList().apply { set(index, med.copy(dosage = v.toFloatOrNull() ?: 0f)) } },
                        label = { Text("g") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = { composition = composition.toMutableList().apply { removeAt(index) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = com.tcm.casebook.ui.theme.WarningRed)
                    }
                }
            }
            Button(onClick = { composition = composition + FormulaMedicine() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Ochre)) { Text("添加药物") }
            if (composition.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("点击药名跳转详情", fontSize = 12.sp, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState())) {
                    composition.forEach { med ->
                        val targetHerb = remember(med.name, herbs) { herbs.find { it.name == med.name } }
                        val targetDrug = remember(med.name, drugs) { drugs.find { it.name == med.name } }
                        TextButton(
                            onClick = {
                                when {
                                    targetHerb != null -> navController.navigate("herb_edit/${targetHerb.herbId}")
                                    targetDrug != null -> navController.navigate("drug_detail/${targetDrug.drugId}")
                                    else -> { /* no match */ }
                                }
                            },
                            enabled = targetHerb != null || targetDrug != null
                        ) { Text(med.name) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val formula = Formula(
                        formulaId = existing?.formulaId ?: 0,
                        name = name,
                        category = category,
                        subCategory = subCategory,
                        dosageForm = dosageForm,
                        source = source,
                        formulaSong = formulaSong,
                        originalComposition = originalComposition,
                        dosagePerTime = dosagePerTime,
                        efficacy = efficacy,
                        indication = indication,
                        differentiationPoints = differentiationPoints,
                        composition = JsonUtil.toJson(composition),
                        analysis = existing?.analysis ?: "",
                        sourceType = if (existing?.sourceType == "自定义" || formulaId == 0L) "自定义" else "预置",
                        presetId = if (formulaId != 0L && existing?.sourceType == "预置") existing.formulaId else existing?.presetId,
                        updatedAt = System.currentTimeMillis()
                    )
                    scope.launch {
                        if (formulaId != 0L && existing?.sourceType == "预置") {
                            viewModel.repo.softDeleteFormula(existing.formulaId)
                            viewModel.repo.saveFormula(formula.copy(formulaId = 0, sourceType = "自定义", presetId = existing.formulaId))
                        } else {
                            viewModel.repo.saveFormula(formula)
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
