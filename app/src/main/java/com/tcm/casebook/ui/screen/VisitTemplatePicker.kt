@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.VisitTemplate
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.util.CustomPrefs

/**
 * 就诊模板选择对话框。
 * - 默认选中上次使用的模板（或默认模板）
 * - 提供“记住选择”开关，开启后下次不再弹出
 */
@Composable
fun VisitTemplatePickerDialog(
    templates: List<VisitTemplate>,
    defaultTemplateId: Long = 0L,
    patientId: Long = 0L,
    onDismiss: () -> Unit,
    onConfirm: (VisitTemplate, rememberChoice: Boolean) -> Unit
) {
    val context = LocalContext.current
    val lastId = remember {
        if (defaultTemplateId > 0) defaultTemplateId else CustomPrefs.getLastVisitTemplateId(context)
    }
    var selected by remember {
        mutableStateOf(
            templates.find { it.templateId == lastId && !it.isDeleted }
                ?: templates.find { it.isDefault && !it.isDeleted }
                ?: templates.firstOrNull { !it.isDeleted }
        )
    }
    var rememberChoice by remember { mutableStateOf(CustomPrefs.isRememberVisitTemplate(context)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择就诊模板") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                Text(
                    "选择后将按模板模块配置渲染就诊页面",
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn {
                    items(templates.filter { !it.isDeleted }, key = { it.templateId }) { template ->
                        val isSelected = selected?.templateId == template.templateId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { selected = template },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) androidx.compose.ui.graphics.Color(0xFFFFF5E6)
                                else androidx.compose.ui.graphics.Color.White
                            ),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Ochre) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        template.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isSelected) Ochre else androidx.compose.ui.graphics.Color.Black
                                    )
                                    Text(
                                        "${template.category} · ${if (template.mode == "minimal") "极简" else "完整"}模式",
                                        fontSize = 12.sp,
                                        color = androidx.compose.ui.graphics.Color.Gray
                                    )
                                    if (template.description.isNotBlank()) {
                                        Text(
                                            template.description,
                                            fontSize = 12.sp,
                                            color = androidx.compose.ui.graphics.Color.Gray,
                                            maxLines = 2
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "已选",
                                        tint = Ochre
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(
                        checked = rememberChoice,
                        onCheckedChange = { rememberChoice = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("记住选择，下次不再询问", fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selected?.let { onConfirm(it, rememberChoice) }
                },
                enabled = selected != null,
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/**
 * 启动就诊的便捷函数：根据是否“记住选择”决定直接跳转或弹出选择对话框。
 */
@Composable
fun rememberVisitTemplateLauncher(
    templates: List<VisitTemplate>,
    onNavigate: (patientId: Long, templateId: Long) -> Unit
): VisitTemplateLauncher {
    val context = LocalContext.current
    var pendingPatientId by remember { mutableStateOf<Long?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val launcher = remember {
        VisitTemplateLauncher { patientId ->
            val rememberChoice = CustomPrefs.isRememberVisitTemplate(context)
            val lastId = CustomPrefs.getLastVisitTemplateId(context)
            val exists = templates.any { it.templateId == lastId && !it.isDeleted }
            if (rememberChoice && lastId > 0 && exists) {
                onNavigate(patientId, lastId)
            } else {
                pendingPatientId = patientId
                showDialog = true
            }
        }
    }

    if (showDialog && pendingPatientId != null) {
        VisitTemplatePickerDialog(
            templates = templates,
            patientId = pendingPatientId ?: 0L,
            onDismiss = {
                showDialog = false
                pendingPatientId = null
            },
            onConfirm = { template, rememberChoice ->
                CustomPrefs.setLastVisitTemplateId(context, template.templateId)
                CustomPrefs.setRememberVisitTemplate(context, rememberChoice)
                showDialog = false
                pendingPatientId?.let { onNavigate(it, template.templateId) }
                pendingPatientId = null
            }
        )
    }

    return launcher
}

class VisitTemplateLauncher(
    private val launchFn: (patientId: Long) -> Unit
) {
    fun launch(patientId: Long) = launchFn(patientId)
}
