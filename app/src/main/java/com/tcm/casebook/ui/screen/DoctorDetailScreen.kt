@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.FamousDoctorCase
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun DoctorDetailScreen(
    navController: NavController,
    doctorName: String,
    viewModel: MainViewModel = viewModel()
) {
    val cases by viewModel.allFamousDoctorCases.collectAsState()
    val doctorCases = remember(cases, doctorName) {
        cases.filter { it.doctorName == doctorName }
    }

    // 按疾病/症状分类排序：以 symptoms 首项或 title 作为分类键
    val grouped = remember(doctorCases) {
        doctorCases.groupBy { case ->
            case.symptoms.split(",", "，", "、").firstOrNull { it.isNotBlank() }?.trim()
                ?: case.title.ifBlank { "未分类" }
        }.toSortedMap()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = doctorName,
                subtitle = "按疾病分类",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            if (doctorCases.isEmpty()) {
                EmptyState("该医家暂无医案")
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    grouped.forEach { (disease, list) ->
                        item(key = disease) {
                            Text(
                                text = disease,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ochre,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        items(list, key = { it.caseId }) { case ->
                            DoctorCaseItem(case = case, navController = navController)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorCaseItem(
    case: FamousDoctorCase,
    navController: NavController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { navController.navigate("famous_case_detail/${case.caseId}") },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    case.title.ifBlank { "未命名医案" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "症状：${case.symptoms}",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1
                )
                if (case.prescriptionName.isNotBlank()) {
                    Text(
                        "处方：${case.prescriptionName}",
                        fontSize = 13.sp,
                        color = Ochre,
                        maxLines = 1
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}
