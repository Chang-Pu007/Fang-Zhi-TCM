@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil

@Composable
fun QuickRevisitScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val patients by viewModel.patients.collectAsState()
    val visitTemplates by viewModel.allVisitTemplates.collectAsState()
    var query by remember { mutableStateOf("") }

    val revisitTemplateId = remember(visitTemplates) {
        visitTemplates.find { it.name == "复诊简案" && !it.isDeleted }?.templateId
            ?: visitTemplates.find { it.isDefault && !it.isDeleted }?.templateId
            ?: 0L
    }

    LaunchedEffect(query) {
        viewModel.setSearchQuery(query)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "快速复诊 - 选择患者",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("搜索患者姓名或电话") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (patients.isEmpty()) {
                EmptyState("未找到患者")
            } else {
                LazyColumn {
                    items(patients, key = { it.patientId }) { patient ->
                        QuickRevisitPatientItem(
                            patient = patient,
                            onClick = {
                                navController.navigate(
                                    "visit_workshop?patientId=${patient.patientId}&templateId=$revisitTemplateId&followUp=1"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickRevisitPatientItem(patient: Patient, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "${patient.name}  ${patient.gender}  ${patient.age}岁",
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "电话：${patient.phone.ifBlank { "未填写" }}",
                fontSize = 14.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
            Text(
                "最近更新：${DateUtil.formatDate(patient.updatedAt)}",
                fontSize = 12.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
        }
    }
}
