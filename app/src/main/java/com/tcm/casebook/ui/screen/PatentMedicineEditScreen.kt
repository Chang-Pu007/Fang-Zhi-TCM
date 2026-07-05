package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.PatentMedicine
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun PatentMedicineEditScreen(navController: NavController, medicineId: Long, viewModel: MainViewModel = viewModel()) {
    val medicines by viewModel.allPatentMedicines.collectAsState()
    val existing = remember(medicines) { medicines.find { it.medicineId == medicineId } }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var brandName by remember { mutableStateOf(existing?.brandName ?: "") }
    var composition by remember { mutableStateOf(existing?.composition ?: "") }
    var efficacy by remember { mutableStateOf(existing?.efficacy ?: "") }
    var indication by remember { mutableStateOf(existing?.indication ?: "") }
    var usage by remember { mutableStateOf(existing?.usage ?: "") }
    var contraindications by remember { mutableStateOf(existing?.contraindications ?: "") }
    var specification by remember { mutableStateOf(existing?.specification ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "内科") }
    var sourceStandard by remember { mutableStateOf(existing?.sourceStandard ?: "") }

    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            brandName = it.brandName
            composition = it.composition
            efficacy = it.efficacy
            indication = it.indication
            usage = it.usage
            contraindications = it.contraindications
            specification = it.specification
            category = it.category
            sourceStandard = it.sourceStandard
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (medicineId == 0L) "新增中成药" else "编辑中成药", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledTextField(value = name, onValueChange = { name = it }, label = "中成药名 *")
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = brandName, onValueChange = { brandName = it }, label = "商品名")
            Spacer(modifier = Modifier.height(8.dp))
            Text("分类")
            ToggleButtonGroup(listOf("内科", "外科", "妇科", "儿科", "骨伤", "五官", "其他"), category) { category = it }
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = specification, onValueChange = { specification = it }, label = "规格")
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = composition, onValueChange = { composition = it }, label = "组成", minLines = 3)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = efficacy, onValueChange = { efficacy = it }, label = "功效", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = indication, onValueChange = { indication = it }, label = "主治", minLines = 3)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = usage, onValueChange = { usage = it }, label = "用法用量", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = contraindications, onValueChange = { contraindications = it }, label = "禁忌/注意事项", minLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(value = sourceStandard, onValueChange = { sourceStandard = it }, label = "来源标准（如药典）")
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val medicine = PatentMedicine(
                        medicineId = existing?.medicineId ?: 0,
                        name = name,
                        brandName = brandName,
                        composition = composition,
                        efficacy = efficacy,
                        indication = indication,
                        usage = usage,
                        contraindications = contraindications,
                        specification = specification,
                        category = category,
                        sourceStandard = sourceStandard,
                        sourceType = if (existing?.sourceType == "自定义" || medicineId == 0L) "自定义" else "预置",
                        presetId = if (medicineId != 0L && existing?.sourceType == "预置") existing.medicineId else existing?.presetId,
                        updatedAt = System.currentTimeMillis()
                    )
                    scope.launch {
                        if (medicineId != 0L && existing?.sourceType == "预置") {
                            viewModel.repo.softDeletePatentMedicine(existing.medicineId)
                            viewModel.repo.savePatentMedicine(medicine.copy(medicineId = 0, sourceType = "自定义", presetId = existing.medicineId))
                        } else {
                            viewModel.repo.savePatentMedicine(medicine)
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
