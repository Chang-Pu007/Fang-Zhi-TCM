package com.tcm.casebook.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Visit
import com.tcm.casebook.data.model.CaseSection
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.launch

@Composable
fun CaseDetailScreen(navController: NavController, caseId: Long, viewModel: MainViewModel = viewModel()) {
    val cases by viewModel.allCases.collectAsState()
    val case = remember(cases) { cases.find { it.caseId == caseId } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var patientName by remember { mutableStateOf("") }
    var patientId by remember { mutableStateOf(0L) }
    var allPatientVisits by remember { mutableStateOf(listOf<Visit>()) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showAddVisitDialog by remember { mutableStateOf(false) }
    var personalNote by remember { mutableStateOf(case?.personalNote ?: "") }

    LaunchedEffect(case) {
        case?.visitId?.let { vid ->
            val visit = viewModel.repo.getVisit(vid)
            val patient = visit?.patientId?.let { viewModel.repo.getPatient(it) }
            patientName = patient?.name ?: ""
            patientId = patient?.patientId ?: 0L
            if (patientId > 0) {
                allPatientVisits = viewModel.repo.visitDao.getByPatientSync(patientId)
            }
        }
    }

    LaunchedEffect(case?.personalNote) {
        personalNote = case?.personalNote ?: ""
    }

    val associatedVisitIds = remember(case) {
        listOfNotNull(case?.visitId) + JsonUtil.fromJsonList<Long>(case?.visitIdsJson)
    }
    val associatedVisits = remember(allPatientVisits, associatedVisitIds) {
        associatedVisitIds.mapNotNull { id -> allPatientVisits.find { it.visitId == id } }
    }
    val availableVisits = remember(allPatientVisits, associatedVisitIds) {
        allPatientVisits.filter { it.visitId !in associatedVisitIds }
    }

    fun share(uri: android.net.Uri?, mime: String, title: String) {
        uri ?: return
        val share = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(share, title))
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "医案详情",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("case_edit/${case?.visitId ?: 0}/${case?.templateId ?: 0}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.Share, contentDescription = "导出")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("导出 Markdown") },
                                onClick = {
                                    menuExpanded = false
                                    scope.launch {
                                        case?.let { share(viewModel.repo.exportCaseAsMarkdown(it, patientName), "text/markdown", "导出 Markdown") }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("导出纯文本") },
                                onClick = {
                                    menuExpanded = false
                                    scope.launch {
                                        case?.let { share(viewModel.repo.exportCaseAsText(it, patientName), "text/plain", "导出纯文本") }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("导出 Word") },
                                onClick = {
                                    menuExpanded = false
                                    scope.launch {
                                        case?.let { share(viewModel.repo.exportCaseAsDocx(it, patientName), "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "导出 Word") }
                                    }
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        case?.let { c ->
            val sections = remember(c.sections) { JsonUtil.fromJsonList<CaseSection>(c.sections) }
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(c.title.ifBlank { "未命名医案" }, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("难度：${c.difficultyLevel}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Text("更新时间：${DateUtil.formatDateTime(c.updatedAt)}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                sections.forEach { section ->
                    Text(section.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 17.sp)
                    Text(section.content, fontSize = 16.sp, lineHeight = 25.sp)
                    section.annotations.forEach { annotation ->
                        Text(
                            "> 批注：${annotation.text}",
                            fontSize = 14.sp,
                            color = Ochre,
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 多次诊疗记录
                Text("诊疗记录", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 17.sp)
                Spacer(modifier = Modifier.height(8.dp))
                if (associatedVisits.isEmpty()) {
                    Text("暂无关联就诊", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                } else {
                    associatedVisits.forEachIndexed { index, visit ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("第 ${index + 1} 次就诊", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 14.sp, color = Ochre)
                                Text("日期：${DateUtil.formatDate(visit.visitDate)}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
                                Text("主诉：${visit.chiefComplaint.ifBlank { "未填写" }}", fontSize = 14.sp)
                                if (visit.syndromeDifferentiation.isNotBlank()) {
                                    Text("辨证：${visit.syndromeDifferentiation}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showAddVisitDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("+ 关联就诊记录") }

                Spacer(modifier = Modifier.height(16.dp))

                // 个人笔记
                Text("个人笔记", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 17.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = personalNote,
                    onValueChange = {
                        personalNote = it
                        viewModel.updateCase(c.copy(personalNote = it, updatedAt = System.currentTimeMillis()))
                    },
                    placeholder = { Text("记录学习心得、随诊体会...") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        } ?: EmptyState("医案不存在")
    }

    if (showAddVisitDialog) {
        AlertDialog(
            onDismissRequest = { showAddVisitDialog = false },
            title = { Text("关联就诊记录") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (availableVisits.isEmpty()) {
                        Text("该患者没有更多就诊记录可关联。", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                    } else {
                        availableVisits.forEach { visit ->
                            TextButton(
                                onClick = {
                                    val ids = JsonUtil.fromJsonList<Long>(case?.visitIdsJson).toMutableList()
                                    if (visit.visitId !in ids) ids.add(visit.visitId)
                                    case?.let {
                                        viewModel.updateCase(it.copy(visitIdsJson = JsonUtil.toJson(ids), updatedAt = System.currentTimeMillis()))
                                    }
                                    showAddVisitDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${DateUtil.formatDate(visit.visitDate)} · ${visit.chiefComplaint.ifBlank { "无主诉" }}")
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddVisitDialog = false }) { Text("取消") }
            }
        )
    }
}
