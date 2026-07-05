@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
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
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun DoctorsScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val doctors by viewModel.famousDoctorDoctors.collectAsState()
    val cases by viewModel.allFamousDoctorCases.collectAsState()

    val doctorCaseCounts = remember(doctors, cases) {
        doctors.associateWith { doctor -> cases.count { it.doctorName == doctor } }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "医家列表",
                subtitle = "按医家查看全部医案",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            if (doctors.isEmpty()) {
                EmptyState("暂无名医数据")
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(doctors, key = { it }) { doctor ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { navController.navigate("doctor_detail/${doctor}") },
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = com.tcm.casebook.ui.theme.Ochre,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doctor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("${doctorCaseCounts[doctor] ?: 0} 则医案", fontSize = 13.sp, color = Color.Gray)
                                }
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
