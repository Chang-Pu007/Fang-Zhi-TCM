@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.background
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
import com.tcm.casebook.data.entity.Herb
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

enum class HerbSortMode { NAME, PROPERTY, MARKED, CATEGORY }

@Composable
fun HerbLibraryScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val herbs by viewModel.allHerbs.collectAsState()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val statePrefs = context.getSharedPreferences("library_state", Context.MODE_PRIVATE)

    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf(statePrefs.getString("herb_category", "") ?: "") }
    var propertyFilter by remember { mutableStateOf(statePrefs.getString("herb_property", "") ?: "") }
    var flavorFilter by remember { mutableStateOf(statePrefs.getString("herb_flavor", "") ?: "") }
    var sortMode by remember { mutableStateOf(HerbSortMode.valueOf(statePrefs.getString("herb_sort", "NAME") ?: "NAME")) }
    var groupByCategory by remember { mutableStateOf(statePrefs.getBoolean("herb_group", true)) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showOrderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(categoryFilter, propertyFilter, flavorFilter, sortMode, groupByCategory) {
        statePrefs.edit()
            .putString("herb_category", categoryFilter)
            .putString("herb_property", propertyFilter)
            .putString("herb_flavor", flavorFilter)
            .putString("herb_sort", sortMode.name)
            .putBoolean("herb_group", groupByCategory)
            .apply()
    }

    val customCategories = remember { getCustomHerbCategories(context) }
    val savedOrder = remember { getHerbCategoryOrder(context) }

    val categories = remember(herbs, customCategories, savedOrder) {
        // 以默认分类顺序为基础，合并 herbs 表中实际存在的分类和自定义分类
        val allCats = (DEFAULT_HERB_CATEGORIES + herbs.map { it.category }.filter { it.isNotBlank() }.distinct() + customCategories).distinct()
        val orderMap = savedOrder.withIndex().associate { it.value to it.index }
        allCats.sortedBy { orderMap[it] ?: Int.MAX_VALUE }
    }
    val properties = remember(herbs) {
        herbs.map { it.property }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val flavors = remember(herbs) {
        herbs.map { it.flavor }
            .filter { it.isNotBlank() }
            .flatMap { it.split(",", "、", " ") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    var filtered by remember { mutableStateOf(emptyList<Herb>()) }
    LaunchedEffect(herbs, query, categoryFilter, propertyFilter, flavorFilter, sortMode) {
        val result = withContext(Dispatchers.Default) {
            herbs.filter {
                !it.isDeleted &&
                        (query.isBlank() || it.name.contains(query) || it.efficacy.contains(query) || it.category.contains(query)) &&
                        (categoryFilter.isBlank() || it.category == categoryFilter) &&
                        (propertyFilter.isBlank() || it.property == propertyFilter) &&
                        (flavorFilter.isBlank() || it.flavor.split(",", "、", " ").map { s -> s.trim() }.any { f -> f == flavorFilter })
            }.let { list ->
                when (sortMode) {
                    HerbSortMode.NAME -> list.sortedBy { it.name }
                    HerbSortMode.CATEGORY -> list.sortedBy { (savedOrder.indexOf(it.category).takeIf { i -> i >= 0 } ?: Int.MAX_VALUE).toString() + it.name }
                    HerbSortMode.PROPERTY -> list.sortedBy { it.property + it.name }
                    HerbSortMode.MARKED -> list.sortedByDescending { it.isMarked }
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
        topBar = {
            AppTopBar(
                title = "中药饮片库",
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
                            Text("排序", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp, color = Color.Gray)
                            DropdownMenuItem(
                                text = { Text("按名称") },
                                leadingIcon = { if (sortMode == HerbSortMode.NAME) Icon(Icons.Default.Check, contentDescription = null) },
                                onClick = { sortMode = HerbSortMode.NAME; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("按药性") },
                                leadingIcon = { if (sortMode == HerbSortMode.PROPERTY) Icon(Icons.Default.Check, contentDescription = null) },
                                onClick = { sortMode = HerbSortMode.PROPERTY; menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("收藏优先") },
                                leadingIcon = { if (sortMode == HerbSortMode.MARKED) Icon(Icons.Default.Check, contentDescription = null) },
                                onClick = { sortMode = HerbSortMode.MARKED; menuExpanded = false }
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("按功效分组") },
                                trailingIcon = { if (groupByCategory) Icon(Icons.Default.Check, contentDescription = null) },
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
                onClick = { navController.navigate("herb_edit/0") },
                containerColor = Ochre
            ) { Icon(Icons.Default.Add, contentDescription = "新增本草", tint = Color.White) }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(padding).fillMaxSize(),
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
                                saveCustomHerbCategories(context, updated)
                            },
                            showAllOption = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (properties.isNotEmpty() || flavors.isNotEmpty()) {
                        FilterSectionTitle("性味")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            properties.forEach { p ->
                                ChoiceChip(text = "性：$p", selected = propertyFilter == p, onClick = { propertyFilter = if (propertyFilter == p) "" else p })
                            }
                            flavors.forEach { f ->
                                ChoiceChip(text = "味：$f", selected = flavorFilter == f, onClick = { flavorFilter = if (flavorFilter == f) "" else f })
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (categoryFilter.isNotBlank() || propertyFilter.isNotBlank() || flavorFilter.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { categoryFilter = ""; propertyFilter = ""; flavorFilter = "" }) {
                                Text("清除筛选")
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.fillParentMaxSize()) { EmptyState("暂无本草") }
                }
            } else {
                grouped.forEach { (category, items) ->
                    if (effectiveGroupByCategory && category.isNotBlank()) {
                        val expanded = expandedMap.getOrPut(category) { true }
                        item(key = "header_$category") {
                            HerbsCategoryHeader(category = category, count = items.size, expanded = expanded, onClick = { expandedMap[category] = !expanded })
                        }
                        if (expanded) {
                            items(items = items, key = { it.herbId }) { herb ->
                                HerbListItem(
                                    herb = herb,
                                    onClick = { navController.navigate("herb_edit/${herb.herbId}") },
                                    onMark = { scope.launch { viewModel.repo.setHerbMarked(herb.herbId, !herb.isMarked) } }
                                )
                            }
                        }
                    } else {
                        items(items = items, key = { it.herbId }) { herb ->
                            HerbListItem(
                                herb = herb,
                                onClick = { navController.navigate("herb_edit/${herb.herbId}") },
                                onMark = { scope.launch { viewModel.repo.setHerbMarked(herb.herbId, !herb.isMarked) } }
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
                saveHerbCategoryOrder(context, newOrder)
                showOrderDialog = false
            }
        )
    }
}

private fun getCustomHerbCategories(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("herb_custom_categories", "[]") ?: "[]"
    return try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
}

private fun saveCustomHerbCategories(context: Context, categories: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("herb_custom_categories", JSONArray(categories).toString()).apply()
}

private fun getHerbCategoryOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("herb_category_order", "[]") ?: "[]"
    return try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
}

private fun saveHerbCategoryOrder(context: Context, order: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("herb_category_order", JSONArray(order).toString()).apply()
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

@Composable
private fun HerbsCategoryHeader(
    category: String,
    count: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Ochre.copy(alpha = 0.12f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 16.sp,
                color = Ochre,
                modifier = Modifier.weight(1f)
            )
            Text(text = "$count 味", fontSize = 13.sp, color = Color.Gray)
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
private fun HerbListItem(
    herb: Herb,
    onClick: () -> Unit,
    onMark: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = herb.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 17.sp)
                    if (herb.toxicity.isNotBlank() && herb.toxicity != "无") {
                        Spacer(modifier = Modifier.width(6.dp))
                        SuggestionChip(
                            onClick = {},
                            label = { Text(herb.toxicity, fontSize = 11.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = WarningRed.copy(alpha = 0.12f),
                                labelColor = WarningRed
                            )
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (herb.category.isNotBlank()) {
                        SuggestionChip(onClick = {}, label = { Text(herb.category, fontSize = 12.sp) })
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (herb.property.isNotBlank()) {
                        SuggestionChip(onClick = {}, label = { Text(herb.property, fontSize = 12.sp) })
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (herb.flavor.isNotBlank()) {
                        SuggestionChip(onClick = {}, label = { Text(herb.flavor, fontSize = 12.sp) })
                    }
                }
                if (herb.efficacy.isNotBlank()) {
                    Text(herb.efficacy, fontSize = 14.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onMark) {
                Icon(
                    imageVector = if (herb.isMarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (herb.isMarked) Ochre else Color.Gray
                )
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Text(title, fontSize = 12.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(4.dp))
}
