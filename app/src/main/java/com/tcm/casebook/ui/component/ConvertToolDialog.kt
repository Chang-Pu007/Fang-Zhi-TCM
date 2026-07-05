@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.ui.theme.Ochre

@Composable
fun ConvertToolDialog(
    onDismiss: () -> Unit,
    initialMode: ConvertMode = ConvertMode.UnitMode
) {
    var selectedMode by remember { mutableStateOf(initialMode) }
    var inputValue by remember { mutableStateOf("") }
    var doseInput by remember { mutableStateOf("") }
    var doseResult by remember { mutableStateOf("") }

    val unitModes = listOf(
        Triple(ConvertMode.LiangToGram, "两 → g", 30.0),
        Triple(ConvertMode.QianToGram, "钱 → g", 3.0),
        Triple(ConvertMode.CunToCm, "寸 → cm", 3.33)
    )

    val result = if (selectedMode in unitModes.map { it.first }) {
        val factor = unitModes.find { it.first == selectedMode }?.third ?: 1.0
        inputValue.toDoubleOrNull()?.let { "%.2f".format(it * factor) } ?: ""
    } else ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("计量换算") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                TabRow(selectedTabIndex = if (selectedMode == ConvertMode.Dose) 1 else 0) {
                    Tab(
                        selected = selectedMode != ConvertMode.Dose,
                        onClick = { selectedMode = ConvertMode.LiangToGram },
                        text = { Text("单位换算") }
                    )
                    Tab(
                        selected = selectedMode == ConvertMode.Dose,
                        onClick = { selectedMode = ConvertMode.Dose },
                        text = { Text("剂量换算") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedMode == ConvertMode.Dose) {
                    OutlinedTextField(
                        value = doseInput,
                        onValueChange = {
                            doseInput = it
                            doseResult = calculateDose(it)
                        },
                        label = { Text("输入剂量描述") },
                        placeholder = { Text("如：3两、5钱、10分") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (doseResult.isNotBlank()) {
                        Text("换算结果：$doseResult", fontSize = 18.sp, color = Ochre)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "说明：1两=30g，1钱=3g，1分=0.3g，支持混合输入如「1两2钱」。",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unitModes.forEach { (mode, title, _) ->
                            OutlinedButton(
                                onClick = { selectedMode = mode },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selectedMode == mode) Ochre else Color.White,
                                    contentColor = if (selectedMode == mode) Color.White else Color.Black
                                )
                            ) { Text(title, fontSize = 12.sp) }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        label = { Text("输入数值") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (result.isNotBlank()) {
                        Text("结果：$result", fontSize = 18.sp, color = Ochre)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}

enum class ConvertMode {
    LiangToGram, QianToGram, CunToCm, Dose, UnitMode
}

private fun calculateDose(input: String): String {
    if (input.isBlank()) return ""
    val liangRegex = Regex("([0-9.]+)\\s*两")
    val qianRegex = Regex("([0-9.]+)\\s*钱")
    val fenRegex = Regex("([0-9.]+)\\s*分")
    var total = 0.0
    liangRegex.findAll(input).forEach { total += (it.groupValues[1].toDoubleOrNull() ?: 0.0) * 30.0 }
    qianRegex.findAll(input).forEach { total += (it.groupValues[1].toDoubleOrNull() ?: 0.0) * 3.0 }
    fenRegex.findAll(input).forEach { total += (it.groupValues[1].toDoubleOrNull() ?: 0.0) * 0.3 }
    return if (total > 0) "%.2f g".format(total) else "无法识别"
}
