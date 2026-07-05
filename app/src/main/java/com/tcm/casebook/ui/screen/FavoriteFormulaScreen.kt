@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.FavoriteFormula
import com.tcm.casebook.data.model.MedicineItem
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FavoriteFormulaScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val formulas by viewModel.allFavoriteFormulas.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingFormula by remember { mutableStateOf<FavoriteFormula?>(null) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "常用方笺",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF5A9E8F)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            if (formulas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无常用方笺\n可从医案详情页导入处方", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(formulas, key = { it.id }) { formula ->
                        FavoriteFormulaItem(
                            formula = formula,
                            onEdit = { editingFormula = formula },
                            onDelete = { viewModel.deleteFavoriteFormula(formula) },
                            onNavigateToPrescription = {
                                navController.navigate("formula_edit/0")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        FavoriteFormulaEditDialog(
            formula = null,
            onDismiss = { showAddDialog = false },
            onSave = { viewModel.saveFavoriteFormula(it) { showAddDialog = false } }
        )
    }

    editingFormula?.let { formula ->
        FavoriteFormulaEditDialog(
            formula = formula,
            onDismiss = { editingFormula = null },
            onSave = {
                viewModel.updateFavoriteFormula(it)
                editingFormula = null
            }
        )
    }
}

@Composable
private fun FavoriteFormulaItem(
    formula: FavoriteFormula,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onNavigateToPrescription: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val medicines = remember(formula.medicines) {
        runCatching { JsonUtil.fromJsonList<MedicineItem>(formula.medicines) }.getOrElse { emptyList() }
    }
    val dateStr = remember(formula.createdAt) {
        SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date(formula.createdAt))
    }
    val tagList = remember(formula.customTags) {
        formula.customTags.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formula.name.ifBlank { "来自：${formula.sourceCaseTitle}" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF333333)
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Color(0xFF5A9E8F), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color(0xFF999999), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // 出处
            if (formula.sourceBook.isNotBlank() || formula.sourceDoctor.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formula.sourceDoctor} · ${formula.sourceBook}",
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            // 自定义标签
            if (tagList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    tagList.take(4).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
                                .border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(tag, fontSize = 11.sp, color = Color(0xFF666666))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${dateStr} · ${medicines.size}味药",
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFFEEEEEE), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(8.dp))

                if (medicines.isNotEmpty()) {
                    Text("药物组成", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                    Spacer(modifier = Modifier.height(4.dp))
                    medicines.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { m ->
                                Text(
                                    text = "${m.name} ${m.dosage.toInt()}${m.unit}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF666666),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }

                if (formula.remark.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("备注：${formula.remark}", fontSize = 13.sp, color = Color(0xFF666666))
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onNavigateToPrescription,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF5A9E8F)),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF5A9E8F))
                ) {
                    Text("以此开方")
                }
            }
        }
    }
}

@Composable
private fun FavoriteFormulaEditDialog(
    formula: FavoriteFormula?,
    onDismiss: () -> Unit,
    onSave: (FavoriteFormula) -> Unit
) {
    var name by remember { mutableStateOf(formula?.name ?: "") }
    var sourceBook by remember { mutableStateOf(formula?.sourceBook ?: "") }
    var customTags by remember { mutableStateOf(formula?.customTags ?: "") }
    var medicines by remember { mutableStateOf(formula?.medicines ?: "") }
    var remark by remember { mutableStateOf(formula?.remark ?: "") }
    var tagInput by remember { mutableStateOf("") }
    val tagList = remember(customTags) { customTags.split(",").map { it.trim() }.filter { it.isNotBlank() } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (formula == null) "新增方笺" else "编辑方笺") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("方名") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sourceBook,
                    onValueChange = { sourceBook = it },
                    label = { Text("出处") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                // 自定义标签
                Text("自定义标签", fontSize = 12.sp, color = Color(0xFF999999))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tagList.forEach { tag ->
                        TagChipEdit(
                            text = tag,
                            onDelete = {
                                customTags = tagList.filter { it != tag }.joinToString(",")
                            }
                        )
                    }
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("回车添加标签", fontSize = 12.sp) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                            if (tagInput.isNotBlank()) {
                                val newTag = tagInput.trim()
                                if (!tagList.contains(newTag)) {
                                    customTags = if (customTags.isBlank()) newTag else "$customTags,$newTag"
                                }
                                tagInput = ""
                            }
                        })
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = medicines,
                    onValueChange = { medicines = it },
                    label = { Text("药物组成（JSON）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it },
                    label = { Text("备注") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (formula ?: FavoriteFormula()).copy(
                            name = name,
                            sourceBook = sourceBook,
                            customTags = customTags,
                            medicines = medicines,
                            remark = remark
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5A9E8F))
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun TagChipEdit(text: String, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
            .border(0.5.dp, Color(0xFFDDDDDD), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text, fontSize = 11.sp, color = Color(0xFF666666))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "删除",
            modifier = Modifier
                .size(12.dp)
                .clickable { onDelete() },
            tint = Color(0xFF999999)
        )
    }
}
