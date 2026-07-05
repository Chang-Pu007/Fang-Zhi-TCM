@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Formula
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/* ========== 分类数据模型 ========== */

@Serializable
data class CategoryItem(
    val name: String,
    val subCategories: List<String> = emptyList()
)

val DEFAULT_CATEGORIES = listOf(
    CategoryItem("全部"),
    CategoryItem("解表剂", listOf("辛温解表", "辛凉解表", "扶正解表")),
    CategoryItem("泻下剂", listOf("寒下", "温下", "润下", "逐水", "攻补兼施")),
    CategoryItem("和解剂", listOf("和解少阳", "调和肝脾", "调和肠胃")),
    CategoryItem("表里双解剂", listOf("解表攻里", "解表清里", "解表温里")),
    CategoryItem("清暑剂", listOf("祛暑解表", "祛暑清热", "祛暑利湿", "清暑益气")),
    CategoryItem("清热剂", listOf("清气分热", "清血分热", "清热解毒", "气血两清", "清脏腑热", "消虚热")),
    CategoryItem("温里剂", listOf("温中祛寒", "回阳救逆", "温经散寒")),
    CategoryItem("补益剂", listOf("补气", "补血", "气血双补", "补阴", "补阳", "补精", "养营")),
    CategoryItem("安神剂", listOf("重镇安神", "养血安神")),
    CategoryItem("开窍剂", listOf("凉开", "温开")),
    CategoryItem("固涩剂", listOf("固表止汗", "敛肺止咳", "涩肠止泻", "涩精止遗", "固崩止带")),
    CategoryItem("理气剂", listOf("行气", "降气")),
    CategoryItem("理血剂", listOf("活血祛瘀", "止血")),
    CategoryItem("治风剂", listOf("疏散外风", "平熄内风")),
    CategoryItem("治燥剂", listOf("轻宣润燥", "滋阴润燥")),
    CategoryItem("治湿剂", listOf("燥湿和胃", "清热法湿", "利水渗湿", "温化水湿", "祛风胜湿")),
    CategoryItem("祛痰剂", listOf("燥湿化痰", "化痰散结", "清热化痰", "润燥化痰", "温化寒痰", "治风化痰")),
    CategoryItem("消导化积剂"),
    CategoryItem("驱虫剂"),
    CategoryItem("涌吐剂"),
    CategoryItem("痛疡剂"),
    CategoryItem("自拟")
)

val DEFAULT_DOSAGE_FORMS = listOf("全部", "汤剂", "丸剂", "散剂", "膏方")

/* ========== SharedPreferences 工具 ========== */

private const val PREFS_LIBRARY_STATE = "library_state_v3"
private const val PREFS_LIBRARY_CATEGORIES = "library_categories_v3"
private const val KEY_CATEGORIES_JSON = "formula_categories_json"
private const val KEY_CATEGORY_ORDER = "formula_category_order"
private const val KEY_CURRENT_CATEGORY = "formula_current_category"
private const val KEY_CURRENT_SUBCATEGORY = "formula_current_subcategory"
private const val KEY_DOSAGE_FORM_FILTER = "formula_dosage_form_filter"
private const val KEY_DOSAGE_FORMS_JSON = "formula_dosage_forms_json"
private const val KEY_DOSAGE_FORM_ORDER = "formula_dosage_form_order"

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

fun getSavedCategories(context: Context): List<CategoryItem> {
    val prefs = context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
    val jsonStr = prefs.getString(KEY_CATEGORIES_JSON, "") ?: ""
    return if (jsonStr.isBlank()) {
        DEFAULT_CATEGORIES
    } else {
        try {
            json.decodeFromString<List<CategoryItem>>(jsonStr)
        } catch (_: Exception) {
            DEFAULT_CATEGORIES
        }
    }
}

fun saveCategories(context: Context, categories: List<CategoryItem>) {
    context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_CATEGORIES_JSON, json.encodeToString(categories))
        .apply()
}

fun getCategoryOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
    val orderStr = prefs.getString(KEY_CATEGORY_ORDER, "") ?: ""
    return if (orderStr.isBlank()) {
        DEFAULT_CATEGORIES.map { it.name }
    } else {
        orderStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}

fun saveCategoryOrder(context: Context, order: List<String>) {
    context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_CATEGORY_ORDER, order.joinToString(","))
        .apply()
}

/* --- 剂型持久化 --- */

fun getSavedDosageForms(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
    val jsonStr = prefs.getString(KEY_DOSAGE_FORMS_JSON, "") ?: ""
    return if (jsonStr.isBlank()) {
        DEFAULT_DOSAGE_FORMS
    } else {
        try {
            json.decodeFromString<List<String>>(jsonStr)
        } catch (_: Exception) {
            DEFAULT_DOSAGE_FORMS
        }
    }
}

fun saveDosageForms(context: Context, forms: List<String>) {
    context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_DOSAGE_FORMS_JSON, json.encodeToString(forms))
        .apply()
}

fun getDosageFormOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
    val orderStr = prefs.getString(KEY_DOSAGE_FORM_ORDER, "") ?: ""
    return if (orderStr.isBlank()) {
        DEFAULT_DOSAGE_FORMS
    } else {
        orderStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}

fun saveDosageFormOrder(context: Context, order: List<String>) {
    context.getSharedPreferences(PREFS_LIBRARY_CATEGORIES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_DOSAGE_FORM_ORDER, order.joinToString(","))
        .apply()
}

/* ========== 主界面 ========== */

@Composable
fun FormulaLibraryScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val formulas by viewModel.allFormulas.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val prefs = remember { context.getSharedPreferences(PREFS_LIBRARY_STATE, Context.MODE_PRIVATE) }

    var query by remember { mutableStateOf("") }

    // 功效分类状态
    var categories by remember { mutableStateOf(getSavedCategories(context)) }
    var categoryOrder by remember { mutableStateOf(getCategoryOrder(context)) }
    var currentCategory by remember { mutableStateOf(prefs.getString(KEY_CURRENT_CATEGORY, "全部") ?: "全部") }
    var currentSubCategory by remember { mutableStateOf(prefs.getString(KEY_CURRENT_SUBCATEGORY, "") ?: "") }

    // 剂型状态
    var dosageForms by remember { mutableStateOf(getSavedDosageForms(context)) }
    var dosageFormOrder by remember { mutableStateOf(getDosageFormOrder(context)) }
    var dosageFormFilter by remember { mutableStateOf(prefs.getString(KEY_DOSAGE_FORM_FILTER, "全部") ?: "全部") }

    // 菜单和对话框状态
    var menuExpanded by remember { mutableStateOf(false) }
    var showCategoryOrderDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showEditCategoryDialog by remember { mutableStateOf(false) }
    var showDosageFormOrderDialog by remember { mutableStateOf(false) }
    var showAddDosageFormDialog by remember { mutableStateOf(false) }
    var showEditDosageFormDialog by remember { mutableStateOf(false) }

    // 持久化筛选状态
    LaunchedEffect(currentCategory, currentSubCategory, dosageFormFilter) {
        prefs.edit().apply {
            putString(KEY_CURRENT_CATEGORY, currentCategory)
            putString(KEY_CURRENT_SUBCATEGORY, currentSubCategory)
            putString(KEY_DOSAGE_FORM_FILTER, dosageFormFilter)
            apply()
        }
    }

    // 持久化分类结构
    LaunchedEffect(categories) { saveCategories(context, categories) }
    LaunchedEffect(categoryOrder) { saveCategoryOrder(context, categoryOrder) }
    LaunchedEffect(dosageForms) { saveDosageForms(context, dosageForms) }
    LaunchedEffect(dosageFormOrder) { saveDosageFormOrder(context, dosageFormOrder) }

    // 按顺序排列
    val orderedCategories = remember(categories, categoryOrder) {
        val ordered = categoryOrder.mapNotNull { name -> categories.find { it.name == name } }
        val remaining = categories.filter { it.name !in categoryOrder }
        ordered + remaining
    }

    val orderedDosageForms = remember(dosageForms, dosageFormOrder) {
        val ordered = dosageFormOrder.filter { it in dosageForms }
        val remaining = dosageForms.filter { it !in dosageFormOrder }
        ordered + remaining
    }

    val currentCategoryItem = remember(currentCategory, orderedCategories) {
        orderedCategories.find { it.name == currentCategory }
    }

    // 筛选逻辑
    var filtered by remember { mutableStateOf(emptyList<Formula>()) }
    LaunchedEffect(formulas, query, currentCategory, currentSubCategory, dosageFormFilter) {
        val result = withContext(Dispatchers.Default) {
            formulas.filter {
                !it.isDeleted &&
                        (query.isBlank() ||
                                it.name.contains(query) ||
                                it.efficacy.contains(query) ||
                                it.source.contains(query)) &&
                        (currentCategory == "全部" || it.category == currentCategory) &&
                        (currentSubCategory.isBlank() || it.subCategory == currentSubCategory) &&
                        (dosageFormFilter == "全部" || it.dosageForm == dosageFormFilter)
            }.sortedWith(compareByDescending<Formula> { it.isMarked }.thenBy { it.name })
        }
        filtered = result
    }

    // 搜索/筛选变化后滚回顶部
    LaunchedEffect(query, currentCategory, currentSubCategory, dosageFormFilter) {
        if (filtered.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    /* ========== 对话框 ========== */

    if (showCategoryOrderDialog) {
        CategoryOrderDialog(
            categories = orderedCategories.map { it.name },
            onDismiss = { showCategoryOrderDialog = false },
            onConfirm = { newOrder ->
                categoryOrder = newOrder.toMutableList()
                showCategoryOrderDialog = false
            }
        )
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name, subs ->
                if (name.isNotBlank() && categories.none { it.name == name }) {
                    val newItem = CategoryItem(name, subs)
                    categories = (categories + newItem).toMutableList()
                    categoryOrder = (categoryOrder + name).toMutableList()
                }
                showAddCategoryDialog = false
            }
        )
    }

    if (showEditCategoryDialog) {
        val item = currentCategoryItem
        if (item != null && item.name != "全部") {
            EditCategoryDialog(
                category = item,
                onDismiss = { showEditCategoryDialog = false },
                onConfirm = { newName, newSubs ->
                    if (newName.isNotBlank()) {
                        val oldName = item.name
                        categories = categories.map {
                            if (it.name == oldName) CategoryItem(newName, newSubs) else it
                        }.toMutableList()
                        categoryOrder = categoryOrder.map { if (it == oldName) newName else it }.toMutableList()
                        if (currentCategory == oldName) currentCategory = newName
                    }
                    showEditCategoryDialog = false
                },
                onDelete = {
                    val name = item.name
                    categories = categories.filter { it.name != name }.toMutableList()
                    categoryOrder = categoryOrder.filter { it != name }.toMutableList()
                    if (currentCategory == name) {
                        currentCategory = "全部"
                        currentSubCategory = ""
                    }
                    showEditCategoryDialog = false
                }
            )
        } else {
            showEditCategoryDialog = false
        }
    }

    if (showDosageFormOrderDialog) {
        DosageFormOrderDialog(
            forms = orderedDosageForms,
            onDismiss = { showDosageFormOrderDialog = false },
            onConfirm = { newOrder ->
                dosageFormOrder = newOrder.toMutableList()
                showDosageFormOrderDialog = false
            }
        )
    }

    if (showAddDosageFormDialog) {
        AddDosageFormDialog(
            onDismiss = { showAddDosageFormDialog = false },
            onConfirm = { name ->
                if (name.isNotBlank() && name !in dosageForms) {
                    dosageForms = (dosageForms + name).toMutableList()
                    dosageFormOrder = (dosageFormOrder + name).toMutableList()
                }
                showAddDosageFormDialog = false
            }
        )
    }

    if (showEditDosageFormDialog) {
        EditDosageFormDialog(
            currentForm = dosageFormFilter,
            allForms = dosageForms,
            onDismiss = { showEditDosageFormDialog = false },
            onConfirm = { oldName, newName ->
                if (newName.isNotBlank() && newName != oldName) {
                    dosageForms = dosageForms.map { if (it == oldName) newName else it }.toMutableList()
                    dosageFormOrder = dosageFormOrder.map { if (it == oldName) newName else it }.toMutableList()
                    if (dosageFormFilter == oldName) dosageFormFilter = newName
                }
                showEditDosageFormDialog = false
            },
            onDelete = { name ->
                dosageForms = dosageForms.filter { it != name }.toMutableList()
                dosageFormOrder = dosageFormOrder.filter { it != name }.toMutableList()
                if (dosageFormFilter == name) dosageFormFilter = "全部"
                showEditDosageFormDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "方剂库",
                onBack = { navController.popBackStack() },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多操作")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("调整功效分类顺序") },
                                onClick = { showCategoryOrderDialog = true; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("添加功效分类") },
                                onClick = { showAddCategoryDialog = true; menuExpanded = false }
                            )
                            if (currentCategory != "全部") {
                                DropdownMenuItem(
                                    text = { Text("编辑当前功效分类") },
                                    onClick = { showEditCategoryDialog = true; menuExpanded = false }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("调整剂型顺序") },
                                onClick = { showDosageFormOrderDialog = true; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("添加新剂型") },
                                onClick = { showAddDosageFormDialog = true; menuExpanded = false }
                            )
                            if (dosageFormFilter != "全部") {
                                DropdownMenuItem(
                                    text = { Text("编辑当前剂型") },
                                    onClick = { showEditDosageFormDialog = true; menuExpanded = false }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("formula_edit/0") },
                containerColor = Ochre
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增方剂", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("搜索方名、功效、出处") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "清空")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 功效分类网格
            item(key = "category_filter") {
                FilterSectionTitle("功效分类")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    orderedCategories.forEach { cat ->
                        CategoryGridButton(
                            text = cat.name,
                            selected = currentCategory == cat.name,
                            onClick = {
                                currentCategory = cat.name
                                currentSubCategory = ""
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 小分类展开
            item(key = "subcategory_filter") {
                val subs = currentCategoryItem?.subCategories ?: emptyList()
                if (subs.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubCategoryButton(
                            text = "全部",
                            selected = currentSubCategory.isBlank(),
                            onClick = { currentSubCategory = "" }
                        )
                        subs.forEach { sub ->
                            SubCategoryButton(
                                text = sub,
                                selected = currentSubCategory == sub,
                                onClick = { currentSubCategory = sub }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // 剂型筛选网格
            item(key = "dosage_form_filter") {
                FilterSectionTitle("剂型筛选")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    orderedDosageForms.forEach { form ->
                        CategoryGridButton(
                            text = form,
                            selected = dosageFormFilter == form,
                            onClick = { dosageFormFilter = form }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 结果统计
            item(key = "count") {
                Text(
                    text = "共 ${filtered.size} 首方剂",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.fillParentMaxSize()) {
                        EmptyState("暂无方剂")
                    }
                }
            } else {
                items(
                    items = filtered,
                    key = { it.formulaId }
                ) { formula ->
                    FormulaListItem(
                        formula = formula,
                        onClick = { navController.navigate("formula_edit/${formula.formulaId}") },
                        onMark = { scope.launch { viewModel.toggleFormulaMark(formula) } }
                    )
                }
            }
        }
    }
}

/* ========== 分类网格按钮 ========== */

@Composable
private fun CategoryGridButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) Ochre else Color.White
    val contentColor = if (selected) Color.White else Color.DarkGray
    val borderColor = if (selected) Ochre else Color.LightGray

    Surface(
        modifier = modifier
            .clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun SubCategoryButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) Ochre.copy(alpha = 0.15f) else Color.White
    val contentColor = if (selected) Ochre else Color.Gray
    val borderColor = if (selected) Ochre else Color.LightGray.copy(alpha = 0.5f)

    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/* ========== 列表项 ========== */

@Composable
private fun FormulaListItem(
    formula: Formula,
    onClick: () -> Unit,
    onMark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formula.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    if (formula.source.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        SuggestionChip(
                            onClick = {},
                            label = { Text(formula.source, fontSize = 12.sp) }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = formula.efficacy,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (formula.dosageForm.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text(formula.dosageForm, fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Ochre.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
            IconButton(onClick = onMark) {
                Icon(
                    imageVector = if (formula.isMarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (formula.isMarked) Ochre else Color.Gray
                )
            }
        }
    }
}

/* ========== 辅助组件 ========== */

@Composable
private fun FilterSectionTitle(text: String) {
    Text(text, fontSize = 12.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(4.dp))
}

/* ========== 功效分类顺序调整对话框 ========== */

@Composable
private fun CategoryOrderDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var order by remember(categories) { mutableStateOf(categories.toMutableList()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("调整功效分类顺序") },
        text = {
            LazyColumn {
                items(order.size) { index ->
                    val name = order[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val newList = order.toMutableList()
                                    val temp = newList[index]
                                    newList[index] = newList[index - 1]
                                    newList[index - 1] = temp
                                    order = newList
                                }
                            },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "上移")
                        }
                        IconButton(
                            onClick = {
                                if (index < order.size - 1) {
                                    val newList = order.toMutableList()
                                    val temp = newList[index]
                                    newList[index] = newList[index + 1]
                                    newList[index + 1] = temp
                                    order = newList
                                }
                            },
                            enabled = index < order.size - 1
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "下移")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(order) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ========== 添加功效分类对话框 ========== */

@Composable
private fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subsText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加新分类") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("分类名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = subsText,
                    onValueChange = { subsText = it },
                    label = { Text("小分类（用逗号分隔，可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val subList = subsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onConfirm(name.trim(), subList)
                }
            ) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ========== 编辑功效分类对话框 ========== */

@Composable
private fun EditCategoryDialog(
    category: CategoryItem,
    onDismiss: () -> Unit,
    onConfirm: (String, List<String>) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(category) { mutableStateOf(category.name) }
    var subsText by remember(category) { mutableStateOf(category.subCategories.joinToString(",")) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑分类") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("分类名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = subsText,
                    onValueChange = { subsText = it },
                    label = { Text("小分类（用逗号分隔）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val subList = subsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onConfirm(name.trim(), subList)
                }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("删除", color = MaterialTheme.colorScheme.error) }
        }
    )
}

/* ========== 剂型顺序调整对话框 ========== */

@Composable
private fun DosageFormOrderDialog(
    forms: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var order by remember(forms) { mutableStateOf(forms.toMutableList()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("调整剂型顺序") },
        text = {
            LazyColumn {
                items(order.size) { index ->
                    val name = order[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val newList = order.toMutableList()
                                    val temp = newList[index]
                                    newList[index] = newList[index - 1]
                                    newList[index - 1] = temp
                                    order = newList
                                }
                            },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "上移")
                        }
                        IconButton(
                            onClick = {
                                if (index < order.size - 1) {
                                    val newList = order.toMutableList()
                                    val temp = newList[index]
                                    newList[index] = newList[index + 1]
                                    newList[index + 1] = temp
                                    order = newList
                                }
                            },
                            enabled = index < order.size - 1
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "下移")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(order) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ========== 添加剂型对话框 ========== */

@Composable
private fun AddDosageFormDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加新剂型") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("剂型名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim()) }) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ========== 编辑剂型对话框 ========== */

@Composable
private fun EditDosageFormDialog(
    currentForm: String,
    allForms: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var selectedForm by remember { mutableStateOf(currentForm) }
    var editName by remember { mutableStateOf(currentForm) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑剂型") },
        text = {
            Column {
                Text("选择要编辑的剂型", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allForms.forEach { form ->
                        if (form == "全部") return@forEach
                        CategoryGridButton(
                            text = form,
                            selected = selectedForm == form,
                            onClick = {
                                selectedForm = form
                                editName = form
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("剂型名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedForm, editName.trim()) }) { Text("保存") }
        },
        dismissButton = {
            TextButton(
                onClick = { onDelete(selectedForm) },
                enabled = selectedForm != "全部"
            ) {
                Text("删除", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
