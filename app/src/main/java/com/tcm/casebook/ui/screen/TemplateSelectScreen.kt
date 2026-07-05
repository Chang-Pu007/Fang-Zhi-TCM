package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.MedicalCaseTemplate
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun TemplateSelectScreen(navController: NavController, visitId: Long, viewModel: MainViewModel = viewModel()) {
    val templates by viewModel.allTemplates.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "选择医案模板",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("template_manager") }) {
                        Icon(Icons.Default.Settings, contentDescription = "管理模板")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (templates.isEmpty()) {
                EmptyState("暂无可用模板")
            } else {
                LazyColumn {
                    items(templates.filter { !it.isDeleted }, key = { it.templateId }) { template ->
                        TemplateSelectItem(template) {
                            navController.navigate("case_edit/$visitId/${template.templateId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TemplateSelectItem(template: MedicalCaseTemplate, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(template.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 18.sp)
                Text("来源：${template.sourceType}${if (template.isDefault) "  ·  默认" else ""}", fontSize = 13.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
            Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Ochre)) {
                Text("使用")
            }
        }
    }
}
