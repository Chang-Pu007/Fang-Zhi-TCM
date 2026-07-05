package com.tcm.casebook.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.data.entity.Visit
import com.tcm.casebook.data.model.FemaleHistory
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.SectionTitle
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.launch

@Composable
fun PatientDetailScreen(navController: NavController, patientId: Long, viewModel: MainViewModel = viewModel()) {
    val patients by viewModel.patients.collectAsState()
    val patient = remember(patients) { patients.find { it.patientId == patientId } }
    val visits by viewModel.recentVisits.collectAsState()
    val patientVisits = remember(visits, patientId) { visits.filter { it.patientId == patientId } }
    val fieldConfigs by viewModel.patientFieldConfigs.collectAsState()

    var customValues by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var femaleHistory by remember { mutableStateOf<FemaleHistory?>(null) }

    LaunchedEffect(patientId) {
        viewModel.getPatientCustomValues(patientId) { customValues = it }
        viewModel.getPatientFemaleHistory(patientId) { history ->
            femaleHistory = history?.let { JsonUtil.fromJson(it.detailsJson, FemaleHistory()) }
        }
    }

    var showDeletePatientDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val visitTemplates by viewModel.allVisitTemplates.collectAsState()
    val revisitTemplateId = remember(visitTemplates) {
        visitTemplates.find { it.name == "复诊简案" && !it.isDeleted }?.templateId
            ?: visitTemplates.find { it.isDefault && !it.isDeleted }?.templateId
            ?: 0L
    }
    val visitLauncher = rememberVisitTemplateLauncher(
        templates = visitTemplates,
        onNavigate = { pid, templateId ->
            navController.navigate("visit_workshop?patientId=$pid&templateId=$templateId")
        }
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = "患者详情",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("patient_edit/${patientId}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("删除该患者", color = WarningRed) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = WarningRed) },
                                onClick = {
                                    menuExpanded = false
                                    showDeletePatientDialog = true
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(navController, "patients") }
    ) { padding ->
        patient?.let { p ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PatientInfoCard(p)
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                navController.navigate(
                                    "visit_workshop?patientId=$patientId&templateId=$revisitTemplateId&followUp=1"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                        ) { Text("新建复诊") }
                        OutlinedButton(
                            onClick = { visitLauncher.launch(patientId) },
                            modifier = Modifier.weight(1f)
                        ) { Text("新建初诊") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { navController.navigate("tongue_history/$patientId") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("舌象历史") }
                }

                // 自定义字段
                val customFields = fieldConfigs.filter { !isBuiltinField(it.fieldName) }
                if (customValues.isNotEmpty() && customFields.isNotEmpty()) {
                    item { SectionTitle("自定义字段") }
                    items(customFields.sortedBy { it.sortOrder }) { config ->
                        val value = customValues[config.fieldName] ?: ""
                        if (value.isNotBlank()) {
                            DetailInfoRow(config.fieldName, value)
                        }
                    }
                }

                // 女性专项
                if (p.gender == "女") {
                    item { SectionTitle("女性专项") }
                    item {
                        if (femaleHistory == null) {
                            Text("未填写女性专项信息", color = androidx.compose.ui.graphics.Color.Gray)
                        } else {
                            FemaleHistoryReadOnly(femaleHistory!!)
                        }
                    }
                }

                item { SectionTitle("就诊时间轴") }
                if (patientVisits.isEmpty()) {
                    item { EmptyState("暂无就诊记录") }
                } else {
                    items(patientVisits, key = { it.visitId }) { visit ->
                        SwipeToDeleteTimelineItem(
                            navController = navController,
                            visit = visit,
                            onDelete = { viewModel.deleteVisitToRecycleBin(visit) }
                        )
                    }
                }
            }
        }
    }

    if (showDeletePatientDialog && patient != null) {
        AlertDialog(
            onDismissRequest = { showDeletePatientDialog = false },
            title = { Text("删除患者") },
            text = { Text("删除患者将同步删除其下所有就诊记录与关联医案，是否确认？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePatientToRecycleBin(patient) {
                            navController.popBackStack()
                        }
                        showDeletePatientDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePatientDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
fun PatientInfoCard(patient: Patient) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("${patient.name}  ${patient.gender}  ${patient.age}岁", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            DetailInfoRow("婚姻", patient.marriage)
            DetailInfoRow("职业", patient.occupation)
            DetailInfoRow("电话", patient.phone)
            DetailInfoRow("地址", patient.address)
            DetailInfoRow("出生年月", DateUtil.formatDate(patient.birthDate))
            if (patient.medicalHistory.isNotBlank()) DetailInfoRow("既往史", patient.medicalHistory)
            if (patient.surgeryHistory.isNotBlank()) DetailInfoRow("手术史", patient.surgeryHistory)
            if (patient.allergyHistory.isNotBlank()) DetailInfoRow("过敏史", patient.allergyHistory)
            if (patient.familyHistory.isNotBlank()) DetailInfoRow("家族史", patient.familyHistory)
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$label：", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
        Text(value, fontSize = 14.sp)
    }
}

@Composable
private fun FemaleHistoryReadOnly(history: FemaleHistory) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("月经", fontWeight = FontWeight.Bold)
            DetailInfoRow("初潮年龄", history.menarcheAge)
            DetailInfoRow("周期天数", history.cycleDays)
            DetailInfoRow("经期天数", history.periodDays)
            DetailInfoRow("末次月经", if (history.lastMenstrual > 0) DateUtil.formatDate(history.lastMenstrual) else "")
            DetailInfoRow("经量", history.menstrualVolume)
            DetailInfoRow("经色", history.menstrualColor)
            DetailInfoRow("血块", history.bloodClot + if (history.bloodClotColor.isNotBlank()) "（${history.bloodClotColor}）" else "")
            DetailInfoRow("气味", history.menstrualSmell)
            DetailInfoRow("痛经程度", "${history.dysmenorrhea} - ${dysmenorrheaText(history.dysmenorrhea)}")
            if (history.painNature.isNotEmpty()) DetailInfoRow("疼痛性质", history.painNature.joinToString("、"))
            if (history.painTime.isNotEmpty()) DetailInfoRow("疼痛时间", history.painTime.joinToString("、"))
            if (history.painLocation.isNotEmpty()) DetailInfoRow("疼痛部位", history.painLocation.joinToString("、"))
            if (history.accompanyingSymptoms.isNotEmpty()) DetailInfoRow("伴随症状", history.accompanyingSymptoms.joinToString("、"))
            if (history.reliefFactors.isNotEmpty()) DetailInfoRow("缓解因素", history.reliefFactors.joinToString("、"))
            DetailInfoRow("是否处于经期", if (history.inMenstruation) "是" else "否")
            if (history.periodEndDate > 0) DetailInfoRow("预计经期结束日", DateUtil.formatDate(history.periodEndDate))

            Text("带下", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            DetailInfoRow("量", history.leukorrheaAmount)
            DetailInfoRow("色", history.leukorrheaColor)
            DetailInfoRow("质", history.leukorrheaQuality)
            DetailInfoRow("气味", history.leukorrheaSmell)

            Text("胎产", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            DetailInfoRow("哺乳期", if (history.breastfeeding) "是" else "否")
            DetailInfoRow("绝经状态", if (history.menopause) "是" else "否")

            Text("杂项", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            DetailInfoRow("月经是否规律", if (history.regularMenstruation) "规律" else "不规律")
            if (!history.regularMenstruation) DetailInfoRow("不规律描述", history.irregularDescription)
            DetailInfoRow("经前乳胀", history.premenstrualBreastTenderness)
        }
    }
}

@Composable
private fun SwipeToDeleteTimelineItem(
    navController: NavController,
    visit: Visit,
    onDelete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var showConfirm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(WarningRed)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "删除",
                tint = androidx.compose.ui.graphics.Color.White
            )
        }
        TimelineItem(
            navController = navController,
            visit = visit,
            modifier = Modifier
                .offset { androidx.compose.ui.unit.IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < -200f) {
                                    offsetX.snapTo(0f)
                                    showConfirm = true
                                } else {
                                    offsetX.animateTo(0f)
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val newValue = (offsetX.value + dragAmount).coerceIn(-300f, 0f)
                                offsetX.snapTo(newValue)
                            }
                        }
                    )
                }
        )
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("删除就诊记录") },
            text = { Text("仅删除本次就诊，患者档案保留。是否确认？") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("取消") }
            }
        )
    }
}

@Composable
fun TimelineItem(navController: NavController, visit: Visit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = RoundedCornerShape(50), color = Ochre, modifier = Modifier.size(12.dp)) {}
            Spacer(modifier = Modifier.width(1.dp).height(40.dp).background(androidx.compose.ui.graphics.Color.LightGray))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("visit_workshop?visitId=${visit.visitId}") },
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(DateUtil.formatDate(visit.visitDate), fontWeight = FontWeight.Bold)
                Text(visit.chiefComplaint.ifBlank { "无主诉" }, fontSize = 14.sp)
                Text("辨证：${visit.syndromeDifferentiation.ifBlank { "未填写" }}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
        }
    }
}
