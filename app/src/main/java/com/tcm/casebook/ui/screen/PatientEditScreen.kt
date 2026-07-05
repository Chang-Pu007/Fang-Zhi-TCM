@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Patient
import com.tcm.casebook.data.entity.PatientDraft
import com.tcm.casebook.data.entity.PatientFemaleHistory
import com.tcm.casebook.data.entity.PatientFieldConfig
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.data.model.FemaleHistory
import com.tcm.casebook.data.model.PatientEditDraft
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.component.MultiChoiceChips
import com.tcm.casebook.ui.component.SectionTitle
import com.tcm.casebook.ui.component.ToggleButtonGroup
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PatientEditScreen(
    navController: NavController,
    patientId: Long,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val navBarHeight = LocalNavBarHeight.current
    val fieldConfigs by viewModel.patientFieldConfigs.collectAsState()
    val allTags by viewModel.allTags.collectAsState()

    val isNewPatient = patientId == 0L
    var draft by remember { mutableStateOf(PatientEditDraft()) }
    var originalPatient by remember { mutableStateOf<Patient?>(null) }
    var draftLoaded by remember { mutableStateOf(false) }

    // 草稿恢复对话框
    var showDraftResume by remember { mutableStateOf(false) }
    var pendingDraft by remember { mutableStateOf<PatientEditDraft?>(null) }

    // 加载现有患者或草稿
    LaunchedEffect(patientId) {
        viewModel.clearExpiredPatientDrafts()
        if (isNewPatient) {
            // 查询最近 30 天内的草稿
            val since = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
            viewModel.getRecentPatientDraft(since) { dbDraft ->
                if (dbDraft != null) {
                    val parsed = JsonUtil.fromJson<PatientEditDraft>(dbDraft.draftJson, PatientEditDraft())
                    if (parsed.name.isNotBlank() || parsed.phone.isNotBlank()) {
                        pendingDraft = parsed
                        showDraftResume = true
                    }
                }
                draftLoaded = true
            }
        } else {
            viewModel.repo.getPatientById(patientId)?.let { patient ->
                originalPatient = patient
                viewModel.getPatientCustomValues(patientId) { customValues ->
                    viewModel.getPatientFemaleHistory(patientId) { history ->
                        draft = PatientEditDraft(
                            draftId = patient.patientId,
                            name = patient.name,
                            gender = patient.gender,
                            birthDate = DateUtil.formatDate(patient.birthDate),
                            marriage = patient.marriage,
                            occupation = patient.occupation,
                            address = patient.address,
                            phone = patient.phone,
                            medicalHistory = patient.medicalHistory,
                            surgeryHistory = patient.surgeryHistory,
                            allergyHistory = patient.allergyHistory,
                            familyHistory = patient.familyHistory,
                            customValues = customValues,
                            femaleHistory = history?.let { JsonUtil.fromJson(it.detailsJson, FemaleHistory()) } ?: FemaleHistory()
                        )
                        draftLoaded = true
                    }
                }
            } ?: run { draftLoaded = true }
        }
    }

    // 延迟 3 秒自动保存草稿
    LaunchedEffect(draft) {
        if (!draftLoaded) return@LaunchedEffect
        delay(3000)
        if (isNewPatient && (draft.name.isNotBlank() || draft.phone.isNotBlank())) {
            viewModel.savePatientDraft(PatientDraft(draftJson = JsonUtil.toJson(draft)))
        }
    }

    // 生命周期 / 后台 / 返回 立即保存草稿
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (isNewPatient && (draft.name.isNotBlank() || draft.phone.isNotBlank())) {
                    scope.launch {
                        viewModel.repo.savePatientDraft(PatientDraft(draftJson = JsonUtil.toJson(draft)))
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler {
        if (isNewPatient && (draft.name.isNotBlank() || draft.phone.isNotBlank())) {
            scope.launch {
                viewModel.repo.savePatientDraft(PatientDraft(draftJson = JsonUtil.toJson(draft)))
                navController.popBackStack()
            }
        } else {
            navController.popBackStack()
        }
    }

    fun savePatient() {
        if (draft.name.isBlank() && draft.phone.isBlank()) {
            Toast.makeText(context, "请至少输入患者姓名", Toast.LENGTH_SHORT).show()
            return
        }
        val birth = DateUtil.parseDate(draft.birthDate)
        val now = System.currentTimeMillis()
        val patient = Patient(
            patientId = originalPatient?.patientId ?: 0,
            name = draft.name,
            gender = draft.gender,
            birthDate = birth,
            age = if (birth > 0) DateUtil.calculateAge(birth) else 0,
            marriage = draft.marriage,
            occupation = draft.occupation,
            address = draft.address,
            phone = draft.phone,
            medicalHistory = draft.medicalHistory,
            surgeryHistory = draft.surgeryHistory,
            allergyHistory = draft.allergyHistory,
            familyHistory = draft.familyHistory,
            femaleProfile = originalPatient?.femaleProfile ?: "",
            maleProfile = originalPatient?.maleProfile ?: "",
            marked = originalPatient?.marked ?: false,
            createdAt = originalPatient?.createdAt ?: now,
            updatedAt = now
        )
        scope.launch {
            val savedId = viewModel.repo.savePatient(patient)
            viewModel.repo.savePatientCustomValues(savedId, draft.customValues)
            viewModel.repo.savePatientFemaleHistory(
                PatientFemaleHistory(
                    patientId = savedId,
                    detailsJson = JsonUtil.toJson(draft.femaleHistory),
                    updatedAt = now
                )
            )
            if (isNewPatient) viewModel.repo.clearAllPatientDrafts()
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isNewPatient) "新建患者" else "编辑患者",
                onBack = {
                    if (isNewPatient && (draft.name.isNotBlank() || draft.phone.isNotBlank())) {
                        scope.launch {
                            viewModel.repo.savePatientDraft(PatientDraft(draftJson = JsonUtil.toJson(draft)))
                            navController.popBackStack()
                        }
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = navBarHeight + 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = draft.name,
                onValueChange = { draft = draft.copy(name = it) },
                label = { Text("姓名 *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleButtonGroup(
                    options = listOf("男", "女"),
                    selected = draft.gender,
                    onSelect = { draft = draft.copy(gender = it) },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.birthDate,
                    onValueChange = { draft = draft.copy(birthDate = it) },
                    label = { Text("出生年月 yyyy-MM-dd") },
                    modifier = Modifier.weight(1.5f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.phone,
                onValueChange = { draft = draft.copy(phone = it) },
                label = { Text("电话") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.address,
                onValueChange = { draft = draft.copy(address = it) },
                label = { Text("常住地址") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.marriage,
                onValueChange = { draft = draft.copy(marriage = it) },
                label = { Text("婚姻状况") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.occupation,
                onValueChange = { draft = draft.copy(occupation = it) },
                label = { Text("职业") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.medicalHistory,
                onValueChange = { draft = draft.copy(medicalHistory = it) },
                label = { Text("既往史") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.surgeryHistory,
                onValueChange = { draft = draft.copy(surgeryHistory = it) },
                label = { Text("手术史") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.allergyHistory,
                onValueChange = { draft = draft.copy(allergyHistory = it) },
                label = { Text("过敏史") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = draft.familyHistory,
                onValueChange = { draft = draft.copy(familyHistory = it) },
                label = { Text("家族史") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // 自定义字段
            val customFields = fieldConfigs.filter { !isBuiltinField(it.fieldName) }
            if (customFields.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle("自定义字段")
                customFields.sortedBy { it.sortOrder }.forEach { config ->
                    CustomFieldEditor(
                        config = config,
                        value = draft.customValues[config.fieldName] ?: "",
                        onChange = { value ->
                            draft = draft.copy(customValues = draft.customValues.toMutableMap().apply { put(config.fieldName, value) })
                        }
                    )
                }
            }

            // 女性专项
            if (draft.gender == "女") {
                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle("女性专项")
                FemaleHistorySection(
                    history = draft.femaleHistory,
                    allTags = allTags,
                    onAddTag = { viewModel.saveTag(it) },
                    onChange = { draft = draft.copy(femaleHistory = it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { savePatient() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("保存", fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDraftResume && pendingDraft != null) {
        AlertDialog(
            onDismissRequest = { showDraftResume = false },
            title = { Text("检测到未完成的建档信息") },
            text = { Text("是否继续编辑上次草稿？") },
            confirmButton = {
                Button(
                    onClick = {
                        draft = pendingDraft!!
                        showDraftResume = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("继续编辑") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDraftResume = false
                    scope.launch { viewModel.repo.clearAllPatientDrafts() }
                }) { Text("废弃重填") }
            }
        )
    }
}

internal fun isBuiltinField(name: String): Boolean {
    return name in setOf("姓名", "性别", "出生年月", "年龄", "电话", "常住地址", "婚姻状况", "职业", "既往史", "手术史", "过敏史", "家族史")
}

@Composable
private fun CustomFieldEditor(
    config: PatientFieldConfig,
    value: String,
    onChange: (String) -> Unit
) {
    val options = remember(config.optionsJson) { JsonUtil.fromJson<List<String>>(config.optionsJson, emptyList()) }
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(config.fieldName + if (config.isRequired) " *" else "", fontSize = 14.sp)
        when (config.fieldType) {
            "text" -> OutlinedTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            "textarea" -> OutlinedTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            "number" -> OutlinedTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            "date" -> OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text("yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            "single_tag" -> ToggleButtonGroup(
                options = options,
                selected = value,
                onSelect = onChange,
                modifier = Modifier.fillMaxWidth()
            )
            "multi_tag" -> {
                val selected = remember(value) { if (value.isBlank()) emptyList() else value.split(",") }
                MultiChoiceChips(
                    options = options,
                    selected = selected,
                    onToggle = { item ->
                        val newList = if (selected.contains(item)) selected - item else selected + item
                        onChange(newList.joinToString(","))
                    }
                )
            }
            "switch" -> Switch(
                checked = value == "true",
                onCheckedChange = { onChange(if (it) "true" else "false") }
            )
        }
    }
}
