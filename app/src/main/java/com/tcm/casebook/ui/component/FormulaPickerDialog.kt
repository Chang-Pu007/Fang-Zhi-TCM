@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.Formula
import com.tcm.casebook.data.model.FormulaMedicine
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.util.JsonUtil

sealed class FormulaFillAction {
    data class FillAll(val formula: Formula) : FormulaFillAction()
    data class FillSelected(val formula: Formula, val selected: List<FormulaMedicine>) : FormulaFillAction()
    data class QuoteOnly(val formula: Formula) : FormulaFillAction()
}

@Composable
fun FormulaPickerDialog(
    formulas: List<Formula>,
    onDismiss: () -> Unit,
    onAction: (FormulaFillAction) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var previewFormula by remember { mutableStateOf<Formula?>(null) }

    val filtered = remember(query, formulas) {
        if (query.isBlank()) formulas
        else formulas.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.indication.contains(query, ignoreCase = true) ||
                    it.composition.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("方剂库", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("搜索方剂名/主治/组成") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "清空")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("共 ${filtered.size} 个方剂", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (filtered.isEmpty()) {
                        Text("未找到匹配方剂", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                    } else {
                        filtered.forEach { formula ->
                            FormulaListItem(formula = formula) {
                                previewFormula = formula
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("取消") }
            }
        }
    }

    previewFormula?.let { formula ->
        FormulaDetailDialog(
            formula = formula,
            onDismiss = { previewFormula = null },
            onAction = {
                onAction(it)
                previewFormula = null
            }
        )
    }
}

@Composable
private fun FormulaListItem(formula: Formula, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickableNoRipple(onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
    ) {
        Text(formula.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        if (formula.indication.isNotBlank()) {
            Text(formula.indication, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
private fun FormulaDetailDialog(
    formula: Formula,
    onDismiss: () -> Unit,
    onAction: (FormulaFillAction) -> Unit
) {
    val medicines = remember(formula.composition) {
        JsonUtil.fromJson(formula.composition, emptyList<FormulaMedicine>())
    }
    var selected by remember { mutableStateOf(medicines.toSet()) }

    AlertDialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .heightIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(formula.name, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }
                if (formula.source.isNotBlank()) {
                    Text("出处：${formula.source}", fontSize = 13.sp, color = Color.Gray)
                }
                if (formula.indication.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("主治：${formula.indication}", fontSize = 13.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("组成（勾选后挑选填充）", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    medicines.forEach { med ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickableNoRipple { selected = selected.toggle(med) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = med in selected,
                                onCheckedChange = { selected = selected.toggle(med) }
                            )
                            Text("${med.name} ${med.dosage.toInt()}g", fontSize = 14.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAction(FormulaFillAction.QuoteOnly(formula)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("仅引用方名") }
                    OutlinedButton(
                        onClick = { onAction(FormulaFillAction.FillSelected(formula, selected.toList())) },
                        modifier = Modifier.weight(1f),
                        enabled = selected.isNotEmpty()
                    ) { Text("挑选填充 (${selected.size})") }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onAction(FormulaFillAction.FillAll(formula)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("全方填充 (${medicines.size}味)") }
            }
        }
    }
}

private fun <T> Set<T>.toggle(item: T): Set<T> =
    if (item in this) this - item else this + item
