@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.CustomGroup
import com.tcm.casebook.data.entity.MedicalCaseTemplate
import com.tcm.casebook.data.entity.PatientFieldConfig
import com.tcm.casebook.data.entity.VisitTemplate
import com.tcm.casebook.data.model.TemplateGroup
import com.tcm.casebook.data.model.VisitModuleConfig
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.ChoiceChip
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.LabeledTextField
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun TemplateManagerScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val tabs = listOf("就诊模板", "医案模板", "患者档案模板")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "模板工坊",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, fontSize = 13.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            when (selectedTab) {
                0 -> VisitTemplateManager(viewModel)
                1 -> MedicalCaseTemplateManager(viewModel)
                2 -> PatientFieldConfigManager(viewModel)
            }
        }
    }
}

// ==================== 就诊模板 ====================

@Composable
private fun VisitTemplateManager(viewModel: MainViewModel) {
    val templates by viewModel.allVisitTemplates.collectAsState()

    var showEditDialog by remember { mutableStateOf<VisitTemplate?>(null) }
    var showDeleteDialog by remember { mutableStateOf<VisitTemplate?>(null) }
    var showModuleConfig by remember { mutableStateOf<VisitTemplate?>(null) }
    var showCustomGroups by remember { mutableStateOf<VisitTemplate?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            val visibleTemplates = templates.filter { !it.isDeleted }
            if (visibleTemplates.isEmpty()) {
                EmptyState("暂无就诊模板，点击右下角新增")
            } else {
                LazyColumn {
                    items(visibleTemplates, key = { it.templateId }) { template ->
                        VisitTemplateItem(
                            template = template,
                            onEdit = { showEditDialog = it },
                            onDelete = { showDeleteDialog = it },
                            onSetDefault = { viewModel.setDefaultVisitTemplate(it.templateId) },
                            onModules = { showModuleConfig = it },
                            onCustomGroups = { showCustomGroups = it }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showEditDialog = VisitTemplate() },
            containerColor = Ochre,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Icon(Icons.Default.Add, contentDescription = "新增模板")
        }
    }

    showEditDialog?.let { template ->
        VisitTemplateEditDialog(
            template = template,
            onDismiss = { showEditDialog = null },
            onSave = { updated ->
                viewModel.saveVisitTemplate(updated) { showEditDialog = null }
            }
        )
    }

    showDeleteDialog?.let { template ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("确认删除") },
            text = { Text("删除就诊模板“${template.name}”？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVisitTemplate(template)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("取消") } }
        )
    }

    showModuleConfig?.let { template ->
        ModuleConfigPage(
            template = template,
            onDismiss = { showModuleConfig = null },
            onSave = { updated ->
                viewModel.updateVisitTemplate(updated)
                showModuleConfig = null
            }
        )
    }

    showCustomGroups?.let { template ->
        CustomGroupPage(
            template = template,
            viewModel = viewModel,
            onDismiss = { showCustomGroups = null }
        )
    }
}

@Composable
private fun VisitTemplateItem(
    template: VisitTemplate,
    onEdit: (VisitTemplate) -> Unit,
    onDelete: (VisitTemplate) -> Unit,
    onSetDefault: (VisitTemplate) -> Unit,
    onModules: (VisitTemplate) -> Unit,
    onCustomGroups: (VisitTemplate) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        template.name,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        "${template.category} · ${template.mode}模式" +
                            if (template.isDefault) " · 默认" else "",
                        fontSize = 12.sp,
                        color = androidx.compose.ui.graphics.Color.Gray
                    )
                    if (template.description.isNotBlank()) {
                        Text(
                            template.description,
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.Gray,
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
                if (!template.isDefault) {
                    TextButton(onClick = { onSetDefault(template) }) { Text("默认") }
                }
                IconButton(onClick = { onEdit(template) }) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑")
                }
                IconButton(onClick = { onDelete(template) }) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", tint = WarningRed)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onModules(template) },
                    modifier = Modifier.weight(1f)
                ) { Text("模块配置") }
                OutlinedButton(
                    onClick = { onCustomGroups(template) },
                    modifier = Modifier.weight(1f)
                ) { Text("自定义分组") }
            }
        }
    }
}

@Composable
private fun VisitTemplateEditDialog(
    template: VisitTemplate,
    onDismiss: () -> Unit,
    onSave: (VisitTemplate) -> Unit
) {
    var name by remember { mutableStateOf(template.name) }
    var description by remember { mutableStateOf(template.description) }
    var category by remember { mutableStateOf(template.category) }
    var mode by remember { mutableStateOf(template.mode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (template.templateId == 0L) "新增就诊模板" else "编辑就诊模板") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                LabeledTextField(value = name, onValueChange = { name = it }, label = "模板名称")
                Spacer(modifier = Modifier.height(8.dp))
                LabeledTextField(value = description, onValueChange = { description = it }, label = "描述")
                Spacer(modifier = Modifier.height(8.dp))
                LabeledTextField(value = category, onValueChange = { category = it }, label = "分类")
                Spacer(modifier = Modifier.height(8.dp))
                Text("默认渲染模式", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Row {
                    listOf("minimal" to "极简", "complete" to "完整").forEach { (value, label) ->
                        ChoiceChip(
                            text = label,
                            selected = mode == value,
                            onClick = { mode = value }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        template.copy(
                            name = name.trim(),
                            description = description.trim(),
                            category = category.trim().ifBlank { "自定义" },
                            mode = mode,
                            sourceType = template.sourceType.ifBlank { "自定义" }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

// ==================== 模块配置（开关 + 真正拖拽排序） ====================

@Composable
private fun ModuleConfigPage(
    template: VisitTemplate,
    onDismiss: () -> Unit,
    onSave: (VisitTemplate) -> Unit
) {
    val allBuiltInModules = remember {
        listOf(
            VisitModuleConfig("patient_info", "患者信息"),
            VisitModuleConfig("patient_symptoms", "患者症候", enabled = false, showInMinimal = false),
            VisitModuleConfig("chief_complaint", "主诉与症候"),
            VisitModuleConfig("inspection", "望诊"),
            VisitModuleConfig("auscultation", "闻诊"),
            VisitModuleConfig("inquiry", "问诊"),
            VisitModuleConfig("palpation", "切诊"),
            VisitModuleConfig("syndrome", "辨证"),
            VisitModuleConfig("prescription", "处方"),
            VisitModuleConfig("notes", "按语与附件"),
            VisitModuleConfig("preview", "医案总览预览")
        )
    }
    var modules by remember(template) {
        val saved = JsonUtil.fromJsonList<VisitModuleConfig>(template.moduleConfigJson)
        val savedMap = saved.associateBy { it.moduleId }
        mutableStateOf(
            allBuiltInModules.map { base ->
                savedMap[base.moduleId]?.copy(name = base.name)
                    ?: base.copy()
            }
        )
    }

    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    // 每项近似高度（包含 padding），用于估算跨越位置
    val itemHeightPx = remember { 68f }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("模块配置") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            ) {
                Text(
                    "开关：是否显示；极简：极简模式下是否显示。长按拖拽图标可调整顺序。患者信息不可关闭。",
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn {
                    items(modules.size, key = { modules[it].moduleId }) { index ->
                        val module = modules[index]
                        val isDragging = draggingItemIndex == index
                        val isPatientInfo = module.moduleId == "patient_info"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationY = dragOffset
                                        alpha = 0.9f
                                        shadowElevation = 16f
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDragging) androidx.compose.ui.graphics.Color(0xFFFFF5E6)
                                else androidx.compose.ui.graphics.Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = "排序",
                                    tint = androidx.compose.ui.graphics.Color.Gray,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .pointerInput(Unit) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    draggingItemIndex = index
                                                    dragOffset = 0f
                                                },
                                                onDragEnd = {
                                                    draggingItemIndex = null
                                                    dragOffset = 0f
                                                },
                                                onDragCancel = {
                                                    draggingItemIndex = null
                                                    dragOffset = 0f
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffset += dragAmount.y
                                                    val current = draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                                                    val target = current + (dragOffset / itemHeightPx).toInt()
                                                    when {
                                                        target < 0 -> dragOffset = -current * itemHeightPx
                                                        target >= modules.size -> dragOffset = (modules.size - 1 - current) * itemHeightPx
                                                        target != current -> {
                                                            val clamped = target.coerceIn(0, modules.size - 1)
                                                            modules = modules.toMutableList().apply {
                                                                val item = removeAt(current)
                                                                add(clamped, item)
                                                            }
                                                            dragOffset = 0f
                                                            draggingItemIndex = clamped
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(module.name, fontSize = 15.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("开关", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                                    Switch(
                                        checked = module.enabled,
                                        onCheckedChange = {
                                            if (!isPatientInfo) {
                                                modules = modules.toMutableList()
                                                    .apply { set(index, module.copy(enabled = it)) }
                                            }
                                        },
                                        enabled = !isPatientInfo
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("极简", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                                    Switch(
                                        checked = module.showInMinimal,
                                        onCheckedChange = {
                                            modules = modules.toMutableList()
                                                .apply { set(index, module.copy(showInMinimal = it)) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sorted = modules.mapIndexed { i, m -> m.copy(sort = i) }
                    onSave(template.copy(moduleConfigJson = JsonUtil.toJson(sorted)))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

// 自定义分组扩展字段（标签选项等）
@kotlinx.serialization.Serializable
data class CustomGroupFields(
    val tagOptions: List<String> = emptyList()
)

// ==================== 自定义分组 ====================

@Composable
private fun CustomGroupPage(
    template: VisitTemplate,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val groups by viewModel.allCustomGroups.collectAsState()
    val templateGroups = groups.filter { it.templateId == template.templateId && !it.isDeleted }

    var showEdit by remember { mutableStateOf<CustomGroup?>(null) }
    var showDelete by remember { mutableStateOf<CustomGroup?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("自定义分组") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                Text(
                    "自定义分组支持文本/数字/日期/标签/图片输入，将在就诊页面按配置渲染。",
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (templateGroups.isEmpty()) {
                    EmptyState("暂无自定义分组")
                } else {
                    LazyColumn {
                        items(templateGroups, key = { it.groupId }) { group ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { showEdit = group },
                                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(group.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                        Text(
                                            "类型：${inputTypeLabel(group.inputType)}  ${if (group.isRequired) "· 必填" else ""}  ${if (group.showInSummary) "· 摘要" else ""}",
                                            fontSize = 12.sp,
                                            color = androidx.compose.ui.graphics.Color.Gray
                                        )
                                        if (group.hint.isNotBlank()) {
                                            Text(group.hint, fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                                        }
                                    }
                                    IconButton(onClick = { showDelete = group }) {
                                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = WarningRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { showEdit = CustomGroup(templateId = template.templateId) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
            ) { Text("新增") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )

    showEdit?.let { group ->
        CustomGroupEditDialog(
            group = group,
            onDismiss = { showEdit = null },
            onSave = { updated ->
                viewModel.saveCustomGroup(updated) { showEdit = null }
            }
        )
    }

    showDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { showDelete = null },
            title = { Text("确认删除") },
            text = { Text("删除自定义分组“${group.name}”？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomGroup(group)
                        showDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { showDelete = null }) { Text("取消") } }
        )
    }
}

private fun inputTypeLabel(type: String): String = when (type) {
    "number" -> "数字"
    "date" -> "日期"
    "tag" -> "标签"
    "image" -> "图片"
    else -> "文本"
}

@Composable
private fun CustomGroupEditDialog(
    group: CustomGroup,
    onDismiss: () -> Unit,
    onSave: (CustomGroup) -> Unit
) {
    var name by remember { mutableStateOf(group.name) }
    var hint by remember { mutableStateOf(group.hint) }
    var inputType by remember { mutableStateOf(group.inputType) }
    var isRequired by remember { mutableStateOf(group.isRequired) }
    var showInSummary by remember { mutableStateOf(group.showInSummary) }
    val fields = remember(group) {
        JsonUtil.fromJson(group.fieldsJson, CustomGroupFields())
    }
    var optionsText by remember { mutableStateOf(fields.tagOptions.joinToString("、")) }

    val typeOptions = listOf(
        "text" to "文本",
        "number" to "数字",
        "date" to "日期",
        "tag" to "标签",
        "image" to "图片"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (group.groupId == 0L) "新增自定义分组" else "编辑自定义分组") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                LabeledTextField(value = name, onValueChange = { name = it }, label = "分组名称")
                Spacer(modifier = Modifier.height(8.dp))
                LabeledTextField(value = hint, onValueChange = { hint = it }, label = "输入提示")
                Spacer(modifier = Modifier.height(12.dp))
                Text("输入类型", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Row(modifier = Modifier.fillMaxWidth()) {
                    typeOptions.forEach { (value, label) ->
                        ChoiceChip(
                            text = label,
                            selected = inputType == value,
                            onClick = { inputType = value }
                        )
                    }
                }
                if (inputType == "tag") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = optionsText,
                        onValueChange = { optionsText = it },
                        label = { Text("标签选项（用“、”分隔）") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = isRequired, onCheckedChange = { isRequired = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("必填")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = showInSummary, onCheckedChange = { showInSummary = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("显示在就诊摘要")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val options = optionsText.split("、", ",", "；", ";")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    onSave(
                        group.copy(
                            name = name.trim(),
                            hint = hint.trim(),
                            inputType = inputType,
                            isRequired = isRequired,
                            showInSummary = showInSummary,
                            fieldsJson = JsonUtil.toJson(CustomGroupFields(tagOptions = options)),
                            moduleId = group.moduleId.ifBlank { "custom_${UUID.randomUUID().toString().take(8)}" },
                            sourceType = group.sourceType.ifBlank { "自定义" }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

// ==================== 医案模板（原就诊模板逻辑保留） ====================

@Composable
private fun MedicalCaseTemplateManager(viewModel: MainViewModel) {
    val templates by viewModel.allTemplates.collectAsState()
    val scope = rememberCoroutineScope()

    var showEditDialog by remember { mutableStateOf<MedicalCaseTemplate?>(null) }
    var showDeleteDialog by remember { mutableStateOf<MedicalCaseTemplate?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            val visibleTemplates = templates.filter { !it.isDeleted }
            if (visibleTemplates.isEmpty()) {
                EmptyState("暂无医案模板")
            } else {
                LazyColumn {
                    items(visibleTemplates, key = { it.templateId }) { template ->
                        TemplateManagerItem(
                            template = template,
                            onEdit = { showEditDialog = it },
                            onDelete = { showDeleteDialog = it },
                            onSetDefault = {
                                scope.launch { viewModel.repo.setDefaultTemplate(it.templateId) }
                            }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showEditDialog = MedicalCaseTemplate() },
            containerColor = Ochre,
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Icon(Icons.Default.Add, contentDescription = "新增模板")
        }
    }

    showEditDialog?.let { template ->
        TemplateEditDialog(
            template = template,
            onDismiss = { showEditDialog = null },
            onSave = { updated ->
                scope.launch {
                    if (template.sourceType == "预置" && template.templateId != 0L) {
                        viewModel.repo.softDeleteTemplate(template.templateId)
                        viewModel.repo.saveTemplate(updated.copy(templateId = 0, sourceType = "自定义", presetId = template.templateId))
                    } else {
                        viewModel.repo.saveTemplate(updated)
                    }
                    showEditDialog = null
                }
            }
        )
    }

    showDeleteDialog?.let { template ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("确认删除") },
            text = { Text("删除模板“${template.name}”？") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            if (template.sourceType == "预置") {
                                viewModel.repo.softDeleteTemplate(template.templateId)
                            } else {
                                viewModel.repo.deleteTemplate(template)
                            }
                            showDeleteDialog = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("取消") } }
        )
    }
}

@Composable
fun TemplateManagerItem(
    template: MedicalCaseTemplate,
    onEdit: (MedicalCaseTemplate) -> Unit,
    onDelete: (MedicalCaseTemplate) -> Unit,
    onSetDefault: (MedicalCaseTemplate) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    template.name,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    "来源：${template.sourceType}${if (template.isDefault) "  ·  默认" else ""}",
                    fontSize = 13.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
            }
            if (!template.isDefault) {
                TextButton(onClick = { onSetDefault(template) }) { Text("设为默认") }
            }
            IconButton(onClick = { onEdit(template) }) {
                Icon(Icons.Default.Edit, contentDescription = "编辑")
            }
            IconButton(onClick = { onDelete(template) }) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = WarningRed)
            }
        }
    }
}

@Composable
fun TemplateEditDialog(
    template: MedicalCaseTemplate,
    onDismiss: () -> Unit,
    onSave: (MedicalCaseTemplate) -> Unit
) {
    var name by remember { mutableStateOf(template.name) }
    var groupsJson by remember { mutableStateOf(template.groups) }
    var isDefault by remember { mutableStateOf(template.isDefault) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (template.templateId == 0L) "新增模板" else "编辑模板") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                LabeledTextField(value = name, onValueChange = { name = it }, label = "模板名称")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = groupsJson,
                    onValueChange = { groupsJson = it },
                    label = { Text("分组 JSON") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 8,
                    maxLines = 12
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("示例：", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Text(
                    "[{\"groupId\":\"g1\",\"name\":\"主诉\",\"type\":\"text\",\"sort\":0,\"hint\":\"\"}]",
                    fontSize = 11.sp,
                    color = androidx.compose.ui.graphics.Color.Gray,
                    lineHeight = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = isDefault, onCheckedChange = { isDefault = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("设为默认模板")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalJson = groupsJson.ifBlank {
                        JsonUtil.toJson(
                            listOf(
                                TemplateGroup(
                                    groupId = UUID.randomUUID().toString(),
                                    name = "正文",
                                    type = "text",
                                    sort = 0
                                )
                            )
                        )
                    }
                    onSave(
                        template.copy(
                            name = name,
                            groups = finalJson,
                            isDefault = isDefault,
                            sourceType = template.sourceType.ifBlank { "自定义" }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

// ==================== 患者档案模板 ====================

@Composable
private fun PatientFieldConfigManager(viewModel: MainViewModel) {
    val fieldConfigs by viewModel.patientFieldConfigs.collectAsState()

    var showEditDialog by remember { mutableStateOf<PatientFieldConfig?>(null) }
    var showDeleteDialog by remember { mutableStateOf<PatientFieldConfig?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            Text("提示：系统预设字段不建议删除，可新增自定义字段并配置显示摘要。", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            if (fieldConfigs.isEmpty()) {
                EmptyState("暂无字段配置")
            } else {
                LazyColumn {
                    items(fieldConfigs.sortedBy { it.sortOrder }, key = { it.id }) { config ->
                        FieldConfigItem(
                            config = config,
                            onEdit = { showEditDialog = it },
                            onDelete = { showDeleteDialog = it }
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.align(Alignment.BottomEnd)) {
            FloatingActionButton(
                onClick = { showEditDialog = PatientFieldConfig() },
                containerColor = Ochre
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增字段")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FloatingActionButton(
                onClick = { viewModel.resetPatientFieldConfigs() },
                containerColor = androidx.compose.ui.graphics.Color.Gray
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "恢复默认")
            }
        }
    }

    showEditDialog?.let { config ->
        FieldConfigEditDialog(
            config = config,
            existing = fieldConfigs,
            onDismiss = { showEditDialog = null },
            onSave = { updated ->
                if (config.id == 0L) {
                    viewModel.savePatientFieldConfig(updated.copy(sortOrder = fieldConfigs.size))
                } else {
                    viewModel.updatePatientFieldConfig(updated)
                }
                showEditDialog = null
            }
        )
    }

    showDeleteDialog?.let { config ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("确认删除") },
            text = { Text("删除字段“${config.fieldName}”？相关历史数据将不再显示。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePatientFieldConfig(config)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun FieldConfigItem(
    config: PatientFieldConfig,
    onEdit: (PatientFieldConfig) -> Unit,
    onDelete: (PatientFieldConfig) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onEdit(config) },
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    config.fieldName,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "类型：${config.fieldType}  ${if (config.isRequired) "· 必填" else ""}  ${if (config.showInSummary) "· 摘要" else ""}",
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray
                )
            }
            IconButton(onClick = { onDelete(config) }) {
                Icon(Icons.Default.Delete, contentDescription = "删除", tint = WarningRed)
            }
        }
    }
}

@Composable
private fun FieldConfigEditDialog(
    config: PatientFieldConfig,
    existing: List<PatientFieldConfig>,
    onDismiss: () -> Unit,
    onSave: (PatientFieldConfig) -> Unit
) {
    var fieldName by remember { mutableStateOf(config.fieldName) }
    var fieldType by remember { mutableStateOf(config.fieldType) }
    var isRequired by remember { mutableStateOf(config.isRequired) }
    var showInSummary by remember { mutableStateOf(config.showInSummary) }
    var optionsText by remember { mutableStateOf(config.optionsJson.let { JsonUtil.fromJson(it, emptyList<String>()) }.joinToString("、")) }
    var category by remember { mutableStateOf(config.category) }

    val typeOptions = listOf("text", "textarea", "number", "date", "single_tag", "multi_tag", "switch")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (config.id == 0L) "新增字段" else "编辑字段") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = fieldName,
                    onValueChange = { fieldName = it },
                    label = { Text("字段名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = config.id == 0L || !isBuiltinField(fieldName)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("字段类型", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                Row(modifier = Modifier.fillMaxWidth()) {
                    typeOptions.forEach { type ->
                        ChoiceChip(
                            text = type,
                            selected = fieldType == type,
                            onClick = { fieldType = type }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = optionsText,
                    onValueChange = { optionsText = it },
                    label = { Text("可选项（单选/多选标签用，用“、”分隔）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("分组") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = isRequired, onCheckedChange = { isRequired = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("必填")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = showInSummary, onCheckedChange = { showInSummary = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("显示在患者列表摘要")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val options = optionsText.split("、", ",", "；", ";")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    onSave(
                        config.copy(
                            fieldName = fieldName.trim(),
                            fieldType = fieldType,
                            isRequired = isRequired,
                            showInSummary = showInSummary,
                            optionsJson = JsonUtil.toJson(options),
                            category = category.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = fieldName.isNotBlank() && (config.id != 0L || existing.none { it.fieldName == fieldName.trim() })
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
