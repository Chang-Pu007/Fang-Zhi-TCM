@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Drug
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.CategorySelector
import com.tcm.casebook.ui.component.ChoiceChip
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

@Composable
fun DrugLibraryScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val drugs by viewModel.allDrugs.collectAsState()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val statePrefs = context.getSharedPreferences("library_state", Context.MODE_PRIVATE)

    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf(statePrefs.getString("drug_category", "") ?: "") }
    var propertyFilter by remember { mutableStateOf(statePrefs.getString("drug_property", "") ?: "") }
    var flavorFilter by remember { mutableStateOf(statePrefs.getString("drug_flavor", "") ?: "") }
    var sortMode by remember { mutableStateOf(DrugSortMode.valueOf(statePrefs.getString("drug_sort", "NAME") ?: "NAME")) }
    var groupByCategory by remember { mutableStateOf(statePrefs.getBoolean("drug_group", true)) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showOrderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(categoryFilter, propertyFilter, flavorFilter, sortMode, groupByCategory) {
        statePrefs.edit()
            .putString("drug_category", categoryFilter)
            .putString("drug_property", propertyFilter)
            .putString("drug_flavor", flavorFilter)
            .putString("drug_sort", sortMode.name)
            .putBoolean("drug_group", groupByCategory)
            .apply()
    }

    val customCategories = remember { getCustomDrugCategories(context) }
    val savedOrder = remember { getDrugCategoryOrder(context) }

    val categories = remember(drugs, customCategories, savedOrder) {
        val allCats = (drugs.map { it.category }.filter { it.isNotBlank() }.distinct() + customCategories).distinct()
        val orderMap = savedOrder.withIndex().associate { it.value to it.index }
        allCats.sortedBy { orderMap[it] ?: Int.MAX_VALUE }
    }
    val properties = remember(drugs) {
        drugs.map { it.property }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val flavors = remember(drugs) {
        drugs.map { it.flavor }
            .filter { it.isNotBlank() }
            .flatMap { it.split(",", "、", " ") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    var filtered by remember { mutableStateOf(emptyList<Drug>()) }
    LaunchedEffect(drugs, query, categoryFilter, propertyFilter, flavorFilter, sortMode) {
        val result = withContext(Dispatchers.Default) {
            drugs.filter {
                !it.isDeleted &&
                        (query.isBlank() || it.name.contains(query) || it.efficacy.contains(query) || it.category.contains(query)) &&
                        (categoryFilter.isBlank() || it.category == categoryFilter) &&
                        (propertyFilter.isBlank() || it.property == propertyFilter) &&
                        (flavorFilter.isBlank() || it.flavor.split(",", "、", " ").map { s -> s.trim() }.any { f -> f == flavorFilter })
            }.let { list ->
                when (sortMode) {
                    DrugSortMode.NAME -> list.sortedBy { it.name }
                    DrugSortMode.CATEGORY -> list.sortedBy { (savedOrder.indexOf(it.category).takeIf { i -> i >= 0 } ?: Int.MAX_VALUE).toString() + it.name }
                    DrugSortMode.PROPERTY -> list.sortedBy { it.property + it.name }
                    DrugSortMode.MARKED -> list.sortedByDescending { it.isMarked }
                }
            }
        }
        filtered = result
    }

    LaunchedEffect(query, categoryFilter, propertyFilter, flavorFilter, sortMode, groupByCategory) {
        if (filtered.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    val categoryOrderMap = remember(savedOrder) {
        savedOrder.withIndex().associate { it.value to it.index }
    }
    // 当未选择具体分类时，强制平铺显示，避免"全部"状态下仍按分组展示
    val effectiveGroupByCategory by remember(categoryFilter, groupByCategory) {
        derivedStateOf { if (categoryFilter.isBlank()) false else groupByCategory }
    }
    val grouped = remember(filtered, effectiveGroupByCategory, categoryOrderMap) {
        if (effectiveGroupByCategory) {
            filtered.groupBy { it.category }
                .toSortedMap(compareBy { categoryOrderMap[it] ?: Int.MAX_VALUE })
        } else {
            mapOf("" to filtered)
        }
    }

    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = "本草库",
                onBack = { navController.popBackStack() },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.Sort, contentDescription = "排序与排列")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            Text(
                                "排序",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            DropdownMenuItem(
                                text = { Text("按名称") },
                                leadingIcon = {
                                    if (sortMode == DrugSortMode.NAME) Icon(Icons.Default.Check, contentDescription = null)
                                },
                                onClick = { sortMode = DrugSortMode.NAME; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("按药性") },
                                leadingIcon = {
                                    if (sortMode == DrugSortMode.PROPERTY) Icon(Icons.Default.Check, contentDescription = null)
                                },
                                onClick = { sortMode = DrugSortMode.PROPERTY; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("收藏优先") },
                                leadingIcon = {
                                    if (sortMode == DrugSortMode.MARKED) Icon(Icons.Default.Check, contentDescription = null)
                                },
                                onClick = { sortMode = DrugSortMode.MARKED; menuExpanded = false }
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("按功效分组") },
                                trailingIcon = {
                                    if (groupByCategory) Icon(Icons.Default.Check, contentDescription = null)
                                },
                                onClick = { groupByCategory = !groupByCategory; menuExpanded = false }
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("调整分类顺序") },
                                onClick = { showOrderDialog = true; menuExpanded = false }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("drug_detail/0") },
                containerColor = Ochre
            ) { Icon(Icons.Default.Add, contentDescription = "新增中药", tint = Color.White) }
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
                    label = { Text("搜索药名、功效、分类") },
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

            item(key = "filters") {
                Column {
                    if (categories.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("功效分类", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                            TextButton(onClick = { showOrderDialog = true }) {
                                Text("调整顺序", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        CategorySelector(
                            categories = categories,
                            selected = categoryFilter,
                            onSelect = {
                                if (it.isBlank()) {
                                    categoryFilter = ""
                                    groupByCategory = false
                                } else {
                                    categoryFilter = if (categoryFilter == it) "" else it
                                    groupByCategory = true
                                }
                            },
                            onAddCategory = { newCat ->
                                val updated = (customCategories + newCat).distinct().sorted()
                                saveCustomDrugCategories(context, updated)
                            },
                            showAllOption = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // 性味归经分类筛选已取消（按需求）
                    // 仅保留功效分类

                    if (categoryFilter.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                categoryFilter = ""
                                propertyFilter = ""
                                flavorFilter = ""
                            }) { Text("清除筛选") }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.fillParentMaxSize()) {
                        EmptyState("暂无中药")
                    }
                }
            } else {
                grouped.forEach { (category, items) ->
                    if (effectiveGroupByCategory && category.isNotBlank()) {
                        val expanded = expandedMap.getOrPut(category) { true }
                        item(key = "header_$category") {
                            CategoryHeader(
                                category = category,
                                count = items.size,
                                expanded = expanded,
                                onClick = { expandedMap[category] = !expanded }
                            )
                        }
                        if (expanded) {
                            items(
                                items = items,
                                key = { it.drugId }
                            ) { drug ->
                                DrugListItem(
                                    drug = drug,
                                    onClick = { navController.navigate("drug_detail/${drug.drugId}") },
                                    onMark = { scope.launch { viewModel.repo.setDrugMarked(drug.drugId, !drug.isMarked) } }
                                )
                            }
                        }
                    } else {
                        items(
                            items = items,
                            key = { it.drugId }
                        ) { drug ->
                            DrugListItem(
                                drug = drug,
                                onClick = { navController.navigate("drug_detail/${drug.drugId}") },
                                onMark = { scope.launch { viewModel.repo.setDrugMarked(drug.drugId, !drug.isMarked) } }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showOrderDialog) {
        CategoryOrderDialog(
            categories = categories,
            onDismiss = { showOrderDialog = false },
            onReorder = { newOrder ->
                saveDrugCategoryOrder(context, newOrder)
                showOrderDialog = false
            }
        )
    }
}

@Composable
private fun FilterSectionTitle(text: String) {
    Text(text, fontSize = 12.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun CategoryHeader(
    category: String,
    count: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Ochre.copy(alpha = 0.12f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$category 组",
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 16.sp,
                color = Ochre,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$count 味",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "折叠" else "展开",
                tint = Ochre
            )
        }
    }
}

@Composable
private fun DrugListItem(drug: Drug, onClick: () -> Unit, onMark: () -> Unit) {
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
                    Text(drug.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 17.sp)
                    if (drug.property.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        SuggestionChip(onClick = {}, label = { Text(drug.property, fontSize = 12.sp) })
                    }
                    if (drug.flavor.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        SuggestionChip(onClick = {}, label = { Text(drug.flavor, fontSize = 12.sp) })
                    }
                    if (drug.toxicity.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text(drug.toxicity, fontSize = 12.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = WarningRed.copy(alpha = 0.12f),
                                labelColor = WarningRed
                            ),
                            border = BorderStroke(0.dp, Color.Transparent)
                        )
                    }
                }
                Text(
                    drug.efficacy,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onMark) {
                Icon(
                    if (drug.isMarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (drug.isMarked) Ochre else Color.Gray
                )
            }
        }
    }
}

private enum class DrugSortMode { NAME, CATEGORY, PROPERTY, MARKED }

private fun getCustomDrugCategories(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("drug_custom_categories", "[]") ?: "[]"
    return try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
}

private fun saveCustomDrugCategories(context: Context, categories: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("drug_custom_categories", JSONArray(categories).toString()).apply()
}

private val DEFAULT_DRUG_CATEGORIES = listOf(
    "发散风寒药", "发散风热药",
    "清热泻火药", "清热燥湿药", "清热解毒药", "清热凉血药", "清虚热药",
    "攻下药", "润下药", "峻下逐水药",
    "祛风寒湿药", "祛风湿热药", "祛风湿强筋骨药",
    "化湿药", "利水消肿药", "利尿通淋药", "利湿退黄药",
    "温里药", "理气药",
    "活血止痛药", "活血调经药", "活血疗伤药", "破血消癥药",
    "敛肺涩肠药", "固精缩尿止带药", "固表止汗药",
    "重镇安神药", "养心安神药", "平抑肝阳药", "息风止痉药", "开窍药",
    "补气药", "补阳药", "补血药", "补阴药",
    "驱虫药", "消食药", "涌吐药及外用药",
    "凉血止血药", "化瘀止血药", "收敛止血药", "温经止血药",
    "温化寒痰药", "清化热痰药", "止咳平喘药"
)

private fun getDrugCategoryOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("drug_category_order", "[]") ?: "[]"
    val saved = try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
    return saved.ifEmpty { DEFAULT_DRUG_CATEGORIES }
}

private fun saveDrugCategoryOrder(context: Context, order: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("drug_category_order", JSONArray(order).toString()).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryOrderDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onReorder: (List<String>) -> Unit
) {
    var localOrder by remember { mutableStateOf(categories) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("调整分类顺序") },
        text = {
            LazyColumn {
                items(localOrder, key = { it }) { cat ->
                    ListItem(
                        headlineContent = { Text(cat) },
                        trailingContent = {
                            Row {
                                IconButton(
                                    onClick = {
                                        val idx = localOrder.indexOf(cat)
                                        if (idx > 0) localOrder = localOrder.toMutableList().apply { removeAt(idx); add(idx - 1, cat) }
                                    },
                                    enabled = localOrder.indexOf(cat) > 0
                                ) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "上移") }
                                IconButton(
                                    onClick = {
                                        val idx = localOrder.indexOf(cat)
                                        if (idx < localOrder.size - 1) localOrder = localOrder.toMutableList().apply { removeAt(idx); add(idx + 1, cat) }
                                    },
                                    enabled = localOrder.indexOf(cat) < localOrder.size - 1
                                ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "下移") }
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onReorder(localOrder) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
