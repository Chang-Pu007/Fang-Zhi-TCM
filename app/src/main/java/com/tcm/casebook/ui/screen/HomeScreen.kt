@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.data.entity.Visit
import com.tcm.casebook.data.entity.VisitTemplate
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LocalDrawerState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.RicePaper
import com.tcm.casebook.ui.theme.SecondaryText
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.LunarCalendarUtil
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val drawerState = LocalDrawerState.current
    val scope = rememberCoroutineScope()
    val navBarHeight = LocalNavBarHeight.current
    val recentVisits by viewModel.recentVisits.collectAsState()
    val patients by viewModel.patients.collectAsState()
    val allPatients by viewModel.repo.getAllPatients().collectAsState(initial = emptyList())
    val stats by viewModel.statistics.collectAsState()

    var query by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        viewModel.setSearchQuery(query)
    }

    var showPatientSheet by remember { mutableStateOf(false) }
    var selectedPatient by remember { mutableStateOf<Patient?>(null) }
    val sheetState = rememberModalBottomSheetState()

    val visitTemplates by viewModel.allVisitTemplates.collectAsState()
    val visitLauncher = rememberVisitTemplateLauncher(
        templates = visitTemplates,
        onNavigate = { _, templateId ->
            navController.navigate("visit_workshop?patientId=0&templateId=$templateId")
        }
    )

    var showGuideOverlay by remember { mutableStateOf(false) }
    val prefsGuide = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    LaunchedEffect(Unit) {
        if (!prefsGuide.getBoolean("first_launch_guide_shown", false)) {
            showGuideOverlay = true
            prefsGuide.edit().putBoolean("first_launch_guide_shown", true).apply()
        }
    }
    LaunchedEffect(showGuideOverlay) {
        if (showGuideOverlay) {
            kotlinx.coroutines.delay(3000)
            showGuideOverlay = false
        }
    }

    val today = remember { Calendar.getInstance() }
    val dateLabel = remember {
        SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINA).format(today.time)
    }
    val lunarLabel = remember(today) {
        LunarCalendarUtil.getFullLabel(context, today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH))
    }

    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var studioName by remember { mutableStateOf(prefs.getString("studio_name", "余庆斋") ?: "余庆斋") }
    var showStudioEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { scope.launch { drawerState.open() } }
                    ) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "打开抽屉",
                                tint = Ochre
                            )
                        }
                        Text(
                            text = studioName,
                            fontSize = 18.sp,
                            color = Ochre,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        IconButton(onClick = { showStudioEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "编辑工作室名称",
                                modifier = Modifier.size(14.dp),
                                tint = SecondaryText
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { BottomNavigationBar(navController, "home") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { visitLauncher.launch(0L) },
                containerColor = Ochre,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = navBarHeight + 24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建初诊", tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lunarLabel,
                        fontSize = 14.sp,
                        color = SecondaryText
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard("患者", stats.first.toString()) { navController.navigate("patients") }
                    StatCard("就诊", stats.second.toString()) { navController.navigate("recent_visits") }
                    StatCard("医案", stats.third.toString()) { navController.navigate("cases") }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.navigate("classic_cases?initialTab=0") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("名家医案") }
                    OutlinedButton(
                        onClick = { navController.navigate("classic_cases?initialTab=1") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("个人医案") }
                }
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("搜索患者姓名或电话", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ochre,
                        focusedLeadingIconColor = Ochre
                    )
                )

                if (query.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (patients.isEmpty()) {
                        Text("无匹配患者", fontSize = 14.sp, color = SecondaryText)
                    } else {
                        Column {
                            patients.take(8).forEach { patient ->
                                PatientSearchItem(patient) {
                                    selectedPatient = patient
                                    showPatientSheet = true
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("最近就诊患者", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { navController.navigate("recent_visits") }) {
                        Text("全部", color = Ochre, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (recentVisits.isEmpty()) {
                    EmptyState("暂无就诊记录")
                } else {
                    recentVisits.take(5).forEach { visit ->
                        val patient = allPatients.find { it.patientId == visit.patientId }
                        SwipeToDeleteRecentVisitItem(
                            visit = visit,
                            patient = patient,
                            onClick = {
                                selectedPatient = patient
                                showPatientSheet = true
                            },
                            onDelete = {
                                viewModel.deleteVisitToRecycleBin(visit)
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { navController.navigate("patients") },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("查看全部患者", color = Ochre)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = navBarHeight + 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { visitLauncher.launch(0L) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("新建初诊", fontSize = 16.sp)
                    }
                    Button(
                        onClick = { navController.navigate("quick_revisit") },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("快速复诊", fontSize = 16.sp)
                    }
                }
            }

            if (showGuideOverlay) {
                GuideOverlay(onDismiss = { showGuideOverlay = false })
            }
        }
    }

    if (showPatientSheet && selectedPatient != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showPatientSheet = false
                selectedPatient = null
            },
            sheetState = sheetState
        ) {
            val patient = selectedPatient!!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    patient.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showPatientSheet = false
                            navController.navigate("patient_detail/${patient.patientId}")
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("查看档案") }
                    Button(
                        onClick = {
                            showPatientSheet = false
                            navController.navigate("visit_workshop?patientId=${patient.patientId}")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                    ) { Text("新建复诊") }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        showPatientSheet = false
                        navController.navigate("patients")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("历史就诊") }
            }
        }
    }

    if (showStudioEditDialog) {
        var input by remember { mutableStateOf(studioName) }
        AlertDialog(
            onDismissRequest = { showStudioEditDialog = false },
            title = { Text("编辑工作室名称") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    label = { Text("工作室名称") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newName = input.trim().ifBlank { "余庆斋" }
                        studioName = newName
                        prefs.edit().putString("studio_name", newName).apply()
                        showStudioEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showStudioEditDialog = false }) { Text("取消") }
            }
        )
    }

}

@Composable
fun StatCard(label: String, value: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 80.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = RicePaper)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = Ochre)
            Text(label, fontSize = 14.sp)
        }
    }
}

@Composable
private fun PatientSearchItem(patient: Patient, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${patient.name}  ${patient.gender}  ${DateUtil.calculateAge(patient.birthDate)}岁",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    "电话：${patient.phone.ifBlank { "未填写" }}",
                    fontSize = 13.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color.Gray
            )
        }
    }
}

@Composable
private fun SwipeToDeleteRecentVisitItem(
    visit: Visit,
    patient: Patient?,
    onClick: () -> Unit,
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
        RecentVisitItem(
            visit = visit,
            patient = patient,
            onClick = onClick,
            modifier = Modifier.offset { androidx.compose.ui.unit.IntOffset(offsetX.value.toInt(), 0) }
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
private fun RecentVisitItem(
    visit: Visit,
    patient: Patient?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${patient?.name?.ifBlank { "未知患者" } ?: "未知患者"}  ${patient?.gender ?: ""}  ${DateUtil.calculateAge(patient?.birthDate ?: 0)}岁",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    DateUtil.formatDate(visit.visitDate),
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
            }
            Text(
                visit.chiefComplaint.ifBlank { "无主诉" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun GuideOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .padding(bottom = 120.dp),
            horizontalAlignment = Alignment.End
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Ochre,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "点击右下角加号开始初诊",
                        fontSize = 16.sp,
                        color = androidx.compose.ui.graphics.Color.DarkGray
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Ochre, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
