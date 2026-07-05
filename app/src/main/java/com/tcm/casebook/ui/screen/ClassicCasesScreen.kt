@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.FamousDoctorCase
import com.tcm.casebook.data.entity.MedicalCase
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.SwipeableItem
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.FilterPrefManager
import kotlinx.coroutines.launch

@Composable
fun ClassicCasesScreen(
    navController: NavController,
    initialTab: Int = 0,
    viewModel: MainViewModel = viewModel()
) {
    val tabs = listOf("名家医案", "个人医案")
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var showFilterSheet by remember { mutableStateOf(false) }

    // 筛选状态
    var filterDynasty by remember { mutableStateOf("") }
    var filterDoctor by remember { mutableStateOf("") }
    var filterDisease by remember { mutableStateOf("") }
    var filterMarkedOnly by remember { mutableStateOf(false) }
    var filterNoteOnly by remember { mutableStateOf(false) }

    val famousCases by viewModel.allFamousDoctorCases.collectAsState()
    val cases by viewModel.allCases.collectAsState()
    val visits by viewModel.recentVisits.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val dynasties = remember(famousCases) {
        val defaults = famousCases.map { it.dynasty }.filter { it.isNotBlank() }.distinct().sorted()
        FilterPrefManager.getDynasties(context, defaults)
    }
    val doctors = remember(famousCases) {
        val defaults = famousCases.map { it.doctorName }.filter { it.isNotBlank() }.distinct().sorted()
        FilterPrefManager.getDoctors(context, defaults)
    }
    val diseases = remember(famousCases) {
        val defaults = famousCases.map { it.title }.filter { it.isNotBlank() }.distinct().sorted()
        FilterPrefManager.getDiseases(context, defaults)
    }

    val filteredFamous = remember(searchQuery, filterDynasty, filterDoctor, filterDisease, filterMarkedOnly, filterNoteOnly, famousCases) {
        famousCases.filter { case ->
            val matchQuery = searchQuery.isBlank() ||
                    case.title.contains(searchQuery) ||
                    case.doctorName.contains(searchQuery) ||
                    case.caseText.contains(searchQuery) ||
                    case.prescriptionName.contains(searchQuery) ||
                    case.tags.contains(searchQuery)
            val matchDynasty = filterDynasty.isBlank() || case.dynasty == filterDynasty
            val matchDoctor = filterDoctor.isBlank() || case.doctorName == filterDoctor
            val matchDisease = filterDisease.isBlank() || case.title == filterDisease
            val matchMarked = !filterMarkedOnly || case.isMarked
            val matchNote = !filterNoteOnly || case.personalNote.isNotBlank()
            matchQuery && matchDynasty && matchDoctor && matchDisease && matchMarked && matchNote
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "医案",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    FloatingActionButton(
                        onClick = { navController.navigate("famous_case_edit") },
                        containerColor = Color(0xFF5A9E8F)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "新增名医医案", tint = Color.White)
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { navController.navigate("cases") },
                        containerColor = Color(0xFF5A9E8F)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = "新增医案", tint = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            // Tab
            Row(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = title,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) Color(0xFF5A9E8F) else Color.Gray
                            )
                            if (selected) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(2.dp)
                                        .background(Color(0xFF5A9E8F))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 搜索栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜病名、证型、症状、医家、方剂", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF5A9E8F),
                        unfocusedBorderColor = Color(0xFFCCCCCC)
                    )
                )
                IconButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier
                        .size(44.dp)
                        .border(0.5.dp, Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = "筛选", tint = Color(0xFF666666))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> {
                    if (filteredFamous.isEmpty()) {
                        EmptyCaseState(
                            famousCases = famousCases,
                            navController = navController
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredFamous, key = { it.caseId }) { case ->
                                FamousCaseItemV2(
                                    case = case,
                                    navController = navController,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
                1 -> {
                    val filteredPersonal = cases.filter {
                        searchQuery.isBlank() || it.title.contains(searchQuery)
                    }
                    if (filteredPersonal.isEmpty()) {
                        EmptyState("暂无个人医案。在就诊记录中可升级为医案。")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(filteredPersonal, key = { it.caseId }) { case ->
                                val visit = visits.find { it.visitId == case.visitId }
                                PersonalCaseItem(
                                    case = case,
                                    visitChiefComplaint = visit?.chiefComplaint ?: "",
                                    navController = navController,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            dynasties = dynasties,
            doctors = doctors,
            diseases = diseases,
            selectedDynasty = filterDynasty,
            selectedDoctor = filterDoctor,
            selectedDisease = filterDisease,
            markedOnly = filterMarkedOnly,
            noteOnly = filterNoteOnly,
            onDynastyChange = { filterDynasty = it },
            onDoctorChange = { filterDoctor = it },
            onDiseaseChange = { filterDisease = it },
            onMarkedChange = { filterMarkedOnly = it },
            onNoteChange = { filterNoteOnly = it },
            onDismiss = { showFilterSheet = false },
            onClear = {
                filterDynasty = ""
                filterDoctor = ""
                filterDisease = ""
                filterMarkedOnly = false
                filterNoteOnly = false
            },
            onDynastiesUpdate = { FilterPrefManager.saveDynasties(context, it) },
            onDoctorsUpdate = { FilterPrefManager.saveDoctors(context, it) },
            onDiseasesUpdate = { FilterPrefManager.saveDiseases(context, it) }
        )
    }
}

@Composable
private fun FamousCaseItemV2(
    case: FamousDoctorCase,
    navController: NavController,
    viewModel: MainViewModel
) {
    SwipeableItem(
        onEdit = { navController.navigate("famous_case_edit/${case.caseId}") },
        onDelete = { viewModel.deleteFamousDoctorCaseToRecycleBin(case) },
        onMark = { viewModel.toggleFamousDoctorCaseMark(case) },
        isMarked = case.isMarked
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("famous_case_detail/${case.caseId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        case.title.ifBlank { "未命名医案" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF333333),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${case.doctorName} · ${case.dynasty}",
                        fontSize = 12.sp,
                        color = Color(0xFF999999)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (case.caseText.isNotBlank()) {
                    Text(
                        case.caseText.take(50) + if (case.caseText.length > 50) "…" else "",
                        fontSize = 13.sp,
                        color = Color(0xFF666666),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        case.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(4).forEach { tag ->
                            TagChipV2(tag)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (case.personalNote.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "有笔记",
                                tint = Color(0xFF5A9E8F),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (case.isMarked) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "已收藏",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagChipV2(text: String) {
    Box(
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(4.dp))
            .border(0.5.dp, Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 11.sp, color = Color(0xFF666666))
    }
}

@Composable
private fun EmptyCaseState(
    famousCases: List<FamousDoctorCase>,
    navController: NavController
) {
    val recent = remember(famousCases) { famousCases.sortedByDescending { it.updatedAt }.take(3) }
    val marked = remember(famousCases) { famousCases.filter { it.isMarked }.take(3) }
    val review = remember(famousCases) { famousCases.filter { it.personalNote.isBlank() && it.symptoms.isNotBlank() }.take(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
    ) {
        if (recent.isNotEmpty()) {
            SectionHeader("最近阅读")
            recent.forEach { case ->
                CompactCaseRow(case) { navController.navigate("famous_case_detail/${case.caseId}") }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        if (marked.isNotEmpty()) {
            SectionHeader("我的收藏")
            marked.forEach { case ->
                CompactCaseRow(case) { navController.navigate("famous_case_detail/${case.caseId}") }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        if (review.isNotEmpty()) {
            SectionHeader("待复盘")
            review.forEach { case ->
                CompactCaseRow(case) { navController.navigate("famous_case_detail/${case.caseId}") }
            }
        }
        if (recent.isEmpty() && marked.isEmpty() && review.isEmpty()) {
            EmptyState("暂无名家医案")
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF333333),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun CompactCaseRow(case: FamousDoctorCase, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = case.title,
            fontSize = 14.sp,
            color = Color(0xFF333333),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${case.doctorName}",
            fontSize = 12.sp,
            color = Color(0xFF999999)
        )
    }
    Divider(color = Color(0xFFEEEEEE), thickness = 0.5.dp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    dynasties: List<String>,
    doctors: List<String>,
    diseases: List<String>,
    selectedDynasty: String,
    selectedDoctor: String,
    selectedDisease: String,
    markedOnly: Boolean,
    noteOnly: Boolean,
    onDynastyChange: (String) -> Unit,
    onDoctorChange: (String) -> Unit,
    onDiseaseChange: (String) -> Unit,
    onMarkedChange: (Boolean) -> Unit,
    onNoteChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onDynastiesUpdate: (List<String>) -> Unit,
    onDoctorsUpdate: (List<String>) -> Unit,
    onDiseasesUpdate: (List<String>) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("筛选", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TextButton(onClick = onClear) { Text("清空", color = Color(0xFF5A9E8F)) }
            }
            Spacer(modifier = Modifier.height(12.dp))

            FilterGroup("朝代", dynasties, selectedDynasty, onDynastyChange, onDynastiesUpdate)
            Spacer(modifier = Modifier.height(12.dp))
            FilterGroup("医家", doctors, selectedDoctor, onDoctorChange, onDoctorsUpdate)
            Spacer(modifier = Modifier.height(12.dp))
            FilterGroup("病名", diseases, selectedDisease, onDiseaseChange, onDiseasesUpdate)
            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = markedOnly, onCheckedChange = onMarkedChange, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF5A9E8F)))
                Text("仅看收藏", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = noteOnly, onCheckedChange = onNoteChange, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF5A9E8F)))
                Text("仅看有笔记", fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FilterGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onOptionsUpdate: (List<String>) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf("") }
    var showAddInput by remember { mutableStateOf(false) }
    var newItem by remember { mutableStateOf("") }

    Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF666666))
    Spacer(modifier = Modifier.height(6.dp))
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChipV2("全部", selected.isBlank()) { onSelect("") }
        options.forEach { opt ->
            var showMenu by remember { mutableStateOf(false) }
            Box {
                FilterChipV2(opt, selected == opt) { onSelect(opt) }
                if (showMenu) {
                    AlertDialog(
                        onDismissRequest = { showMenu = false },
                        title = { Text("编辑标签") },
                        text = { Text("对 \"$opt\" 进行操作") },
                        confirmButton = {
                            TextButton(onClick = {
                                editingItem = opt
                                showEditDialog = true
                                showMenu = false
                            }) { Text("修改", color = Color(0xFF5A9E8F)) }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                onOptionsUpdate(options.filter { it != opt })
                                showMenu = false
                            }) { Text("删除", color = Color.Red) }
                        }
                    )
                }
            }
        }
        if (showAddInput) {
            OutlinedTextField(
                value = newItem,
                onValueChange = { newItem = it },
                modifier = Modifier.width(100.dp),
                singleLine = true,
                shape = RoundedCornerShape(4.dp)
            )
            TextButton(onClick = {
                if (newItem.isNotBlank() && !options.contains(newItem)) {
                    onOptionsUpdate(options + newItem.trim())
                }
                showAddInput = false
                newItem = ""
            }) { Text("+", color = Color(0xFF5A9E8F)) }
        } else {
            IconButton(onClick = { showAddInput = true }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Add, contentDescription = "添加", tint = Color(0xFF5A9E8F), modifier = Modifier.size(18.dp))
            }
        }
    }

    if (showEditDialog) {
        var editText by remember { mutableStateOf(editingItem) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("修改标签") },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editText.isNotBlank()) {
                        onOptionsUpdate(options.map { if (it == editingItem) editText.trim() else it })
                    }
                    showEditDialog = false
                }) { Text("保存", color = Color(0xFF5A9E8F)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun FilterChipV2(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                if (selected) Color(0xFF5A9E8F) else Color.White,
                RoundedCornerShape(4.dp)
            )
            .border(0.5.dp, if (selected) Color(0xFF5A9E8F) else Color(0xFFCCCCCC), RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = if (selected) Color.White else Color(0xFF666666)
        )
    }
}

@Composable
private fun PersonalCaseItem(
    case: MedicalCase,
    visitChiefComplaint: String,
    navController: NavController,
    viewModel: MainViewModel
) {
    SwipeableItem(
        onEdit = { navController.navigate("case_edit/${case.visitId}/${case.templateId}") },
        onDelete = { viewModel.deleteCaseToRecycleBin(case) },
        onMark = { viewModel.toggleCaseMark(case) },
        isMarked = case.isMarked
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate("case_detail/${case.caseId}") },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    case.title.ifBlank { "未命名医案" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "日期：${DateUtil.formatDate(case.updatedAt)}",
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
                if (visitChiefComplaint.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        visitChiefComplaint.split("、").map { it.trim() }.filter { it.isNotBlank() }.take(4).forEach { tag ->
                            TagChipV2(tag)
                        }
                    }
                }
            }
        }
    }
}
