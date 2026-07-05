@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalPermissionsApi::class, ExperimentalFoundationApi::class)

package com.tcm.casebook.ui.screen

import android.Manifest
import android.app.DatePickerDialog
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.tcm.casebook.data.entity.Formula
import com.tcm.casebook.data.entity.PatentMedicine
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.data.model.*
import com.tcm.casebook.data.entity.VisitTemplate
import com.tcm.casebook.data.entity.CustomGroup
import com.tcm.casebook.ui.component.*
import com.tcm.casebook.ui.theme.CardBorder
import com.tcm.casebook.ui.theme.CinnabarRed
import com.tcm.casebook.ui.theme.DarkText
import com.tcm.casebook.ui.theme.IndigoBlue
import com.tcm.casebook.ui.theme.OcherBrown
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.RicePaperWarm
import com.tcm.casebook.ui.theme.TonguePink
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.ui.viewmodel.VisitViewModel
import com.tcm.casebook.util.CustomPrefs
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.*

private enum class SyndromeCategoryMeta(val title: String, val category: String, val color: String) {
    BaGang("八纲辨证", "syndrome_bagang", "#E8B86D"),
    ZangFu("五脏六腑辨证", "syndrome_zangfu", "#8FBC8F"),
    ShangHan("伤寒六经辨证", "syndrome_shanghan", "#87CEEB"),
    SanJiao("三焦辨证", "syndrome_sanjiao", "#DDA0DD")
}

@Composable
fun VisitWorkshopScreen(
    navController: NavController,
    visitId: Long = 0,
    patientId: Long = 0,
    templateId: Long = 0,
    followUp: Boolean = false,
    viewModel: VisitViewModel = viewModel()
) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel()

    LaunchedEffect(patientId, visitId, templateId, followUp) {
        viewModel.initPatient(patientId, visitId, templateId, followUp)
    }

    val patient by viewModel.patient.collectAsState()
    val visitType by viewModel.visitType.collectAsState()
    val visitDate by viewModel.visitDate.collectAsState()
    val chiefComplaint by viewModel.chiefComplaint.collectAsState()
    val presentIllness by viewModel.presentIllness.collectAsState()
    val patientSymptoms by viewModel.patientSymptoms.collectAsState()
    val inspection by viewModel.inspection.collectAsState()
    val auscultationOlfaction by viewModel.auscultationOlfaction.collectAsState()
    val inquiry by viewModel.inquiry.collectAsState()
    val palpation by viewModel.palpation.collectAsState()
    val syndrome by viewModel.syndromeDifferentiation.collectAsState()
    val principle by viewModel.treatmentPrinciple.collectAsState()
    val basis by viewModel.syndromeBasis.collectAsState()
    val advice by viewModel.doctorAdvice.collectAsState()
    val formulaName by viewModel.formulaName.collectAsState()
    val medicines by viewModel.medicines.collectAsState()
    val patentMedicines by viewModel.patentMedicines.collectAsState()
    val warnings by viewModel.warnings.collectAsState()
    val efficacy by viewModel.efficacyEvaluation.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val scope = rememberCoroutineScope()
    val tongueImages by viewModel.tongueImages.collectAsState()
    val pendingTongueImages by viewModel.pendingTongueImages.collectAsState()
    val previousVisit by viewModel.previousVisit.collectAsState()
    val previousTongueImages by viewModel.previousTongueImages.collectAsState()
    val previousPrescription by viewModel.previousPrescription.collectAsState()
    val customGroupValues by viewModel.customGroupValues.collectAsState()

    val formulas by mainViewModel.allFormulas.collectAsState()
    val patentMedicineList by mainViewModel.allPatentMedicines.collectAsState()
    val allTags by mainViewModel.allTags.collectAsState()
    val herbs by mainViewModel.allHerbs.collectAsState()

    // 就诊模板与自定义分组
    val visitTemplates by mainViewModel.allVisitTemplates.collectAsState()
    val template = remember(visitTemplates, templateId) {
        visitTemplates.find { it.templateId == templateId && !it.isDeleted }
            ?: visitTemplates.find { it.isDefault && !it.isDeleted }
    }
    val revisitTemplateId = remember(visitTemplates) {
        visitTemplates.find { it.name == "复诊简案" && !it.isDeleted }?.templateId
            ?: visitTemplates.find { it.isDefault && !it.isDeleted }?.templateId
            ?: 0L
    }
    val allCustomGroups by mainViewModel.allCustomGroups.collectAsState()
    val currentCustomGroups = remember(allCustomGroups, templateId) {
        allCustomGroups.filter { it.templateId == templateId && !it.isDeleted }.sortedBy { it.sort }
    }
    var isMinimal by remember(template) { mutableStateOf(template?.mode == "minimal") }
    val allEnabledModules by remember(template) {
        val all = JsonUtil.fromJsonList<VisitModuleConfig>(template?.moduleConfigJson ?: "")
        mutableStateOf(all.filter { it.enabled }.sortedBy { it.sort })
    }
    val moduleMap by remember(template) {
        val all = JsonUtil.fromJsonList<VisitModuleConfig>(template?.moduleConfigJson ?: "")
        mutableStateOf(all.filter { it.enabled }.associateBy { it.moduleId })
    }
    fun shouldShow(moduleId: String) = moduleMap[moduleId]?.enabled == true

    // 模块折叠状态：极简模式默认展开核心模块（showInMinimal），其余折叠；完整模式全部展开
    var moduleExpanded by remember(template, isMinimal) {
        val all = JsonUtil.fromJsonList<VisitModuleConfig>(template?.moduleConfigJson ?: "")
        val map = all.filter { it.enabled }.associate { it.moduleId to (!isMinimal || it.showInMinimal) }.toMutableMap()
        mutableStateOf(map)
    }

    // 问诊子卡片折叠状态
    var expandedInquirySubs by remember {
        mutableStateOf(List(10) { false })
    }
    var expandedDetailPanel by remember { mutableStateOf(false) }

    // 方剂/中成药选择器
    var showFormulaPicker by remember { mutableStateOf(false) }
    var showPatentPicker by remember { mutableStateOf(false) }
    var patentQuery by remember { mutableStateOf("") }

    // 常用方笺选择器
    var showFavoriteFormulaPicker by remember { mutableStateOf(false) }
    val favoriteFormulas by mainViewModel.allFavoriteFormulas.collectAsState()

    // 规范用语提示
    var normativeSuggestions by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showNormative by remember { mutableStateOf(true) }

    LaunchedEffect(chiefComplaint, showNormative) {
        if (!showNormative || chiefComplaint.length < 2) {
            normativeSuggestions = emptyList()
            return@LaunchedEffect
        }
        val input = chiefComplaint.takeLast(kotlin.math.min(4, chiefComplaint.length))
        val phrases = mainViewModel.repo.searchNormativePhrases(input).first()
        val phrase = phrases.firstOrNull()
        normativeSuggestions = if (phrase != null) {
            val trigger = if (chiefComplaint.endsWith(phrase.triggerText)) phrase.triggerText else input
            JsonUtil.fromJsonList<String>(phrase.suggestions).map { trigger to it }
        } else emptyList()
    }

    // 舌象拍摄
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    var pendingCaptureType by remember { mutableStateOf("upper") }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { viewModel.captureTongueImage(it, pendingCaptureType) }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { viewModel.addExtraImage(it) }
    }

    // 舌象全屏查看
    var selectedTongueImage by remember { mutableStateOf<com.tcm.casebook.data.entity.TongueImage?>(null) }
    var selectedPendingTonguePath by remember { mutableStateOf<String?>(null) }
    var selectedImageAnnotations by remember { mutableStateOf<List<com.tcm.casebook.data.entity.TonguePhotoAnnotation>>(emptyList()) }

    // 主诉标签管理
    var showChiefTagSheet by remember { mutableStateOf(false) }
    var chiefTagMenuTarget by remember { mutableStateOf<String?>(null) }

    // 闻诊自定义标签
    var showAuscultationAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "${if (visitId > 0) "编辑" else visitType}就诊",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxSize()
        ) {
            if (visitType == "复诊" && previousVisit != null) {
                stickyHeader {
                    RevisitComparisonCard(
                        previousVisit = previousVisit!!,
                        previousTongueImages = previousTongueImages,
                        previousPrescription = previousPrescription,
                        currentInspection = inspection,
                        currentPalpation = palpation,
                        currentChiefComplaint = chiefComplaint
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("模板：${template?.name ?: "默认"}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("当前模式：${if (isMinimal) "极简" else "完整"}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("极简", fontSize = 13.sp, color = Color.Gray)
                            Switch(checked = isMinimal, onCheckedChange = { isMinimal = it })
                        }
                    }
                }
            }

            items(allEnabledModules, key = { it.moduleId }) { module ->
                val expanded = moduleExpanded[module.moduleId] ?: true
                when (module.moduleId) {
                    "patient_info" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            if (patient == null) {
                                Text("请选择或新建患者", color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { navController.navigate("patients") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("选择患者") }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${patient?.name}  ${patient?.gender}  ${patient?.age}岁",
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(onClick = { navController.navigate("patients") }) {
                                        Text("更换患者", color = Ochre)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = inquiry.height,
                                        onValueChange = {
                                            viewModel.updateInquiry { q -> q.copy(height = it.filter { c -> c.isDigit() || c == '.' }) }
                                        },
                                        label = { Text("身高(cm)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = inquiry.weight,
                                        onValueChange = {
                                            viewModel.updateInquiry { q -> q.copy(weight = it.filter { c -> c.isDigit() || c == '.' }) }
                                        },
                                        label = { Text("体重(kg)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                if (inquiry.height.isNotBlank() && inquiry.weight.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "BMI：${viewModel.bmiLabel()}",
                                        fontSize = 14.sp,
                                        color = Ochre,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        val cal = Calendar.getInstance().apply { timeInMillis = visitDate }
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                viewModel.visitDate.value = Calendar.getInstance()
                                                    .apply { set(year, month, day) }
                                                    .timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("就诊日期：${DateUtil.formatDate(visitDate)}") }
                            }
                        }
                    }
                    "chief_complaint" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            Text("主诉标签", fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            TagInputCloud(
                                tags = allTags.filter { it.category == "chief_complaint" },
                                selected = chiefComplaint.split("、").filter { it.isNotBlank() }.toSet(),
                                categoryColor = "#E8B86D",
                                onToggle = { tag ->
                                    viewModel.chiefComplaint.value = toggleJoinedString(chiefComplaint, tag)
                                },
                                onAddTag = { name ->
                                    if (allTags.none { it.category == "chief_complaint" && it.name == name }) {
                                        mainViewModel.saveTag(Tag(name = name, category = "chief_complaint", color = "#E8B86D", sourceType = "自定义"))
                                    }
                                    true
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LabeledTextField(
                                value = chiefComplaint,
                                onValueChange = { viewModel.chiefComplaint.value = it },
                                label = "主诉",
                                minLines = 3
                            )

                            // 规范用语提示栏
                            if (normativeSuggestions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("常用语：", fontSize = 13.sp, color = Ochre)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        normativeSuggestions.forEach { (trigger, suggestion) ->
                                            SuggestionChip(
                                                onClick = {
                                                    val text = viewModel.chiefComplaint.value
                                                    val end = text.takeLast(trigger.length)
                                                    if (end == trigger) {
                                                        viewModel.chiefComplaint.value = text.dropLast(trigger.length) + suggestion
                                                    }
                                                },
                                                label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            showNormative = false
                                            normativeSuggestions = emptyList()
                                        }
                                    ) { Text("不再提示", fontSize = 12.sp) }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.presentIllness.value = "【起病情况】\n\n【加重因素】\n\n【治疗经过】\n\n【目前状态】\n"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                            ) { Text("时间轴模板") }
                            Spacer(modifier = Modifier.height(4.dp))
                            LabeledTextField(
                                value = presentIllness,
                                onValueChange = { viewModel.presentIllness.value = it },
                                label = "现病史",
                                minLines = 6
                            )
                        }
                    }
                    "patient_symptoms" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            LabeledTextField(
                                value = patientSymptoms,
                                onValueChange = { viewModel.patientSymptoms.value = it },
                                label = "患者症候",
                                minLines = 5
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        pendingCaptureType = "upper"
                                        if (cameraPermissionState.status is PermissionStatus.Granted) cameraLauncher.launch(null)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                                ) { Text("拍舌上") }
                                Button(
                                    onClick = {
                                        pendingCaptureType = "lower"
                                        if (cameraPermissionState.status is PermissionStatus.Granted) cameraLauncher.launch(null)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                                ) { Text("拍舌下") }
                                Button(
                                    onClick = { galleryLauncher.launch("image/*") },
                                    modifier = Modifier.weight(1f)
                                ) { Text("添加图片") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            ExtraImageGrid(
                                images = tongueImages,
                                pending = pendingTongueImages,
                                onRemovePending = { viewModel.removePendingTongueImage(it) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val cal = Calendar.getInstance()
                                    DatePickerDialog(
                                        context,
                                        { _, year, month, day ->
                                            val selected = Calendar.getInstance().apply { set(year, month, day, 0, 0, 0) }
                                            scope.launch {
                                                val p = viewModel.patient.value
                                                if (p != null) {
                                                    val newId = viewModel.createRevisit(p.patientId, selected.timeInMillis)
                                                    navController.navigate("visit_workshop?visitId=$newId&templateId=$revisitTemplateId")
                                                }
                                            }
                                        },
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH),
                                        cal.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoBlue)
                            ) { Text("添加复诊") }
                        }
                    }
                    "inspection" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            InspectionOptionSection(
                                title = "面色",
                                category = "faceColor",
                                selected = listOfNotNull(inspection.faceColor.takeIf { it.isNotBlank() }),
                                isMulti = false,
                                onSelect = { viewModel.inspection.value = inspection.copy(faceColor = it.firstOrNull() ?: "") },
                                onToggle = { _, _ -> }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 舌象拍摄入口靠近舌质/舌色区域
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "舌质/舌色",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        pendingCaptureType = "upper"
                                        if (cameraPermissionState.status is PermissionStatus.Granted) cameraLauncher.launch(null)
                                        else cameraPermissionState.launchPermissionRequest()
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("拍舌上") }
                                OutlinedButton(
                                    onClick = {
                                        pendingCaptureType = "lower"
                                        if (cameraPermissionState.status is PermissionStatus.Granted) cameraLauncher.launch(null)
                                        else cameraPermissionState.launchPermissionRequest()
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("拍舌下") }
                            }
                            if (tongueImages.isNotEmpty() || pendingTongueImages.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TonguePhotoGrid(
                                    images = tongueImages,
                                    pending = pendingTongueImages,
                                    onRemovePending = { viewModel.removePendingTongueImage(it) },
                                    onClickImage = { image ->
                                        selectedTongueImage = image
                                        selectedPendingTonguePath = null
                                        selectedImageAnnotations = emptyList()
                                    },
                                    onClickPending = { path ->
                                        selectedPendingTonguePath = path
                                        selectedTongueImage = null
                                        selectedImageAnnotations = emptyList()
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { navController.navigate("tongue_history/${patient?.patientId ?: 0L}") },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("查看舌象历史") }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            InspectionOptionSection(
                                title = "",
                                category = "tongueColor",
                                selected = inspection.tongueQuality,
                                isMulti = true,
                                onSelect = { },
                                onToggle = { option, _ ->
                                    val list = inspection.tongueQuality.toMutableList()
                                    if (list.contains(option)) list.remove(option) else list.add(option)
                                    viewModel.inspection.value = inspection.copy(tongueQuality = list)
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            InspectionOptionSection(
                                title = "舌苔",
                                category = "tongueCoating",
                                selected = inspection.tongueCoating,
                                isMulti = true,
                                onSelect = { },
                                onToggle = { option, _ ->
                                    val list = inspection.tongueCoating.toMutableList()
                                    if (list.contains(option)) list.remove(option) else list.add(option)
                                    viewModel.inspection.value = inspection.copy(tongueCoating = list)
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            InspectionOptionSection(
                                title = "津液",
                                category = "tongueMoisture",
                                selected = listOfNotNull(inspection.tongueFluid.takeIf { it.isNotBlank() }),
                                isMulti = false,
                                onSelect = { viewModel.inspection.value = inspection.copy(tongueFluid = it.firstOrNull() ?: "") },
                                onToggle = { _, _ -> }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            InspectionOptionSection(
                                title = "特殊望诊",
                                category = "specialInspection",
                                selected = inspection.specialInspection.split("、").filter { it.isNotBlank() },
                                isMulti = true,
                                onSelect = { },
                                onToggle = { option, _ ->
                                    viewModel.inspection.value = inspection.copy(
                                        specialInspection = toggleJoinedString(inspection.specialInspection, option)
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LabeledTextField(
                                value = inspection.specialInspection,
                                onValueChange = { viewModel.inspection.value = inspection.copy(specialInspection = it) },
                                label = "目、皮肤、形态、络脉（补充）",
                                minLines = 2
                            )
                        }
                    }
                    "auscultation" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            AuscultationPanel(
                                value = auscultationOlfaction,
                                onChange = { viewModel.auscultationOlfaction.value = it },
                                onAdd = { showAuscultationAddDialog = true }
                            )
                        }
                    }
                    "inquiry" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            Button(
                                onClick = {
                                    expandedInquirySubs = List(10) { true }
                                    viewModel.updateInquiry { q ->
                                        q.copy(
                                            coldHeat = q.coldHeat.ifBlank { "恶寒发热" },
                                            painPress = q.painPress.ifBlank { "无" },
                                            painTemp = q.painTemp.ifBlank { "无" },
                                            painTime = q.painTime.ifBlank { "无" },
                                            thirst = q.thirst.ifBlank { "少饮" },
                                            temperaturePref = q.temperaturePref.ifBlank { "无" },
                                            appetite = q.appetite.ifBlank { "一般" }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("十问歌快捷模板") }
                            Spacer(modifier = Modifier.height(8.dp))
                            InquiryTenPanel(
                                inquiry = inquiry,
                                expanded = expandedInquirySubs,
                                onToggle = { index, expanded ->
                                    expandedInquirySubs = expandedInquirySubs.toMutableList().apply { set(index, expanded) }
                                },
                                onChange = { viewModel.inquiry.value = it }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailedCollectionPanel(
                                inquiry = inquiry,
                                expanded = expandedDetailPanel,
                                onToggle = { expandedDetailPanel = it },
                                onChange = { viewModel.inquiry.value = it }
                            )
                        }
                    }
                    "palpation" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            PalpationCardContent(viewModel, palpation)
                        }
                    }
                    "syndrome" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            // 辨证结论：按流派分类
                            InnerExpandableCard(title = "辨证结论", initialExpanded = true) {
                                val syndromeSelected = remember(syndrome) {
                                    syndrome.split("、").filter { it.isNotBlank() }.toSet()
                                }
                                SyndromeCategoryMeta.entries.forEach { meta ->
                                    Text(meta.title, fontSize = 14.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TagInputCloud(
                                        tags = allTags.filter { it.category == meta.category },
                                        selected = syndromeSelected,
                                        categoryColor = meta.color,
                                        onToggle = { tag ->
                                            viewModel.syndromeDifferentiation.value = toggleJoinedString(syndrome, tag)
                                        },
                                        onAddTag = { name ->
                                            if (allTags.none { it.category == meta.category && it.name == name }) {
                                                mainViewModel.saveTag(Tag(name = name, category = meta.category, color = meta.color, sourceType = "自定义"))
                                            }
                                            true
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                                LabeledTextField(value = syndrome, onValueChange = { viewModel.syndromeDifferentiation.value = it }, label = "辨证结论", minLines = 2)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 治法
                            InnerExpandableCard(title = "治法", initialExpanded = true) {
                                TagInputCloud(
                                    tags = allTags.filter { it.category == "treatment" },
                                    selected = principle.split("、").filter { it.isNotBlank() }.toSet(),
                                    categoryColor = "#87CEEB",
                                    onToggle = { tag ->
                                        viewModel.treatmentPrinciple.value = toggleJoinedString(principle, tag)
                                    },
                                    onAddTag = { name ->
                                        if (allTags.none { it.category == "treatment" && it.name == name }) {
                                            mainViewModel.saveTag(Tag(name = name, category = "treatment", color = "#87CEEB", sourceType = "自定义"))
                                        }
                                        true
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LabeledTextField(value = principle, onValueChange = { viewModel.treatmentPrinciple.value = it }, label = "治法", minLines = 2)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // 辨证依据
                            InnerExpandableCard(title = "辨证依据", initialExpanded = false) {
                                LabeledTextField(value = basis, onValueChange = { viewModel.syndromeBasis.value = it }, label = "辨证依据", minLines = 3)
                            }
                        }
                    }
                    "prescription" -> {
                        WorkshopCard(
                            title = "处方${if (formulaName.isNotBlank()) " · $formulaName" else ""}",
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            PrescriptionEditor(
                                medicines = medicines,
                                onAdd = { viewModel.addMedicine(MedicineItem()) },
                                onInsertBelow = { viewModel.addMedicineAt(it + 1, MedicineItem()) },
                                onRemove = { viewModel.removeMedicine(it) },
                                onReorder = { from, to -> viewModel.reorderMedicines(from, to) },
                                onMedicineChange = { index, item -> viewModel.updateMedicine(index, item) },
                                onAddMedicines = { viewModel.addMedicines(it) },
                                patentMedicines = patentMedicines,
                                onAddPatent = { showPatentPicker = true },
                                onRemovePatent = { viewModel.removePatentMedicine(it) },
                                warnings = warnings.values.toList(),
                                herbs = herbs,
                                onCallFormulaLibrary = { showFormulaPicker = true },
                                onCallFavoriteFormulas = { showFavoriteFormulaPicker = true }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 医嘱
                            InnerExpandableCard(title = "医嘱", initialExpanded = false) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("剂数：")
                                    OutlinedTextField(
                                        value = advice.doses.toString(),
                                        onValueChange = {
                                            viewModel.doctorAdvice.value = advice.copy(doses = it.toIntOrNull() ?: 3)
                                        },
                                        modifier = Modifier.width(80.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LabeledTextField(value = advice.decoctionMethod, onValueChange = { viewModel.doctorAdvice.value = advice.copy(decoctionMethod = it) }, label = "煎服法")
                                LabeledTextField(value = advice.diet, onValueChange = { viewModel.doctorAdvice.value = advice.copy(diet = it) }, label = "饮食宜忌")
                                LabeledTextField(value = advice.lifestyle, onValueChange = { viewModel.doctorAdvice.value = advice.copy(lifestyle = it) }, label = "起居")
                                LabeledTextField(value = advice.emotion, onValueChange = { viewModel.doctorAdvice.value = advice.copy(emotion = it) }, label = "情志")
                            }
                        }
                    }
                    "notes" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            Text("疗效评估")
                            ToggleButtonGroup(listOf("显效", "有效", "无效", "待随访"), efficacy) { viewModel.efficacyEvaluation.value = it }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("自定义标签", fontSize = 14.sp, color = Color.Gray)
                            TagInputCloud(
                                tags = allTags.filter { it.category == "custom" },
                                selected = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet(),
                                categoryColor = "#DDA0DD",
                                onToggle = { tag ->
                                    val current = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
                                    if (current.contains(tag)) current.remove(tag) else current.add(tag)
                                    viewModel.tags.value = current.joinToString(",")
                                },
                                onAddTag = { name ->
                                    if (allTags.none { it.category == "custom" && it.name == name }) {
                                        mainViewModel.saveTag(Tag(name = name, category = "custom", color = "#DDA0DD", sourceType = "自定义"))
                                    }
                                    true
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LabeledTextField(value = tags, onValueChange = { viewModel.tags.value = it }, label = "标签（逗号分隔）")
                        }
                    }
                    "preview" -> {
                        WorkshopCard(
                            title = module.name,
                            expanded = expanded,
                            onToggle = { moduleExpanded = moduleExpanded.toMutableMap().apply { put(module.moduleId, !expanded) } }
                        ) {
                            val previewText = buildPreview(
                                patient, visitType, visitDate, chiefComplaint, presentIllness, patientSymptoms,
                                inspection, auscultationOlfaction, inquiry, palpation,
                                syndrome, principle, basis, formulaName, medicines, patentMedicines, advice, efficacy, tags
                            )
                            Text(
                                previewText,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = android.content.ClipboardManager::class.java.cast(context.getSystemService(android.content.Context.CLIPBOARD_SERVICE))
                                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("医案预览", previewText))
                                        Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("复制") }
                                Button(
                                    onClick = { viewModel.saveVisit { savedId -> navController.navigate("case_edit/$savedId/0") } },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                                ) { Text("整理为医案") }
                            }
                        }
                    }
                }
            }
            // 自定义分组（支持文本/数字/日期/标签/图片）
            items(currentCustomGroups, key = { it.groupId }) { group ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(group.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (group.hint.isNotBlank()) {
                            Text(group.hint, fontSize = 12.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        CustomGroupInput(
                            group = group,
                            value = customGroupValues[group.moduleId] ?: "",
                            onValueChange = { viewModel.updateCustomGroupValue(group.moduleId, it) }
                        )
                    }
                }
            }

            // 底部操作
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (patient == null) {
                                Toast.makeText(context, "请先选择患者", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveVisit { navController.popBackStack() }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("暂存") }
                    Button(
                        onClick = {
                            if (patient == null) {
                                Toast.makeText(context, "请先选择患者", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveVisit { savedId ->
                                    navController.navigate("case_edit/$savedId/0")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                    ) { Text("完成就诊") }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // 舌象全屏查看与标注
    selectedTongueImage?.let { image ->
        LaunchedEffect(image.imageId) {
            selectedImageAnnotations = viewModel.getAnnotationsForImage(image.imageId)
        }
        TongueImageViewerDialog(
            imagePath = image.filePath,
            existingAnnotations = selectedImageAnnotations,
            onDismiss = { selectedTongueImage = null },
            onSaveAnnotations = { annotations ->
                scope.launch {
                    viewModel.saveAnnotationsForImage(image.imageId, annotations)
                    selectedTongueImage = null
                }
            }
        )
    }
    selectedPendingTonguePath?.let { path ->
        TongueImageViewerDialog(
            imagePath = path,
            existingAnnotations = emptyList(),
            onDismiss = { selectedPendingTonguePath = null },
            onSaveAnnotations = {
                // 待保存图片的标注暂不支持持久化，保存就诊后可通过舌象历史查看
                selectedPendingTonguePath = null
            }
        )
    }

    // 方剂选择对话框
    if (showFormulaPicker) {
        FormulaPickerDialog(
            formulas = formulas,
            onDismiss = { showFormulaPicker = false },
            onAction = { action ->
                when (action) {
                    is FormulaFillAction.QuoteOnly -> {
                        viewModel.formulaName.value = action.formula.name
                    }
                    is FormulaFillAction.FillAll -> {
                        viewModel.formulaName.value = action.formula.name
                        val comp = JsonUtil.fromJson(action.formula.composition, emptyList<FormulaMedicine>())
                        viewModel.addMedicines(comp.map { MedicineItem(name = it.name, dosage = it.dosage, processing = it.processing) })
                    }
                    is FormulaFillAction.FillSelected -> {
                        viewModel.formulaName.value = action.formula.name
                        viewModel.addMedicines(action.selected.map { MedicineItem(name = it.name, dosage = it.dosage, processing = it.processing) })
                    }
                }
                showFormulaPicker = false
            }
        )
    }

    // 常用方笺选择对话框
    if (showFavoriteFormulaPicker) {
        var ffQuery by remember { mutableStateOf("") }
        val filteredFF = remember(ffQuery, favoriteFormulas) {
            if (ffQuery.isBlank()) favoriteFormulas
            else favoriteFormulas.filter {
                it.name.contains(ffQuery, ignoreCase = true) ||
                        it.sourceDoctor.contains(ffQuery, ignoreCase = true) ||
                        it.sourceBook.contains(ffQuery, ignoreCase = true) ||
                        it.customTags.contains(ffQuery, ignoreCase = true)
            }
        }
        AlertDialog(onDismissRequest = { showFavoriteFormulaPicker = false }) {
            Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("常用方笺", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ffQuery,
                        onValueChange = { ffQuery = it },
                        label = { Text("搜索方笺名/医家/出处/标签") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (ffQuery.isNotBlank()) {
                                IconButton(onClick = { ffQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "清空")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("共 ${filteredFF.size} 个方笺", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (filteredFF.isEmpty()) {
                            Text("未找到匹配方笺", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                        } else {
                            filteredFF.forEach { formula ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.formulaName.value = formula.name
                                            val meds = JsonUtil.fromJson(formula.medicines, emptyList<MedicineItem>())
                                            viewModel.addMedicines(meds)
                                            showFavoriteFormulaPicker = false
                                            ffQuery = ""
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(formula.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    val metaParts = listOf(formula.sourceDoctor, formula.sourceBook).filter { it.isNotBlank() }
                                    if (metaParts.isNotEmpty()) {
                                        Text(metaParts.joinToString(" · "), fontSize = 12.sp, color = Color.Gray)
                                    }
                                    if (formula.customTags.isNotBlank()) {
                                        Text(formula.customTags, fontSize = 12.sp, color = Ochre)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { showFavoriteFormulaPicker = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("取消") }
                }
            }
        }
    }

    // 中成药选择对话框
    if (showPatentPicker) {
        PatentPickerDialog(
            patentMedicines = patentMedicineList.filter { it.name.contains(patentQuery) || it.indication.contains(patentQuery) },
            query = patentQuery,
            onQueryChange = { patentQuery = it },
            onDismiss = { showPatentPicker = false },
            onSelect = { pm ->
                viewModel.addPatentMedicine(
                    PrescriptionPatentItem(
                        medicineId = pm.medicineId,
                        name = pm.name,
                        specification = pm.specification,
                        usage = pm.usage,
                        dosageNote = ""
                    )
                )
                showPatentPicker = false
                patentQuery = ""
            }
        )
    }

    // 新增主诉标签
    if (showChiefTagSheet) {
        AddTagBottomSheet(
            title = "新增主诉标签",
            onDismiss = { showChiefTagSheet = false },
            onAdd = {
                CustomPrefs.addChiefTag(context, it)
                showChiefTagSheet = false
            }
        )
    }

    // 主诉标签长按菜单
    chiefTagMenuTarget?.let { targetTag ->
        AlertDialog(
            onDismissRequest = { chiefTagMenuTarget = null },
            title = { Text("标签操作") },
            text = { Text("“$targetTag”") },
            confirmButton = {
                Row {
                    if (!CustomPrefs.isPresetChiefTag(targetTag)) {
                        TextButton(
                            onClick = {
                                CustomPrefs.removeChiefTag(context, targetTag)
                                val current = chiefComplaint.split("、").filter { it.isNotBlank() }.toMutableList()
                                current.remove(targetTag)
                                viewModel.chiefComplaint.value = current.joinToString("、")
                                chiefTagMenuTarget = null
                                showChiefTagSheet = true
                            }
                        ) { Text("重命名") }
                    }
                    TextButton(
                        onClick = {
                            CustomPrefs.removeChiefTag(context, targetTag)
                            val current = chiefComplaint.split("、").filter { it.isNotBlank() }.toMutableList()
                            current.remove(targetTag)
                            viewModel.chiefComplaint.value = current.joinToString("、")
                            chiefTagMenuTarget = null
                        }
                    ) { Text("删除", color = WarningRed) }
                }
            },
            dismissButton = {
                TextButton(onClick = { chiefTagMenuTarget = null }) { Text("取消") }
            }
        )
    }

    // 闻诊自定义标签
    if (showAuscultationAddDialog) {
        AddTagBottomSheet(
            title = "新增闻诊标签",
            onDismiss = { showAuscultationAddDialog = false },
            onAdd = {
                viewModel.auscultationOlfaction.value = appendTag(auscultationOlfaction, it)
                showAuscultationAddDialog = false
            }
        )
    }
}

// ===== 通用卡片 =====

@Composable
private fun WorkshopCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    summary: String = "",
    titleActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (!expanded && summary.isNotBlank()) {
                        Text(
                            summary,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    titleActions()
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "收起" else "展开",
                        tint = Ochre
                    )
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                content()
            }
        }
    }
}

// ===== 主诉标签行 =====

@Composable
private fun ChiefTagRow(
    tags: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit,
    onLongPress: (String) -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tags.forEach { tag ->
            val isSelected = selected.contains(tag)
            val isPreset = CustomPrefs.isPresetChiefTag(tag)
            val background = if (isSelected) Ochre else Color.White
            val contentColor = if (isSelected) Color.White else if (isPreset) Color.DarkGray else Ochre
            val borderColor = if (isPreset) Color.LightGray else Ochre
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .widthIn(min = 72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(background)
                    .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                    .combinedClickable(
                        onClick = { onToggle(tag) },
                        onLongClick = { onLongPress(tag) }
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(tag, fontSize = 16.sp, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Ochre)
                .clickable { onAdd() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = "新增", tint = Color.White)
        }
    }
}

// ===== 望诊 =====

@Composable
private fun InspectionOptionSection(
    title: String,
    category: String,
    selected: List<String>,
    isMulti: Boolean,
    onSelect: (List<String>) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    val mainViewModel: MainViewModel = viewModel()
    val allTags by mainViewModel.allTags.collectAsState()
    val tagCategory = "inspection_$category"
    val options = allTags.filter { it.category == tagCategory && !it.isDeleted }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontWeight = FontWeight.Bold)
        }
        TagInputCloud(
            tags = options,
            selected = selected.toSet(),
            categoryColor = "#E8B86D",
            onToggle = { tag ->
                if (isMulti) {
                    onToggle(tag, tag !in selected)
                } else {
                    onSelect(if (tag in selected) emptyList() else listOf(tag))
                }
            },
            onAddTag = { name ->
                if (allTags.none { it.category == tagCategory && it.name == name }) {
                    mainViewModel.saveTag(Tag(name = name, category = tagCategory, color = "#E8B86D", sourceType = "自定义"))
                }
                true
            }
        )
    }
}

@Composable
private fun InspectionOptionChip(
    text: String,
    selected: Boolean,
    isPreset: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val background = if (selected) Ochre else Color.White
    val contentColor = if (selected) Color.White else if (isPreset) Color.DarkGray else Ochre
    val borderColor = if (isPreset) Color.LightGray else Ochre
    Box(
        modifier = Modifier
            .height(48.dp)
            .widthIn(min = 72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 16.sp, color = contentColor, fontWeight = FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TongueThumbnails(
    images: List<com.tcm.casebook.data.entity.TongueImage>,
    pending: List<Pair<String, String>>,
    onRemovePending: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        images.forEach { img ->
            val type = JsonUtil.fromJson(img.notes, emptyMap<String, String>())["type"] ?: img.photoType
            TongueThumbnail(path = img.filePath, label = if (type == "upper") "舌上" else "舌下")
        }
        pending.forEach { (path, type) ->
            Box {
                TongueThumbnail(path = path, label = if (type == "upper") "舌上" else "舌下")
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "删除",
                    tint = WarningRed,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .clickable { onRemovePending(path) }
                )
            }
        }
    }
}

@Composable
private fun TonguePhotoGrid(
    images: List<com.tcm.casebook.data.entity.TongueImage>,
    pending: List<Pair<String, String>>,
    onRemovePending: (String) -> Unit,
    onClickImage: (com.tcm.casebook.data.entity.TongueImage) -> Unit,
    onClickPending: (String) -> Unit
) {
    // 2x2 网格：左上舌上、右上舌下、左下历史舌上、右下历史舌下
    val upper: List<Pair<com.tcm.casebook.data.entity.TongueImage?, String?>> =
        images.filter { it.photoType == "upper" }.map { it to null } +
        pending.filter { it.second == "upper" }.map { null to it.first }
    val lower: List<Pair<com.tcm.casebook.data.entity.TongueImage?, String?>> =
        images.filter { it.photoType == "lower" }.map { it to null } +
        pending.filter { it.second == "lower" }.map { null to it.first }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TongueGridCell(
                modifier = Modifier.weight(1f),
                label = "舌上",
                image = upper.firstOrNull()?.first,
                pendingPath = upper.firstOrNull()?.let { if (it.first == null) it.second else null },
                onClickImage = { upper.firstOrNull()?.first?.let(onClickImage) },
                onClickPending = { upper.firstOrNull()?.let { pair -> pair.second?.let(onClickPending) } },
                onRemovePending = { upper.firstOrNull()?.let { pair -> pair.second?.let(onRemovePending) } }
            )
            TongueGridCell(
                modifier = Modifier.weight(1f),
                label = "舌下",
                image = lower.firstOrNull()?.first,
                pendingPath = lower.firstOrNull()?.let { if (it.first == null) it.second else null },
                onClickImage = { lower.firstOrNull()?.first?.let(onClickImage) },
                onClickPending = { lower.firstOrNull()?.let { pair -> pair.second?.let(onClickPending) } },
                onRemovePending = { lower.firstOrNull()?.let { pair -> pair.second?.let(onRemovePending) } }
            )
        }
        val upperSecond = upper.drop(1).firstOrNull()
        val lowerSecond = lower.drop(1).firstOrNull()
        if (upperSecond != null || lowerSecond != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TongueGridCell(
                    modifier = Modifier.weight(1f),
                    label = "历史舌上",
                    image = upperSecond?.first,
                    pendingPath = upperSecond?.let { if (it.first == null) it.second else null },
                    onClickImage = { upperSecond?.first?.let(onClickImage) },
                    onClickPending = { upperSecond?.let { pair -> pair.second?.let(onClickPending) } },
                    onRemovePending = { upperSecond?.let { pair -> pair.second?.let(onRemovePending) } }
                )
                TongueGridCell(
                    modifier = Modifier.weight(1f),
                    label = "历史舌下",
                    image = lowerSecond?.first,
                    pendingPath = lowerSecond?.let { if (it.first == null) it.second else null },
                    onClickImage = { lowerSecond?.first?.let(onClickImage) },
                    onClickPending = { lowerSecond?.let { pair -> pair.second?.let(onClickPending) } },
                    onRemovePending = { lowerSecond?.let { pair -> pair.second?.let(onRemovePending) } }
                )
            }
        }
    }
}

@Composable
private fun TongueGridCell(
    modifier: Modifier = Modifier,
    label: String,
    image: com.tcm.casebook.data.entity.TongueImage?,
    pendingPath: String?,
    onClickImage: () -> Unit,
    onClickPending: () -> Unit,
    onRemovePending: () -> Unit
) {
    val path = image?.filePath ?: pendingPath
    val bitmap = remember(path) { path?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(enabled = path != null) {
                if (image != null) onClickImage() else onClickPending()
            },
        colors = CardDefaults.cardColors(containerColor = TonguePink)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(label, color = Color.Gray, fontSize = 14.sp)
            }
            Text(
                label,
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
            if (pendingPath != null) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "删除",
                    tint = WarningRed,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .clickable { onRemovePending() }
                )
            }
        }
    }
}

@Composable
private fun TongueThumbnail(path: String, label: String) {
    val bitmap = remember(path) {
        BitmapFactory.decodeFile(path)?.asImageBitmap()
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("舌象", fontSize = 12.sp, color = Color.Gray)
            }
        }
        Text(label, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
private fun ExtraImageGrid(
    images: List<com.tcm.casebook.data.entity.TongueImage>,
    pending: List<Pair<String, String>>,
    onRemovePending: (String) -> Unit
) {
    val extras = images.filter { it.photoType == "extra" }
    val pendingExtras = pending.filter { it.second == "extra" }
    if (extras.isEmpty() && pendingExtras.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        extras.forEach { img ->
            TongueThumbnail(path = img.filePath, label = "附加")
        }
        pendingExtras.forEach { (path, _) ->
            Box {
                TongueThumbnail(path = path, label = "附加")
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "删除",
                    tint = WarningRed,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .clickable { onRemovePending(path) }
                )
            }
        }
    }
}

// ===== 闻诊 =====

@Composable
private fun AuscultationPanel(
    value: String,
    onChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    val mainViewModel: MainViewModel = viewModel()
    val allTags by mainViewModel.allTags.collectAsState()
    val category = "auscultation"
    val options = allTags.filter { it.category == category && !it.isDeleted }
    val selected = value.split("、").filter { it.isNotBlank() }.toSet()

    Column {
        TagInputCloud(
            tags = options,
            selected = selected,
            categoryColor = "#98FB98",
            onToggle = { tag -> onChange(toggleJoinedString(value, tag)) },
            onAddTag = { name ->
                if (allTags.none { it.category == category && it.name == name }) {
                    mainViewModel.saveTag(Tag(name = name, category = category, color = "#98FB98", sourceType = "自定义"))
                }
                true
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        LabeledTextField(
            value = value,
            onValueChange = onChange,
            label = "听声音、嗅气味（补充）",
            minLines = 2
        )
    }
}

// ===== 问诊 =====

@Composable
private fun InquiryTenPanel(
    inquiry: InquiryData,
    expanded: List<Boolean>,
    onToggle: (Int, Boolean) -> Unit,
    onChange: (InquiryData) -> Unit
) {
    val titles = listOf("寒热", "汗", "疼痛", "饮食", "睡眠", "二便", "胸腹", "耳目", "经带", "男性/女性专项")
    Column {
        titles.forEachIndexed { index, title ->
            InquirySubCard(
                title = title,
                summary = inquirySubSummary(index, inquiry),
                expanded = expanded.getOrElse(index) { false },
                onToggle = { onToggle(index, !expanded.getOrElse(index) { false }) }
            ) {
                when (index) {
                    0 -> ColdHeatPanel(inquiry, onChange)
                    1 -> SweatPanel(inquiry, onChange)
                    2 -> PainPanel(inquiry, onChange)
                    3 -> DietPanel(inquiry, onChange)
                    4 -> SleepPanel(inquiry, onChange)
                    5 -> StoolUrinePanel(inquiry, onChange)
                    6 -> ChestAbdomenPanel(inquiry, onChange)
                    7 -> EarEyePanel(inquiry, onChange)
                    8 -> MenstruationPanel(inquiry, onChange)
                    9 -> GenderSpecialPanel(inquiry, onChange)
                }
            }
        }
    }
}

@Composable
private fun InquirySubCard(
    title: String,
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (!expanded) {
                        Text(
                            summary,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Ochre
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun InquiryTagRow(
    category: String,
    selected: Set<String>,
    color: String = "#87CEEB",
    isSingle: Boolean = false,
    onChange: (Set<String>) -> Unit
) {
    val mainViewModel: MainViewModel = viewModel()
    val allTags by mainViewModel.allTags.collectAsState()
    val options = allTags.filter { it.category == category && !it.isDeleted }

    TagInputCloud(
        tags = options,
        selected = selected,
        categoryColor = color,
        onToggle = { tag ->
            if (isSingle) {
                onChange(if (tag in selected) emptySet() else setOf(tag))
            } else {
                onChange(selected.toggle(tag))
            }
        },
        onAddTag = { name ->
            if (allTags.none { it.category == category && it.name == name }) {
                mainViewModel.saveTag(Tag(name = name, category = category, color = color, sourceType = "自定义"))
            }
            true
        }
    )
}

private fun Set<String>.toggle(item: String): Set<String> =
    if (item in this) this - item else this + item

@Composable
private fun ColdHeatPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        InquiryTagRow(
            category = "inquiry_coldHeat",
            selected = if (data.coldHeat.isNotBlank()) setOf(data.coldHeat) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(coldHeat = it.firstOrNull() ?: "")) }
        )
        if (data.coldHeat == "但热不寒") {
            Spacer(modifier = Modifier.height(8.dp))
            Text("热型", fontSize = 14.sp, color = Color.Gray)
            InquiryTagRow(
                category = "inquiry_coldHeatDetail",
                selected = data.coldHeatDetail.split(",").filter { it.isNotBlank() }.toSet(),
                onChange = { onChange(data.copy(coldHeatDetail = it.joinToString(","))) }
            )
        }
    }
}

@Composable
private fun SweatPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        InquiryTagRow(
            category = "inquiry_sweat",
            selected = data.sweat.map { it.name }.toSet(),
            onChange = { selected ->
                val list = selected.map { name ->
                    data.sweat.find { it.name == name } ?: SymptomItem(name, 5)
                }.toList()
                onChange(data.copy(sweat = list))
            }
        )
    }
}

@Composable
private fun PainPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        Text("部位", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_painLocation",
            selected = data.painLocation.toSet(),
            onChange = { onChange(data.copy(painLocation = it.toList())) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("性质", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_painNature",
            selected = data.painNature.toSet(),
            onChange = { onChange(data.copy(painNature = it.toList())) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("喜按/拒按", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_painPress",
            selected = if (data.painPress.isNotBlank()) setOf(data.painPress) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(painPress = it.firstOrNull() ?: "")) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("得温/得凉", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_painTemp",
            selected = if (data.painTemp.isNotBlank()) setOf(data.painTemp) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(painTemp = it.firstOrNull() ?: "")) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("昼甚/夜甚", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_painTime",
            selected = if (data.painTime.isNotBlank()) setOf(data.painTime) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(painTime = it.firstOrNull() ?: "")) }
        )
    }
}

@Composable
private fun DietPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        Text("口渴", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_thirst",
            selected = if (data.thirst.isNotBlank()) setOf(data.thirst) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(thirst = it.firstOrNull() ?: "")) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("喜冷/喜热", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_temperaturePref",
            selected = if (data.temperaturePref.isNotBlank()) setOf(data.temperaturePref) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(temperaturePref = it.firstOrNull() ?: "")) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("食欲", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_appetite",
            selected = if (data.appetite.isNotBlank()) setOf(data.appetite) else emptySet(),
            isSingle = true,
            onChange = { onChange(data.copy(appetite = it.firstOrNull() ?: "")) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("口味", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_taste",
            selected = data.taste.toSet(),
            onChange = { onChange(data.copy(taste = it.toList())) }
        )
        LabeledTextField(value = data.foodCraving, onValueChange = { onChange(data.copy(foodCraving = it)) }, label = "偏嗜")
    }
}

@Composable
private fun SleepPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    InquiryTagRow(
        category = "inquiry_sleep",
        selected = data.sleep.toSet(),
        onChange = { onChange(data.copy(sleep = it.toList())) }
    )
}

@Composable
private fun StoolUrinePanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        Text("大便", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_stool",
            selected = data.stool.toSet(),
            onChange = { onChange(data.copy(stool = it.toList())) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("小便", fontSize = 14.sp, color = Color.Gray)
        InquiryTagRow(
            category = "inquiry_urine",
            selected = data.urine.toSet(),
            onChange = { onChange(data.copy(urine = it.toList())) }
        )
    }
}

@Composable
private fun ChestAbdomenPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    InquiryTagRow(
        category = "inquiry_chestAbdomen",
        selected = data.chestAbdomen.toSet(),
        onChange = { onChange(data.copy(chestAbdomen = it.toList())) }
    )
}

@Composable
private fun EarEyePanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    InquiryTagRow(
        category = "inquiry_earsEyes",
        selected = data.earsEyes.toSet(),
        onChange = { onChange(data.copy(earsEyes = it.toList())) }
    )
}

@Composable
private fun MenstruationPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        InquiryTagRow(
            category = "inquiry_menstruation",
            selected = data.menstruation.split("、").filter { it.isNotBlank() }.toSet(),
            onChange = { onChange(data.copy(menstruation = it.joinToString("、"))) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        LabeledTextField(value = data.menstruation, onValueChange = { onChange(data.copy(menstruation = it)) }, label = "月经情况", minLines = 2)
        Spacer(modifier = Modifier.height(8.dp))
        LabeledTextField(value = data.leukorrheaDetail, onValueChange = { onChange(data.copy(leukorrheaDetail = it)) }, label = "白带情况", minLines = 2)
    }
}

@Composable
private fun GenderSpecialPanel(data: InquiryData, onChange: (InquiryData) -> Unit) {
    Column {
        Text("男性专项", fontSize = 14.sp, color = Color.Gray)
        LabeledTextField(value = data.maleSpecial, onValueChange = { onChange(data.copy(maleSpecial = it)) }, label = "遗精、早泄、性功能、前列腺等", minLines = 2)
        Spacer(modifier = Modifier.height(8.dp))
        Text("女性专项", fontSize = 14.sp, color = Color.Gray)
        LabeledTextField(value = data.femaleSpecial, onValueChange = { onChange(data.copy(femaleSpecial = it)) }, label = "月经、带下、孕产等", minLines = 2)
    }
}

@Composable
private fun DetailedCollectionPanel(
    inquiry: InquiryData,
    expanded: Boolean,
    onToggle: (Boolean) -> Unit,
    onChange: (InquiryData) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(!expanded) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("详细采集", fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Ochre
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("情志状态", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_emotionState",
                    selected = inquiry.emotionState.toSet(),
                    onChange = { onChange(inquiry.copy(emotionState = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("症状节律", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_symptomRhythm",
                    selected = inquiry.symptomRhythm.toSet(),
                    onChange = { onChange(inquiry.copy(symptomRhythm = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("缓解因素", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_reliefFactors",
                    selected = inquiry.reliefFactors.toSet(),
                    onChange = { onChange(inquiry.copy(reliefFactors = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                LabeledTextField(value = inquiry.pastTreatment, onValueChange = { onChange(inquiry.copy(pastTreatment = it)) }, label = "既往治疗", minLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Text("饮食偏好", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_dietPreference",
                    selected = inquiry.dietPreference.toSet(),
                    onChange = { onChange(inquiry.copy(dietPreference = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("二便详细", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_stoolDetail",
                    selected = inquiry.stoolDetail.toSet(),
                    onChange = { onChange(inquiry.copy(stoolDetail = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("身体区域症状", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_bodyAreaSymptoms",
                    selected = inquiry.bodyAreaSymptoms.toSet(),
                    onChange = { onChange(inquiry.copy(bodyAreaSymptoms = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("皮肤", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_skinSymptoms",
                    selected = inquiry.skinSymptoms.toSet(),
                    onChange = { onChange(inquiry.copy(skinSymptoms = it.toList())) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("肌肉骨骼", fontSize = 14.sp, color = Color.Gray)
                InquiryTagRow(
                    category = "inquiry_muscleBone",
                    selected = inquiry.muscleBone.toSet(),
                    onChange = { onChange(inquiry.copy(muscleBone = it.toList())) }
                )
            }
        }
    }
}

// ===== 切诊 =====

@Composable
private fun PalpationCardContent(viewModel: VisitViewModel, palpation: PalpationData) {
    var selectedPosition by remember { mutableStateOf("左寸") }
    val positions = listOf("左寸", "左关", "左尺", "右寸", "右关", "右尺")

    Text("脉象部位", fontSize = 14.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(4.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        positions.forEach { pos ->
            val selected = selectedPosition == pos
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) Ochre else Color.White)
                    .border(1.dp, if (selected) Ochre else Color.LightGray, RoundedCornerShape(8.dp))
                    .clickable { selectedPosition = pos },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    pos,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    val pulse = when (selectedPosition) {
        "左寸" -> palpation.leftCun
        "左关" -> palpation.leftGuan
        "左尺" -> palpation.leftChi
        "右寸" -> palpation.rightCun
        "右关" -> palpation.rightGuan
        else -> palpation.rightChi
    }
    PulseEditor(pulse) { newPulse ->
        viewModel.palpation.value = when (selectedPosition) {
            "左寸" -> palpation.copy(leftCun = newPulse)
            "左关" -> palpation.copy(leftGuan = newPulse)
            "左尺" -> palpation.copy(leftChi = newPulse)
            "右寸" -> palpation.copy(rightCun = newPulse)
            "右关" -> palpation.copy(rightGuan = newPulse)
            else -> palpation.copy(rightChi = newPulse)
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text("当前脉象", fontSize = 14.sp, color = Color.Gray)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        positions.forEach { pos ->
            val p = when (pos) {
                "左寸" -> palpation.leftCun
                "左关" -> palpation.leftGuan
                "左尺" -> palpation.leftChi
                "右寸" -> palpation.rightCun
                "右关" -> palpation.rightGuan
                else -> palpation.rightChi
            }
            Text("$pos:${p.label()}", fontSize = 12.sp, color = Color.Gray)
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Text("腹诊", fontWeight = FontWeight.Bold)
    AbdomenPanel(palpation.abdomen) { viewModel.palpation.value = palpation.copy(abdomen = it) }

    Spacer(modifier = Modifier.height(8.dp))
    LabeledTextField(
        value = palpation.pulseSketch,
        onValueChange = { viewModel.palpation.value = palpation.copy(pulseSketch = it) },
        label = "脉象示意图/备注",
        minLines = 3
    )
}

@Composable
private fun PulseEditor(pulse: PulseData, onChange: (PulseData) -> Unit) {
    Column {
        Text("脉位", fontSize = 14.sp, color = Color.Gray)
        PulseOptionRow(listOf("浮", "沉", "中"), pulse.position) { onChange(pulse.copy(position = it)) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("脉率", fontSize = 14.sp, color = Color.Gray)
        PulseOptionRow(listOf("迟", "缓", "数", "疾"), pulse.rate) { onChange(pulse.copy(rate = it)) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("脉形", fontSize = 14.sp, color = Color.Gray)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("细", "弦", "滑", "涩", "洪", "紧", "濡", "弱", "微", "散", "芤", "革", "牢", "伏", "动", "促", "结", "代", "长", "短").forEach { option ->
                val selected = pulse.shape.contains(option)
                InspectionOptionChip(
                    text = option,
                    selected = selected,
                    isPreset = true,
                    onClick = {
                        val list = pulse.shape.toMutableList()
                        if (list.contains(option)) list.remove(option) else list.add(option)
                        onChange(pulse.copy(shape = list))
                    },
                    onLongClick = {}
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("脉力", fontSize = 14.sp, color = Color.Gray)
        PulseOptionRow(listOf("有力", "无力"), pulse.force) { onChange(pulse.copy(force = it)) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("脉势", fontSize = 14.sp, color = Color.Gray)
        PulseOptionRow(listOf("流利", "艰涩", "充盈", "空虚"), pulse.momentum) { onChange(pulse.copy(momentum = it)) }
    }
}

@Composable
private fun PulseOptionRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            InspectionOptionChip(
                text = option,
                selected = selected == option,
                isPreset = true,
                onClick = { onSelect(if (selected == option) "" else option) },
                onLongClick = {}
            )
        }
    }
}

@Composable
private fun AbdomenPanel(data: AbdomenData, onChange: (AbdomenData) -> Unit) {
    val regions = listOf("心下" to data.epigastrium, "胁下" to data.hypochondrium, "脐周" to data.periumbilical, "小腹" to data.lowerAbdomen)
    Column {
        regions.forEach { (name, selected) ->
            Text(name, fontSize = 14.sp, color = Color.Gray)
            MultiChoiceChips(
                options = listOf("柔软", "抵抗", "压痛", "痞块", "悸动"),
                selected = selected,
                onToggle = {
                    val list = selected.toMutableList()
                    if (list.contains(it)) list.remove(it) else list.add(it)
                    when (name) {
                        "心下" -> onChange(data.copy(epigastrium = list))
                        "胁下" -> onChange(data.copy(hypochondrium = list))
                        "脐周" -> onChange(data.copy(periumbilical = list))
                        "小腹" -> onChange(data.copy(lowerAbdomen = list))
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ===== 辨证标签云 =====

@Composable
private fun InnerExpandableCard(
    title: String,
    initialExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initialExpanded) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBF7)),
        border = BorderStroke(1.dp, Color(0xFFE8E0D0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = Color.Gray
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                content()
            }
        }
    }
}

@Composable
private fun CategoryTagCloud(
    categories: List<CustomPrefs.TagCategory>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    Column {
        categories.forEach { category ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(parseColor(category.color))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(category.name, fontSize = 13.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                category.tags.forEach { tag ->
                    val isSelected = selected.contains(tag)
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .defaultMinSize(minWidth = 64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Ochre else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Ochre else CardBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onToggle(tag) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tag,
                            fontSize = 14.sp,
                            color = if (isSelected) Color.White else DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ===== 对话框 =====

@Composable
private fun PatentPickerDialog(
    patentMedicines: List<PatentMedicine>,
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSelect: (PatentMedicine) -> Unit
) {
    AlertDialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("选择中成药", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    label = { Text("搜索名称/主治") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    patentMedicines.take(50).forEach { pm ->
                        TextButton(
                            onClick = { onSelect(pm) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(pm.name, fontWeight = FontWeight.Bold)
                                Text(pm.indication, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
                            }
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("取消") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTagBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("名称") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onAdd(text.trim()) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = text.trim().isNotBlank()
            ) { Text("确定") }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ===== 工具函数 =====

private fun toggleJoinedString(current: String, option: String): String {
    val list = current.split("、").filter { it.isNotBlank() }.toMutableList()
    if (list.contains(option)) list.remove(option) else list.add(option)
    return list.joinToString("、")
}

private fun appendTag(text: String, tag: String): String {
    val list = text.split("、").filter { it.isNotBlank() }.toMutableList()
    if (!list.contains(tag)) list.add(tag)
    return list.joinToString("、")
}

private fun buildInspectionSummary(inspection: InspectionData): String {
    return buildString {
        append("面色${inspection.faceColor.ifBlank { "未填" }}；")
        append("舌质${inspection.tongueQuality.take(3).joinToString("、").ifBlank { "未填" }}；")
        append("舌苔${inspection.tongueCoating.take(3).joinToString("、").ifBlank { "未填" }}")
    }
}

private fun buildInquirySummary(inquiry: InquiryData): String {
    return buildString {
        append("寒热${inquiry.coldHeat.ifBlank { "未填" }}；")
        append("汗${inquiry.sweat.filter { it.degree > 0 }.joinToString("、") { it.name }.ifBlank { "未填" }}；")
        append("疼痛${inquiry.painLocation.take(2).joinToString("、").ifBlank { "未填" }}；")
        append("二便${inquiry.stool.take(2).joinToString("、").ifBlank { "未填" }}/${inquiry.urine.take(2).joinToString("、").ifBlank { "未填" }}")
    }
}

private fun buildPalpationSummary(palpation: PalpationData): String {
    return "${palpation.leftCun.label()} / ${palpation.leftGuan.label()} / ${palpation.leftChi.label()} / ${palpation.rightCun.label()} / ${palpation.rightGuan.label()} / ${palpation.rightChi.label()}"
}

private fun inquirySubSummary(index: Int, inquiry: InquiryData): String {
    return when (index) {
        0 -> inquiry.coldHeat.ifBlank { "未填" }
        1 -> inquiry.sweat.filter { it.degree > 0 }.joinToString("、") { it.name }.ifBlank { "未填" }
        2 -> (inquiry.painLocation + inquiry.painNature).joinToString("、").ifBlank { "未填" }
        3 -> "${inquiry.thirst} ${inquiry.appetite}".trim().ifBlank { "未填" }
        4 -> inquiry.sleep.joinToString("、").ifBlank { "未填" }
        5 -> "${inquiry.stool.take(2).joinToString("、")}/${inquiry.urine.take(2).joinToString("、")}".ifBlank { "未填" }
        6 -> inquiry.chestAbdomen.joinToString("、").ifBlank { "未填" }
        7 -> inquiry.earsEyes.joinToString("、").ifBlank { "未填" }
        8 -> inquiry.menstruation.ifBlank { inquiry.leukorrheaDetail.ifBlank { "未填" } }
        else -> (inquiry.maleSpecial + inquiry.femaleSpecial).ifBlank { "未填" }
    }
}

private fun buildPreview(
    patient: com.tcm.casebook.data.entity.Patient?,
    visitType: String,
    visitDate: Long,
    chiefComplaint: String,
    presentIllness: String,
    patientSymptoms: String,
    inspection: InspectionData,
    auscultationOlfaction: String,
    inquiry: InquiryData,
    palpation: PalpationData,
    syndrome: String,
    principle: String,
    basis: String,
    formulaName: String,
    medicines: List<MedicineItem>,
    patentMedicines: List<PrescriptionPatentItem>,
    advice: DoctorAdvice,
    efficacy: String,
    tags: String
): String {
    val bmi = if (inquiry.height.isNotBlank() && inquiry.weight.isNotBlank()) {
        val h = inquiry.height.toFloatOrNull()?.div(100f) ?: 0f
        val w = inquiry.weight.toFloatOrNull() ?: 0f
        if (h > 0) "BMI ${String.format("%.1f", w / (h * h))}" else ""
    } else ""
    return buildString {
        appendLine("# ${visitType}医案")
        appendLine()
        appendLine("## 患者信息")
        if (patient != null) appendLine("${patient.name} ${patient.gender} ${patient.age}岁  ${DateUtil.formatDate(visitDate)}  ${bmi}")
        appendLine()
        appendLine("## 主诉")
        appendLine(chiefComplaint.ifBlank { "未填写" })
        appendLine()
        appendLine("## 现病史")
        appendLine(presentIllness.ifBlank { "未填写" })
        appendLine()
        if (patientSymptoms.isNotBlank()) {
            appendLine("## 患者症候")
            appendLine(patientSymptoms)
            appendLine()
        }
        appendLine("## 四诊")
        appendLine("望：面色${inspection.faceColor}，舌质${inspection.tongueQuality.joinToString("、")}，舌苔${inspection.tongueCoating.joinToString("、")}，津液${inspection.tongueFluid}，特殊望诊${inspection.specialInspection}")
        appendLine("闻：${auscultationOlfaction.ifBlank { "未填写" }}")
        appendLine("问：寒热${inquiry.coldHeat}；疼痛${inquiry.painLocation.joinToString("、")}；二便${inquiry.stool.joinToString("、")}/${inquiry.urine.joinToString("、")}")
        if (inquiry.emotionState.isNotEmpty()) appendLine("情志：${inquiry.emotionState.joinToString("、")}")
        if (inquiry.symptomRhythm.isNotEmpty()) appendLine("症状节律：${inquiry.symptomRhythm.joinToString("、")}")
        if (inquiry.reliefFactors.isNotEmpty()) appendLine("缓解因素：${inquiry.reliefFactors.joinToString("、")}")
        if (inquiry.pastTreatment.isNotBlank()) appendLine("既往治疗：${inquiry.pastTreatment}")
        if (inquiry.dietPreference.isNotEmpty()) appendLine("饮食偏好：${inquiry.dietPreference.joinToString("、")}")
        if (inquiry.stoolDetail.isNotEmpty()) appendLine("二便详细：${inquiry.stoolDetail.joinToString("、")}")
        if (inquiry.bodyAreaSymptoms.isNotEmpty()) appendLine("身体区域：${inquiry.bodyAreaSymptoms.joinToString("、")}")
        if (inquiry.skinSymptoms.isNotEmpty()) appendLine("皮肤：${inquiry.skinSymptoms.joinToString("、")}")
        if (inquiry.muscleBone.isNotEmpty()) appendLine("肌肉骨骼：${inquiry.muscleBone.joinToString("、")}")
        if (inquiry.maleSpecial.isNotBlank()) appendLine("男性专项：${inquiry.maleSpecial}")
        if (inquiry.femaleSpecial.isNotBlank()) appendLine("女性专项：${inquiry.femaleSpecial}")
        appendLine("切：${palpation.leftCun.label()} / ${palpation.leftGuan.label()} / ${palpation.leftChi.label()} / ${palpation.rightCun.label()} / ${palpation.rightGuan.label()} / ${palpation.rightChi.label()}")
        appendLine()
        appendLine("## 辨证")
        appendLine("辨证：${syndrome.ifBlank { "未填写" }}")
        appendLine("治法：${principle.ifBlank { "未填写" }}")
        appendLine("依据：${basis.ifBlank { "未填写" }}")
        appendLine()
        appendLine("## 处方")
        appendLine("方名：${formulaName.ifBlank { "未选择" }}")
        medicines.forEach { med ->
            appendLine("- ${med.name} ${med.dosage.toInt()}${med.unit} ${med.processing} ${med.specialDecoction.joinToString(" ")}")
        }
        if (patentMedicines.isNotEmpty()) {
            appendLine("中成药：")
            patentMedicines.forEach { appendLine("- ${it.name} ${it.specification} ${it.usage}") }
        }
        appendLine("${advice.doses}剂 ${advice.decoctionMethod}")
        appendLine()
        appendLine("## 按语")
        appendLine("疗效：${efficacy.ifBlank { "未评估" }}")
        appendLine("标签：${tags.ifBlank { "无" }}")
    }
}

@Composable
private fun RevisitComparisonCard(
    previousVisit: com.tcm.casebook.data.entity.Visit,
    previousTongueImages: List<com.tcm.casebook.data.entity.TongueImage>,
    previousPrescription: com.tcm.casebook.data.entity.Prescription?,
    currentInspection: InspectionData,
    currentPalpation: PalpationData,
    currentChiefComplaint: String
) {
    val prevInspection = remember(previousVisit.inspection) {
        JsonUtil.fromJson(previousVisit.inspection, InspectionData())
    }
    val prevPalpation = remember(previousVisit.palpation) {
        JsonUtil.fromJson(previousVisit.palpation, PalpationData())
    }
    val prevMedicines = remember(previousPrescription) {
        previousPrescription?.let { JsonUtil.fromJsonList<MedicineItem>(it.medicines) } ?: emptyList()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = RicePaperWarm),
        border = BorderStroke(1.dp, OcherBrown.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "病情变化对比",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OcherBrown
                )
                Text(
                    "上次：${DateUtil.formatDate(previousVisit.visitDate)}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                // 左侧：上次就诊
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("上次", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = IndigoBlue)
                    Text(
                        "主诉：${previousVisit.chiefComplaint.ifBlank { "未填" }}",
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (previousTongueImages.isNotEmpty()) {
                        val first = previousTongueImages.first()
                        val bitmap = remember(first.filePath) {
                            BitmapFactory.decodeFile(first.filePath)?.asImageBitmap()
                        }
                        bitmap?.let {
                            Image(
                                bitmap = it,
                                contentDescription = "上次舌象",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                    } else {
                        Text("舌象：无", fontSize = 12.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "脉：${buildPalpationSummary(prevPalpation)}",
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "方：${previousPrescription?.formulaName?.ifBlank { "未填" } ?: "未填"}",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (prevMedicines.isNotEmpty()) {
                        Text(
                            prevMedicines.take(4).joinToString("、") { "${it.name}${it.dosage.toInt()}${it.unit}" },
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 右侧：本次差异提示
                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                    Text("本次", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CinnabarRed)
                    val chiefDiff = if (currentChiefComplaint.isBlank()) "主诉未填" else ""
                    val tongueDiff = buildDiffHint(
                        "舌" to buildInspectionSummary(prevInspection),
                        "舌" to buildInspectionSummary(currentInspection)
                    )
                    val pulseDiff = buildDiffHint(
                        "脉" to buildPalpationSummary(prevPalpation),
                        "脉" to buildPalpationSummary(currentPalpation)
                    )
                    if (chiefDiff.isNotBlank()) {
                        Text(chiefDiff, fontSize = 12.sp, color = CinnabarRed)
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    if (tongueDiff.isNotBlank()) {
                        Text(tongueDiff, fontSize = 12.sp, color = CinnabarRed)
                        Spacer(modifier = Modifier.height(2.dp))
                    } else {
                        Text("舌象：与上次一致", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    if (pulseDiff.isNotBlank()) {
                        Text(pulseDiff, fontSize = 12.sp, color = CinnabarRed)
                    } else {
                        Text("脉象：与上次一致", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

private fun buildDiffHint(labelPrev: Pair<String, String>, labelCurrent: Pair<String, String>): String {
    val (label, prev) = labelPrev
    val (_, current) = labelCurrent
    return if (prev != current && current.isNotBlank() && !current.contains("未填")) {
        "${label}象有变化：$current"
    } else ""
}

private fun parseColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Ochre
    }
}
