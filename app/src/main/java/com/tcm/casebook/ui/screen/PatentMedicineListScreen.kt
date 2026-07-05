@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.tcm.casebook.data.entity.PatentMedicine
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.CategorySelector
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.SwipeableItem
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray

@Composable
fun PatentMedicineListScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val patentMedicines by viewModel.allPatentMedicines.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val statePrefs = context.getSharedPreferences("library_state", Context.MODE_PRIVATE)

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(statePrefs.getString("patent_filter", "") ?: "") }
    var showOrderDialog by remember { mutableStateOf(false) }

    LaunchedEffect(filter) {
        statePrefs.edit().putString("patent_filter", filter).apply()
    }

    val customCategories = remember { getCustomPatentCategories(context) }
    val savedOrder = remember { getPatentCategoryOrder(context) }

    val categories = remember(patentMedicines, customCategories, savedOrder) {
        val allCats = (patentMedicines.map { it.category }.filter { it.isNotBlank() }.distinct() +
                listOf("内科", "外科", "妇科", "儿科", "骨伤", "五官", "其他") +
                customCategories)
            .distinct()
        val orderMap = savedOrder.withIndex().associate { it.value to it.index }
        allCats.sortedBy { orderMap[it] ?: Int.MAX_VALUE }
    }

    val filtered = patentMedicines.filter {
        !it.isDeleted &&
                (it.name.contains(query) || it.indication.contains(query) || it.efficacy.contains(query)) &&
                (filter.isBlank() || it.category == filter)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "中成药库",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("patent_medicine_edit/0") },
                containerColor = Ochre
            ) { Icon(Icons.Default.Add, contentDescription = "新增中成药", tint = Color.White) }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("搜索名称、主治、功效") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("分类", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                TextButton(onClick = { showOrderDialog = true }) {
                    Text("调整顺序", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            CategorySelector(
                categories = categories,
                selected = filter,
                onSelect = { filter = if (filter == it) "" else it },
                onAddCategory = { newCat ->
                    val updated = (customCategories + newCat).distinct().sorted()
                    saveCustomPatentCategories(context, updated)
                },
                showAllOption = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                EmptyState("暂无中成药")
            } else {
                LazyColumn {
                    items(filtered, key = { it.medicineId }) { pm ->
                        PatentListItem(
                            pm = pm,
                            onClick = { navController.navigate("patent_medicine_edit/${pm.medicineId}") },
                            onEdit = { navController.navigate("patent_medicine_edit/${pm.medicineId}") },
                            onDelete = {
                                scope.launch {
                                    if (pm.sourceType == "预置") {
                                        viewModel.repo.softDeletePatentMedicine(pm.medicineId)
                                    } else {
                                        viewModel.repo.deletePatentMedicine(pm)
                                    }
                                }
                            }
                        )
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
                savePatentCategoryOrder(context, newOrder)
                showOrderDialog = false
            }
        )
    }
}

private fun getCustomPatentCategories(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("patent_custom_categories", "[]") ?: "[]"
    return try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
}

private fun saveCustomPatentCategories(context: Context, categories: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("patent_custom_categories", JSONArray(categories).toString()).apply()
}

private fun getPatentCategoryOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    val json = prefs.getString("patent_category_order", "[]") ?: "[]"
    return try { JSONArray(json).let { arr -> (0 until arr.length()).map { arr.getString(it) } } } catch (_: Exception) { emptyList() }
}

private fun savePatentCategoryOrder(context: Context, order: List<String>) {
    val prefs = context.getSharedPreferences("library_categories", Context.MODE_PRIVATE)
    prefs.edit().putString("patent_category_order", JSONArray(order).toString()).apply()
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
fun PatentListItem(pm: PatentMedicine, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    SwipeableItem(
        onEdit = onEdit,
        onDelete = onDelete
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (pm.sourceType == "自定义") Ochre else androidx.compose.ui.graphics.Color.Gray))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(pm.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                    Text("[${pm.category}] ${pm.specification}", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                    Text(pm.indication, fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
            }
        }
    }
}
