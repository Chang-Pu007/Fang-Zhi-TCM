package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.MedicalCase
import com.tcm.casebook.data.entity.MedicalCaseTemplate
import com.tcm.casebook.data.entity.Prescription
import com.tcm.casebook.data.model.*
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil

@Composable
fun CaseEditScreen(
    navController: NavController,
    visitId: Long,
    templateId: Long = 0L,
    viewModel: MainViewModel = viewModel()
) {
    val cases by viewModel.allCases.collectAsState()
    val templates by viewModel.allTemplates.collectAsState()
    val existingCase = remember(cases, visitId) { cases.find { it.visitId == visitId } }

    var title by remember { mutableStateOf(existingCase?.title ?: "") }
    var difficulty by remember { mutableStateOf(existingCase?.difficultyLevel ?: "中") }
    var sections by remember { mutableStateOf(emptyList<CaseSection>()) }
    var currentTemplate by remember { mutableStateOf<MedicalCaseTemplate?>(null) }
    var showAnnotationDialogFor by remember { mutableStateOf<Int?>(null) }

    // 患者与处方数据
    var patientInfo by remember { mutableStateOf<com.tcm.casebook.data.entity.Patient?>(null) }
    var formulaName by remember { mutableStateOf("") }
    var medicines by remember { mutableStateOf(listOf<MedicineItem>()) }
    var patentMedicines by remember { mutableStateOf(listOf<PrescriptionPatentItem>()) }
    var prescriptionId by remember { mutableStateOf(0L) }
    var totalDoses by remember { mutableStateOf(3) }
    var decoctionMethod by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    suspend fun loadTemplate(template: MedicalCaseTemplate?) {
        val t = template ?: viewModel.repo.getDefaultTemplate()
        currentTemplate = t
        t?.let {
            val groups = JsonUtil.fromJsonList<TemplateGroup>(it.groups)
            if (sections.isEmpty() && existingCase == null) {
                sections = groups.sortedBy { g -> g.sort }.map { g ->
                    CaseSection(groupId = g.groupId, name = g.name, type = g.type, content = "")
                }
            }
        }
    }

    LaunchedEffect(existingCase, templates, visitId) {
        // 加载患者与处方
        if (visitId > 0) {
            val visit = viewModel.repo.getVisit(visitId)
            patientInfo = visit?.let { viewModel.repo.getPatient(it.patientId) }
            viewModel.repo.getPrescriptionByVisit(visitId)?.let { p ->
                prescriptionId = p.prescriptionId
                formulaName = p.formulaName
                medicines = JsonUtil.fromJsonList(p.medicines)
                patentMedicines = JsonUtil.fromJsonList(p.patentMedicines)
                totalDoses = p.totalDoses
                decoctionMethod = p.decoctionMethod
            }
        }
        // 加载医案或模板
        existingCase?.let {
            title = it.title
            difficulty = it.difficultyLevel
            sections = JsonUtil.fromJsonList<CaseSection>(it.sections)
            currentTemplate = viewModel.repo.getTemplate(it.templateId)
        } ?: run {
            val selected = templates.find { it.templateId == templateId }?.takeIf { templateId > 0 }
                ?: viewModel.repo.getDefaultTemplate()
            loadTemplate(selected)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (existingCase == null) "整理医案" else "编辑医案",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 患者信息只读
            patientInfo?.let { p ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFF9F9F9))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("患者信息", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("${p.name}  ${p.gender}  ${p.age}岁")
                        Text("电话：${p.phone.ifBlank { "未填写" }}")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedButton(
                onClick = { navController.navigate("template_select/$visitId") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("选择模板：${currentTemplate?.name ?: "默认模板"}") }
            Spacer(modifier = Modifier.height(12.dp))

            LabeledTextField(value = title, onValueChange = { title = it }, label = "医案标题")
            Spacer(modifier = Modifier.height(8.dp))
            Text("难度")
            ToggleButtonGroup(listOf("易", "中", "难"), difficulty) { difficulty = it }
            Spacer(modifier = Modifier.height(16.dp))

            SectionTitle("医案内容")
            val groups = currentTemplate?.let { JsonUtil.fromJsonList<TemplateGroup>(it.groups) } ?: emptyList()
            groups.sortedBy { it.sort }.forEachIndexed { index, group ->
                val section = sections.getOrNull(index) ?: CaseSection(groupId = group.groupId, name = group.name, type = group.type)
                CaseSectionCard(
                    group = group,
                    section = section,
                    onContentChange = { newContent ->
                        sections = sections.toMutableList().apply {
                            val idx = index.coerceAtMost(size)
                            if (idx < size) set(idx, section.copy(content = newContent))
                            else add(section.copy(content = newContent))
                        }
                    },
                    onAddAnnotation = { showAnnotationDialogFor = index }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionTitle("处方复核")
            Text("方名：${formulaName.ifBlank { "未选择" }}")
            Spacer(modifier = Modifier.height(8.dp))
            PrescriptionEditor(
                medicines = medicines,
                onAdd = { medicines = medicines + MedicineItem() },
                onInsertBelow = { idx -> medicines = medicines.toMutableList().apply { add(idx + 1, MedicineItem()) } },
                onRemove = { idx -> medicines = medicines.toMutableList().apply { removeAt(idx) } },
                onReorder = { from, to ->
                    medicines = medicines.toMutableList().apply {
                        val item = removeAt(from)
                        add(to, item)
                    }
                },
                onMedicineChange = { idx, item ->
                    medicines = medicines.toMutableList().apply { set(idx, item) }
                },
                patentMedicines = patentMedicines,
                onAddPatent = { /* 在医案编辑中不新增中成药，如需可扩展 */ },
                onRemovePatent = { idx -> patentMedicines = patentMedicines.toMutableList().apply { removeAt(idx) } }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LabeledTextField(
                value = decoctionMethod,
                onValueChange = { decoctionMethod = it },
                label = "煎服法"
            )

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    scope.launch {
                        val medicalCase = MedicalCase(
                            caseId = existingCase?.caseId ?: 0,
                            visitId = visitId,
                            templateId = currentTemplate?.templateId ?: 0,
                            title = title,
                            sections = JsonUtil.toJson(sections),
                            tags = "",
                            efficacyEvaluation = "",
                            difficultyLevel = difficulty,
                            createdAt = existingCase?.createdAt ?: System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                        viewModel.saveCase(medicalCase)
                        // 同步处方
                        if (visitId > 0) {
                            viewModel.repo.savePrescription(
                                Prescription(
                                    prescriptionId = prescriptionId,
                                    visitId = visitId,
                                    formulaName = formulaName,
                                    medicines = JsonUtil.toJson(medicines),
                                    patentMedicines = JsonUtil.toJson(patentMedicines),
                                    totalDoses = totalDoses,
                                    decoctionMethod = decoctionMethod
                                )
                            )
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = title.isNotBlank()
            ) { Text("整理为医案") }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    showAnnotationDialogFor?.let { index ->
        val section = sections.getOrNull(index) ?: CaseSection()
        AnnotationDialog(
            onDismiss = { showAnnotationDialogFor = null },
            onSave = { text ->
                sections = sections.toMutableList().apply {
                    if (index < size) {
                        set(index, section.copy(annotations = section.annotations + Annotation(text = text, author = "")))
                    }
                }
                showAnnotationDialogFor = null
            }
        )
    }
}

@Composable
fun CaseSectionCard(
    group: TemplateGroup,
    section: CaseSection,
    onContentChange: (String) -> Unit,
    onAddAnnotation: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(group.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                IconButton(onClick = onAddAnnotation) {
                    Icon(Icons.Default.AddComment, contentDescription = "批注", tint = Ochre)
                }
            }
            if (group.hint.isNotBlank()) {
                Text(group.hint, fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
            }
            OutlinedTextField(
                value = section.content,
                onValueChange = onContentChange,
                label = { Text(group.name) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 10
            )
            if (section.annotations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                section.annotations.forEach { annotation ->
                    Text(
                        "> 批注：${annotation.text}",
                        fontSize = 12.sp,
                        color = Ochre,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AnnotationDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加批注") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("批注内容") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = text.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
