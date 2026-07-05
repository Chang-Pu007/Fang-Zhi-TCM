@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.theme.IndigoBlue
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.OchreLight
import com.tcm.casebook.ui.theme.RicePaperWarm

private enum class UnitCategory(val label: String) {
    WEIGHT("重量"),
    LENGTH("长度"),
    VOLUME("容量")
}

private data class UnitOption(val label: String, val factorToBase: Double)

private val unitOptionsByCategory = mapOf(
    UnitCategory.WEIGHT to listOf(
        UnitOption("斤", 500.0),
        UnitOption("两", 30.0),
        UnitOption("钱", 3.0),
        UnitOption("分", 0.3),
        UnitOption("克", 1.0),
        UnitOption("千克", 1000.0)
    ),
    UnitCategory.LENGTH to listOf(
        UnitOption("尺", 33.33),
        UnitOption("寸", 3.33),
        UnitOption("厘米", 1.0),
        UnitOption("米", 100.0)
    ),
    UnitCategory.VOLUME to listOf(
        UnitOption("升", 1000.0),
        UnitOption("合", 100.0),
        UnitOption("毫升", 1.0)
    )
)

private data class DosePart(val raw: String, val value: Double, val unitLabel: String, val gram: Double)

@Composable
fun ConvertToolScreen(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "计量换算",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("单位换算") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("剂量换算") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> UnitConvertPanel()
                else -> DoseConvertPanel()
            }
        }
    }
}

@Composable
private fun UnitConvertPanel() {
    var selectedCategory by remember { mutableStateOf(UnitCategory.WEIGHT) }
    val units = unitOptionsByCategory[selectedCategory] ?: emptyList()
    var sourceUnit by remember(selectedCategory) { mutableStateOf(units.getOrNull(1)?.label ?: "") }
    var targetUnit by remember(selectedCategory) { mutableStateOf(units.getOrNull(4)?.label ?: "") }
    var inputValue by remember { mutableStateOf("") }

    val sourceFactor = units.find { it.label == sourceUnit }?.factorToBase ?: 1.0
    val targetFactor = units.find { it.label == targetUnit }?.factorToBase ?: 1.0
    val result = inputValue.toDoubleOrNull()?.let { formatValue(it * sourceFactor / targetFactor) } ?: ""

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("换算类别", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = category
                        val newUnits = unitOptionsByCategory[category] ?: emptyList()
                        sourceUnit = newUnits.getOrNull(1)?.label ?: ""
                        targetUnit = newUnits.getOrNull(4)?.label ?: ""
                    },
                    label = { Text(category.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = inputValue,
            onValueChange = { inputValue = it },
            label = { Text("输入数值") },
            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("选择单位", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitDropdown(
                label = "从",
                options = units,
                selected = sourceUnit,
                onSelected = { sourceUnit = it },
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val temp = sourceUnit
                    sourceUnit = targetUnit
                    targetUnit = temp
                },
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Icon(Icons.Default.SwapVert, contentDescription = "交换", tint = IndigoBlue)
            }
            UnitDropdown(
                label = "到",
                options = units,
                selected = targetUnit,
                onSelected = { targetUnit = it },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RicePaperWarm)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("换算结果", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (result.isNotBlank()) "$result $targetUnit" else "—",
                    fontSize = 28.sp,
                    color = IndigoBlue,
                    textAlign = TextAlign.Center
                )
                if (result.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "$inputValue $sourceUnit = $result $targetUnit",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "说明：重量以「克」、长度以「厘米」、容量以「毫升」为基准进行换算。",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun UnitDropdown(
    label: String,
    options: List<UnitOption>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelected(option.label)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DoseConvertPanel() {
    var input by remember { mutableStateOf("") }

    val parts = remember(input) { parseDoseInput(input) }
    val total = parts.sumOf { it.gram }
    val resultText = when {
        input.isBlank() -> ""
        parts.isEmpty() -> "无法识别"
        else -> "${formatValue(total)} 克"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("输入剂量描述") },
            placeholder = { Text("如：1斤2两3钱4分、2两5钱、50克") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OchreLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("合计", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    resultText.ifBlank { "—" },
                    fontSize = 26.sp,
                    color = Ochre,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (parts.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("分项明细", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            parts.forEach { part ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            part.raw,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "= ${formatValue(part.gram)} 克",
                            fontSize = 14.sp,
                            color = IndigoBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "说明：支持混用 斤、两、钱、分、克，如「1两2钱3分」自动合计为克。",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

private fun parseDoseInput(input: String): List<DosePart> {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return emptyList()
    val units = listOf(
        "斤" to 500.0,
        "两" to 30.0,
        "钱" to 3.0,
        "分" to 0.3,
        "克" to 1.0
    )
    val result = mutableListOf<DosePart>()
    units.forEach { (unit, factor) ->
        val regex = Regex("""([0-9]+(?:\.[0-9]+)?)\s*$unit""")
        regex.findAll(trimmed).forEach { match ->
            val value = match.groupValues[1].toDoubleOrNull() ?: 0.0
            result.add(DosePart(match.value, value, unit, value * factor))
        }
    }
    return result.sortedBy { trimmed.indexOf(it.raw) }
}

private fun formatValue(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val longValue = value.toLong()
    return if (value == longValue.toDouble()) {
        longValue.toString()
    } else {
        "%.2f".format(value).trimEnd('0').trimEnd('.')
    }
}
