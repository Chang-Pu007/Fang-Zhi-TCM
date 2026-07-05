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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import kotlinx.coroutines.launch

@Composable
fun PatientListScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val patients by viewModel.patients.collectAsState()
    val summaryFields by viewModel.repo.getPatientSummaryFields().collectAsState(initial = emptyList())
    val customValuesMap = remember { mutableStateMapOf<Long, Map<String, String>>() }
    var query by remember { mutableStateOf("") }
    val navBarHeight = LocalNavBarHeight.current

    LaunchedEffect(query) {
        viewModel.setSearchQuery(query)
    }

    LaunchedEffect(patients) {
        patients.forEach { patient ->
            viewModel.getPatientCustomValues(patient.patientId) {
                customValuesMap[patient.patientId] = it
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "患者库", onBack = { navController.popBackStack() })
        },
        bottomBar = { BottomNavigationBar(navController, "patients") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("patient_edit/0") },
                containerColor = Ochre,
                modifier = Modifier.padding(bottom = navBarHeight + 24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增患者", tint = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("搜索姓名或电话") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (patients.isEmpty()) {
                EmptyState("未找到患者")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = navBarHeight + 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(patients, key = { it.patientId }) { patient ->
                        PatientItem(
                            navController = navController,
                            patient = patient,
                            summaryFields = summaryFields,
                            customValues = customValuesMap[patient.patientId] ?: emptyMap(),
                            onMark = { viewModel.togglePatientMark(patient) },
                            onDelete = { viewModel.deletePatientToRecycleBin(patient) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PatientItem(
    navController: NavController,
    patient: Patient,
    summaryFields: List<com.tcm.casebook.data.entity.PatientFieldConfig> = emptyList(),
    customValues: Map<String, String> = emptyMap(),
    onMark: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val buttonWidth = 72.dp
    val maxOpenPx = with(LocalDensity.current) { (buttonWidth * 3).toPx() }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        // 底层操作按钮
        Row(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 编辑
            ActionButton(
                width = buttonWidth,
                color = MaterialTheme.colorScheme.primary,
                icon = Icons.Default.Edit,
                label = "编辑",
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    navController.navigate("patient_edit/${patient.patientId}")
                }
            )
            // 标记 / 取消标记
            ActionButton(
                width = buttonWidth,
                color = if (patient.marked) Color(0xFFBDBDBD) else Ochre,
                icon = if (patient.marked) Icons.Default.StarBorder else Icons.Default.Star,
                label = if (patient.marked) "取消标记" else "标记",
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    onMark()
                }
            )
            // 删除
            ActionButton(
                width = buttonWidth,
                color = WarningRed,
                icon = Icons.Default.Delete,
                label = "删除",
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    showDeleteConfirm = true
                }
            )
        }

        // 前景卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val newValue = (offsetX.value + dragAmount).coerceIn(-maxOpenPx, 0f)
                                offsetX.snapTo(newValue)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < -maxOpenPx / 2) {
                                    offsetX.animateTo(-maxOpenPx)
                                } else {
                                    offsetX.animateTo(0f)
                                }
                            }
                        }
                    )
                }
                .clickable { navController.navigate("patient_detail/${patient.patientId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${patient.name}  ${patient.gender}  ${patient.age}岁",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (patient.marked) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "已标记",
                            tint = Ochre
                        )
                    }
                }
                val summary = buildString {
                    summaryFields.sortedBy { it.sortOrder }.forEach { config ->
                        val value = when (config.fieldName) {
                            "姓名" -> patient.name
                            "性别" -> patient.gender
                            "年龄" -> patient.age.toString()
                            "电话" -> patient.phone
                            "出生年月" -> DateUtil.formatDate(patient.birthDate)
                            "常住地址" -> patient.address
                            "婚姻状况" -> patient.marriage
                            "职业" -> patient.occupation
                            "既往史" -> patient.medicalHistory
                            "手术史" -> patient.surgeryHistory
                            "过敏史" -> patient.allergyHistory
                            "家族史" -> patient.familyHistory
                            else -> customValues[config.fieldName] ?: ""
                        }
                        if (value.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append("${config.fieldName}: $value")
                        }
                    }
                }
                if (summary.isNotBlank()) {
                    Text(summary, fontSize = 13.sp, color = Color.Gray, maxLines = 1)
                }
                Text("最近更新：${DateUtil.formatDate(patient.updatedAt)}", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除患者") },
            text = { Text("删除患者将同步删除其下所有就诊记录与关联医案，是否确认？") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun ActionButton(
    width: androidx.compose.ui.unit.Dp,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(color)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White)
            Text(label, fontSize = 11.sp, color = Color.White)
        }
    }
}
