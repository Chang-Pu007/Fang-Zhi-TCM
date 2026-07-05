@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.data.entity.Visit
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import kotlinx.coroutines.launch

@Composable
fun RecentVisitsScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val recentVisits by viewModel.recentVisits.collectAsState()
    val allPatients by viewModel.repo.getAllPatients().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            AppTopBar(
                title = "最近就诊列表",
                onBack = { navController.popBackStack() }
            )
        },
        bottomBar = { BottomNavigationBar(navController, "recent_visits") }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            if (recentVisits.isEmpty()) {
                EmptyState("暂无就诊记录")
            } else {
                LazyColumn {
                    items(recentVisits, key = { it.visitId }) { visit ->
                        val patient = allPatients.find { it.patientId == visit.patientId }
                        SwipeToDeleteVisitItem(
                            visit = visit,
                            patient = patient,
                            onClick = {
                                navController.navigate("visit_workshop?visitId=${visit.visitId}")
                            },
                            onDelete = {
                                viewModel.deleteVisitToRecycleBin(visit)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToDeleteVisitItem(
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
        VisitListItem(
            visit = visit,
            patient = patient,
            onClick = onClick,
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
private fun VisitListItem(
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${patient?.name?.ifBlank { "未知患者" } ?: "未知患者"}  ${patient?.gender ?: ""}  ${DateUtil.calculateAge(patient?.birthDate ?: 0)}岁",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                AssistChip(
                    onClick = { },
                    label = { Text(visit.visitType, fontSize = 12.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = Ochre,
                        containerColor = Ochre.copy(alpha = 0.1f)
                    )
                )
            }
            Text(
                visit.chiefComplaint.ifBlank { "无主诉" },
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "辨证：${visit.syndromeDifferentiation.ifBlank { "未填写" }} · ${DateUtil.formatDateTime(visit.visitDate)}",
                fontSize = 12.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
        }
    }
}
