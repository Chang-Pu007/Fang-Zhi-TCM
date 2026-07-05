package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.MedicalCase
import com.tcm.casebook.data.entity.Visit
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil

@Composable
fun CaseLibraryScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val cases by viewModel.allCases.collectAsState()
    val visits by viewModel.recentVisits.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "医案文库") },
        bottomBar = { BottomNavigationBar(navController, "cases") }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (cases.isEmpty()) {
                EmptyState("暂无医案。在就诊记录中可升级为医案。")
            } else {
                LazyColumn {
                    items(cases, key = { it.caseId }) { case ->
                        val visit = visits.find { it.visitId == case.visitId }
                        CaseItem(navController, case, visit)
                    }
                }
            }
        }
    }
}

@Composable
fun CaseItem(navController: NavController, case: MedicalCase, visit: Visit?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { navController.navigate("case_detail/${case.caseId}") },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(case.title.ifBlank { "未命名医案" }, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text("日期：${DateUtil.formatDate(visit?.visitDate ?: case.createdAt)}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
            Text("辨证：${visit?.syndromeDifferentiation?.ifBlank { "未填写" } ?: ""}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
        }
    }
}
