@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.RecycleBinItem
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil

@Composable
fun RecycleBinScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val tabs = listOf(
        "patient" to "患者",
        "visit" to "就诊记录",
        "case" to "医案",
        "famous_doctor_case" to "名医医案",
        "formula" to "方笺",
        "herb" to "中药",
        "patent" to "中成药",
        "tag" to "标签"
    )
    var selectedTab by remember { mutableIntStateOf(0) }
    val navBarHeight = LocalNavBarHeight.current

    LaunchedEffect(Unit) {
        viewModel.clearExpiredRecycleBin()
    }

    val items by viewModel.repo.getRecycleBinItems(tabs[selectedTab].first).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            AppTopBar(
                title = "回收站",
                subtitle = "30天后自动清理",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, (_, label) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, fontSize = 13.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (items.isEmpty()) {
                EmptyState("暂无${tabs[selectedTab].second}回收记录")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = navBarHeight + 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { it.id }) { item ->
                        RecycleBinItemCard(
                            item = item,
                            onRestore = { viewModel.restoreRecycleBinItem(item) },
                            onDelete = { viewModel.permanentlyDeleteRecycleBinItem(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecycleBinItemCard(
    item: RecycleBinItem,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.DarkGray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "删除时间：${DateUtil.formatDateTime(item.deletedAt)}",
                fontSize = 13.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Ochre
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("恢复", color = Ochre)
                }
                OutlinedButton(
                    onClick = { showConfirmDelete = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = WarningRed
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("彻底删除", color = WarningRed)
                }
            }
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("彻底删除") },
            text = { Text("此操作不可恢复，是否彻底删除「${item.name}」？") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showConfirmDelete = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("彻底删除") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text("取消") }
            }
        )
    }
}
