@file:OptIn(ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Drug
import com.tcm.casebook.data.entity.Herb
import com.tcm.casebook.data.entity.HerbalClassic
import com.tcm.casebook.data.entity.Formula
import com.tcm.casebook.data.entity.PatentMedicine
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.ChoiceChip
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.component.SwipeableItem
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun KnowledgeWorkshopScreen(
    navController: NavController,
    initialTab: String = "",
    viewModel: MainViewModel = viewModel()
) {
    val tabs = listOf("中药库", "本草库", "方剂库", "中成药库", "典籍管理", "术语对照")
    val tabIndexMap = mapOf("herb" to 0, "drug" to 1, "formula" to 2, "patent" to 3, "book" to 4, "term" to 5)
    var selectedTab by remember { mutableIntStateOf(tabIndexMap[initialTab] ?: 0) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("") }
    val navBarHeight = LocalNavBarHeight.current
    val termDictionary by viewModel.termDictionary.collectAsState(initial = emptyList())

    var showTermEditDialog by remember { mutableStateOf(false) }
    var editingTerm by remember { mutableStateOf<com.tcm.casebook.data.entity.TermDictionary?>(null) }

    val herbs by viewModel.allHerbs.collectAsState()
    val drugs by viewModel.allDrugs.collectAsState()
    val herbalClassics by viewModel.allHerbalClassics.collectAsState()
    val formulas by viewModel.allFormulas.collectAsState()
    val patentMedicines by viewModel.allPatentMedicines.collectAsState()
    val books by viewModel.allBooks.collectAsState()

    val filteredHerbs = herbs.filter { !it.isDeleted && it.name.contains(query) && (filter.isBlank() || it.meridian.contains(filter)) }
    val filteredDrugs = drugs.filter { !it.isDeleted && it.name.contains(query) && (filter.isBlank() || it.category == filter) }
    val filteredHerbalClassics = herbalClassics.filter { !it.isDeleted && it.name.contains(query) && (filter.isBlank() || it.category == filter || it.meridian.contains(filter)) }
    val filteredFormulas = formulas.filter { !it.isDeleted && it.name.contains(query) && (filter.isBlank() || it.source == filter) }
    val filteredPatents = patentMedicines.filter { !it.isDeleted && it.name.contains(query) && (filter.isBlank() || it.category == filter) }

    val herbFilters = remember(herbs) {
        herbs.filter { !it.isDeleted }.map { it.meridian }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val drugFilters = remember(drugs) {
        drugs.filter { !it.isDeleted }.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val formulaFilters = remember(formulas) {
        formulas.filter { !it.isDeleted }.map { it.source }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val patentFilters = remember(patentMedicines) {
        patentMedicines.filter { !it.isDeleted }.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "知识库工坊",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { /* TODO import/export */ }) {
                        Icon(Icons.Default.Share, contentDescription = "导入导出")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> navController.navigate("herb_edit/0")
                        1 -> navController.navigate("drug_detail/0")
                        2 -> navController.navigate("formula_edit/0")
                        3 -> navController.navigate("patent_medicine_edit/0")
                        5 -> showTermEditDialog = true
                    }
                },
                containerColor = Ochre,
                modifier = Modifier.padding(bottom = navBarHeight + 24.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "新增", tint = Color.White) }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TabCard(tabs[0], herbs.count { !it.isDeleted }, herbs.count { it.sourceType == "自定义" && !it.isDeleted }, Color(0xFF2E8B57), selectedTab == 0) { selectedTab = 0 }
                TabCard(tabs[1], drugs.count { !it.isDeleted }, drugs.count { it.sourceType == "自定义" && !it.isDeleted }, Color(0xFF6B8E23), selectedTab == 1) { selectedTab = 1 }
                TabCard(tabs[2], formulas.count { !it.isDeleted }, formulas.count { it.sourceType == "自定义" && !it.isDeleted }, Ochre, selectedTab == 2) { selectedTab = 2 }
                TabCard(tabs[3], patentMedicines.count { !it.isDeleted }, patentMedicines.count { it.sourceType == "自定义" && !it.isDeleted }, Color(0xFF5C5C5C), selectedTab == 3) { selectedTab = 3 }
                TabCard(tabs[4], books.count { !it.isDeleted }, books.count { it.sourceType == "自定义" && !it.isDeleted }, Color(0xFF556B2F), selectedTab == 4) { selectedTab = 4 }
                TabCard(tabs[5], termDictionary.count { !it.isDeleted }, termDictionary.count { it.sourceType == "自定义" && !it.isDeleted }, Color(0xFFB87333), selectedTab == 5) { selectedTab = 5 }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("输入名称、功效或关键词") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            val filters = when (selectedTab) {
                0 -> herbFilters
                1 -> drugFilters
                2 -> formulaFilters
                3 -> patentFilters
                else -> emptyList()
            }
            if (filters.isNotEmpty()) {
                val filterScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(filterScrollState)
                ) {
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        filters.forEach { f ->
                            ChoiceChip(text = f, selected = filter == f, onClick = { filter = if (filter == f) "" else f })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            when (selectedTab) {
                0 -> Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredHerbs, key = { it.herbId }) { herb ->
                            HerbItem(herb, navController, viewModel)
                        }
                    }
                }
                1 -> Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredDrugs, key = { it.drugId }) { drug ->
                            DrugItem(drug, navController, viewModel)
                        }
                    }
                }
                2 -> Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedButton(
                        onClick = { navController.navigate("formula_edit/0") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ochre)
                    ) { Text("+ 添加方剂") }
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp),
                        modifier = Modifier.fillMaxSize().weight(1f)
                    ) {
                        items(filteredFormulas, key = { it.formulaId }) { formula ->
                            FormulaItem(formula, navController, viewModel)
                        }
                    }
                }
                3 -> Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp)
                    ) {
                        items(filteredPatents, key = { it.medicineId }) { pm ->
                            PatentMedicineItem(pm, navController, viewModel)
                        }
                    }
                    OutlinedButton(
                        onClick = { navController.navigate("patent_medicines") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) { Text("进入中成药库") }
                }
                4 -> Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp)
                    ) {
                        items(books.filter { !it.isDeleted }, key = { it.bookId }) { book ->
                            BookKnowledgeItem(book, navController)
                        }
                    }
                    OutlinedButton(
                        onClick = { navController.navigate("ebook_shelf") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) { Text("进入典籍阅览室") }
                }
                5 -> Column(modifier = Modifier.fillMaxSize()) {
                    val filteredTerms = termDictionary.filter { !it.isDeleted }
                        .filter { it.colloquial.contains(query) || it.standard.contains(query) || it.category.contains(query) }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = navBarHeight + 8.dp)
                    ) {
                        items(filteredTerms, key = { it.termId }) { term ->
                            TermDictionaryItem(
                                term = term,
                                onEdit = {
                                    editingTerm = it
                                    showTermEditDialog = true
                                },
                                onDelete = { viewModel.deleteTermDictionary(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTermEditDialog) {
        TermDictionaryEditDialog(
            term = editingTerm,
            onDismiss = {
                showTermEditDialog = false
                editingTerm = null
            },
            onSave = { term ->
                viewModel.saveTermDictionary(term)
                showTermEditDialog = false
                editingTerm = null
            }
        )
    }
}

@Composable
fun TabCard(title: String, preset: Int, custom: Int, color: Color, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(78.dp)
            .height(110.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color),
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, Color.Black) else null
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 13.sp)
            Text("预置 $preset", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            Text("自定义 $custom", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}

@Composable
fun DrugItem(drug: Drug, navController: NavController, viewModel: MainViewModel) {
    val scope = rememberCoroutineScope()
    SwipeableItem(
        onEdit = { navController.navigate("drug_detail/${drug.drugId}") },
        onDelete = { scope.launch { viewModel.repo.softDeleteDrug(drug.drugId) } },
        onMark = { scope.launch { viewModel.repo.setDrugMarked(drug.drugId, !drug.isMarked) } },
        isMarked = drug.isMarked
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().clickable { navController.navigate("drug_detail/${drug.drugId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (drug.sourceType == "自定义") Ochre else Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${drug.name}  ${drug.property}  ${drug.flavor}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text(drug.efficacy, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}

@Composable
fun HerbalClassicItem(herb: com.tcm.casebook.data.entity.HerbalClassic, navController: NavController, viewModel: MainViewModel) {
    val scope = rememberCoroutineScope()
    SwipeableItem(
        onEdit = { navController.navigate("herb_edit/${herb.classicId}") },
        onDelete = { scope.launch { viewModel.repo.softDeleteHerbalClassic(herb.classicId) } },
        onMark = { scope.launch { viewModel.repo.setHerbalClassicMarked(herb.classicId, !herb.isMarked) } },
        isMarked = herb.isMarked
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().clickable { navController.navigate("herb_edit/${herb.classicId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (herb.sourceType == "自定义") Ochre else Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${herb.name}  ${herb.property}  ${herb.flavor}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text("${herb.meridian}  ${herb.dosageMin.toInt()}-${herb.dosageMax.toInt()}g", fontSize = 14.sp)
                    Text(herb.efficacy, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}

@Composable
fun HerbItem(herb: Herb, navController: NavController, viewModel: MainViewModel) {
    SwipeableItem(
        onEdit = { navController.navigate("herb_edit/${herb.herbId}") },
        onDelete = { viewModel.deleteHerbToRecycleBin(herb) },
        onMark = { viewModel.toggleHerbMark(herb) },
        isMarked = herb.isMarked
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("herb_edit/${herb.herbId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (herb.sourceType == "自定义") Ochre else Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${herb.name}  ${herb.property}  ${herb.flavor}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text("${herb.meridian}  ${herb.dosageMin.toInt()}-${herb.dosageMax.toInt()}g", fontSize = 14.sp)
                    Text(herb.efficacy, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}

@Composable
fun FormulaItem(formula: Formula, navController: NavController, viewModel: MainViewModel) {
    SwipeableItem(
        onEdit = { navController.navigate("formula_edit/${formula.formulaId}") },
        onDelete = { viewModel.deleteFormulaToRecycleBin(formula) },
        onMark = { viewModel.toggleFormulaMark(formula) },
        isMarked = formula.isMarked
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("formula_edit/${formula.formulaId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (formula.sourceType == "自定义") Ochre else Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(formula.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text(formula.efficacy, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}

@Composable
fun PatentMedicineItem(pm: PatentMedicine, navController: NavController, viewModel: MainViewModel) {
    SwipeableItem(
        onEdit = { navController.navigate("patent_medicine_edit/${pm.medicineId}") },
        onDelete = { viewModel.deletePatentMedicineToRecycleBin(pm) },
        onMark = { viewModel.togglePatentMedicineMark(pm) },
        isMarked = pm.isMarked
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("patent_medicine_edit/${pm.medicineId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (pm.sourceType == "自定义") Ochre else Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(pm.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text("[${pm.category}] ${pm.specification}", fontSize = 14.sp, color = Color.Gray)
                    Text(pm.indication, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}

@Composable
fun BookKnowledgeItem(book: com.tcm.casebook.data.entity.MedicalBook, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { navController.navigate("ebook_shelf") },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(book.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                Text("${book.dynasty} · ${book.author}  [${book.category}]", fontSize = 14.sp, color = Color.Gray)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermDictionaryItem(
    term: com.tcm.casebook.data.entity.TermDictionary,
    onEdit: (com.tcm.casebook.data.entity.TermDictionary) -> Unit,
    onDelete: (com.tcm.casebook.data.entity.TermDictionary) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onEdit(term) },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${term.colloquial} → ${term.standard}",
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text("分类：${term.category}  来源：${term.sourceType}", fontSize = 13.sp, color = Color.Gray)
            }
            IconButton(onClick = { onDelete(term) }) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color(0xFFB71C1C))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermDictionaryEditDialog(
    term: com.tcm.casebook.data.entity.TermDictionary?,
    onDismiss: () -> Unit,
    onSave: (com.tcm.casebook.data.entity.TermDictionary) -> Unit
) {
    var colloquial by remember { mutableStateOf(term?.colloquial ?: "") }
    var standard by remember { mutableStateOf(term?.standard ?: "") }
    var category by remember { mutableStateOf(term?.category ?: "other") }
    val categories = listOf(
        "chief_complaint" to "主诉",
        "inspection" to "望诊",
        "syndrome" to "辨证",
        "prescription" to "处方",
        "other" to "其他"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (term == null) "新增术语对照" else "编辑术语对照") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = colloquial,
                    onValueChange = { colloquial = it },
                    label = { Text("口语化表达") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = standard,
                    onValueChange = { standard = it },
                    label = { Text("规范用语") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("分类", fontSize = 14.sp, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (term ?: com.tcm.casebook.data.entity.TermDictionary()).copy(
                            colloquial = colloquial.trim(),
                            standard = standard.trim(),
                            category = category,
                            sourceType = "自定义"
                        )
                    )
                },
                enabled = colloquial.isNotBlank() && standard.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
