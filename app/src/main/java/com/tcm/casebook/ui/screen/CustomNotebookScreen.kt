package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.CustomNotebookItem
import com.tcm.casebook.data.entity.KnowledgeModule
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil

@Composable
fun CustomNotebookScreen(
    navController: NavController,
    moduleId: Long,
    viewModel: MainViewModel = viewModel()
) {
    var module by remember { mutableStateOf<KnowledgeModule?>(null) }
    val items by viewModel.repo.getCustomNotebookItems(moduleId).collectAsState(initial = emptyList())

    LaunchedEffect(moduleId) {
        module = viewModel.repo.getKnowledgeModule(moduleId)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = module?.name ?: "笔记本",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("notebook_edit/0?moduleId=$moduleId") },
                containerColor = Ochre
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增笔记", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (items.isEmpty()) {
                EmptyState("暂无笔记")
            } else {
                LazyColumn {
                    items(items, key = { it.itemId }) { item ->
                        NotebookItemCard(item) {
                            navController.navigate("notebook_edit/${item.itemId}?moduleId=$moduleId")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotebookItemCard(item: CustomNotebookItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                item.title.ifBlank { "无标题" },
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                item.content.take(20),
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                DateUtil.formatDateTime(item.updatedAt),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
