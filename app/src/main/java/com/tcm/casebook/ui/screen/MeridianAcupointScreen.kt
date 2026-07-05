@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Meridian
import com.tcm.casebook.data.entity.Acupoint
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MeridianAcupointScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val meridians by viewModel.allMeridians.collectAsState()
    val acupoints by viewModel.allAcupoints.collectAsState()
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var primaryTabIndex by remember { mutableIntStateOf(0) }
    val primaryTabs = listOf("经络", "穴位")

    // 经络状态
    var meridianSecondary by remember { mutableStateOf("十二经脉") }
    var meridianTertiary by remember { mutableStateOf("") }

    // 穴位状态
    var acupointSecondary by remember { mutableStateOf("五输穴") }
    var acupointTertiary by remember { mutableStateOf("") }

    // 详情弹窗状态
    var selectedMeridian by remember { mutableStateOf<Meridian?>(null) }

    // 三级分类数据
    val twelveMeridians = listOf(
        "手太阴肺经", "手阳明大肠经", "足阳明胃经", "足太阴脾经",
        "手少阴心经", "手太阳小肠经", "足太阳膀胱经", "足少阴肾经",
        "手厥阴心包经", "手少阳三焦经", "足少阳胆经", "足厥阴肝经"
    )
    val extraMeridians = listOf(
        "任脉", "督脉", "冲脉", "带脉", "阴跷脉", "阳跷脉", "阴维脉", "阳维脉"
    )
    val wushuCategories = listOf("井穴", "荥穴", "输穴", "经穴", "合穴")
    val specificCategories = listOf(
        "原穴", "络穴", "郄穴", "下合穴", "八会穴",
        "募穴", "背俞穴", "交会穴", "八脉交会穴"
    )

    // 切换主标签时重置搜索和分类
    LaunchedEffect(primaryTabIndex) {
        query = ""
        if (primaryTabIndex == 0) {
            meridianSecondary = "十二经脉"
            meridianTertiary = twelveMeridians.firstOrNull() ?: ""
        } else {
            acupointSecondary = "五输穴"
            acupointTertiary = wushuCategories.firstOrNull() ?: ""
        }
    }

    // 切换经络二级分类时重置三级分类
    LaunchedEffect(meridianSecondary) {
        meridianTertiary = when (meridianSecondary) {
            "十二经脉" -> twelveMeridians.firstOrNull() ?: ""
            "奇经八脉" -> extraMeridians.firstOrNull() ?: ""
            else -> ""
        }
    }

    // 切换穴位二级分类时重置三级分类
    LaunchedEffect(acupointSecondary) {
        acupointTertiary = when (acupointSecondary) {
            "五输穴" -> wushuCategories.firstOrNull() ?: ""
            "特定穴" -> specificCategories.firstOrNull() ?: ""
            else -> ""
        }
    }

    // 过滤后的经络数据
    val filteredMeridians = remember(
        meridians, query, primaryTabIndex, meridianSecondary, meridianTertiary
    ) {
        if (primaryTabIndex != 0) {
            emptyList()
        } else {
            meridians.filter { m ->
                !m.isDeleted &&
                m.category == meridianSecondary &&
                (meridianSecondary == "经外奇穴" || meridianTertiary.isBlank() || m.name == meridianTertiary) &&
                (query.isBlank() ||
                    m.name.contains(query) ||
                    m.indications.contains(query) ||
                    m.course.contains(query))
            }.sortedBy { it.name }
        }
    }

    // 过滤后的穴位数据
    val filteredAcupoints = remember(
        acupoints, query, primaryTabIndex, acupointSecondary, acupointTertiary
    ) {
        if (primaryTabIndex != 1) {
            emptyList()
        } else {
            acupoints.filter { a ->
                !a.isDeleted &&
                (query.isBlank() ||
                    a.name.contains(query) ||
                    a.code.contains(query, ignoreCase = true) ||
                    a.indications.contains(query)) &&
                when (acupointSecondary) {
                    "经穴" -> a.meridianName.isNotBlank()
                    else -> a.category == acupointSecondary &&
                        (acupointTertiary.isBlank() || a.subCategory == acupointTertiary)
                }
            }.sortedBy { it.name }
        }
    }

    // 穴位分组（仅经穴模式按经络分组）
    val groupedAcupoints = remember(filteredAcupoints, acupointSecondary) {
        if (acupointSecondary == "经穴") {
            filteredAcupoints
                .groupBy { it.meridianName }
                .toSortedMap(compareBy { it })
        } else {
            mapOf("" to filteredAcupoints)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "经络腧穴",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 搜索框
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("搜索名称、编码、主治...", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "清除")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // 主标签
            PrimaryTabRow(selectedTabIndex = primaryTabIndex) {
                primaryTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = primaryTabIndex == index,
                        onClick = { primaryTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            // 二级分类
            val secondaryCategories = if (primaryTabIndex == 0) {
                listOf("十二经脉", "奇经八脉", "经外奇穴")
            } else {
                listOf("五输穴", "特定穴", "经穴")
            }
            val selectedSecondary = if (primaryTabIndex == 0) {
                meridianSecondary
            } else {
                acupointSecondary
            }

            ScrollableTabRow(
                selectedTabIndex = secondaryCategories.indexOf(selectedSecondary).coerceAtLeast(0),
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                secondaryCategories.forEach { category ->
                    val selected = selectedSecondary == category
                    Tab(
                        selected = selected,
                        onClick = {
                            if (primaryTabIndex == 0) {
                                meridianSecondary = category
                            } else {
                                acupointSecondary = category
                            }
                        },
                        text = { Text(category) }
                    )
                }
            }

            // 三级分类
            val tertiaryList = when {
                primaryTabIndex == 0 && meridianSecondary == "十二经脉" -> twelveMeridians
                primaryTabIndex == 0 && meridianSecondary == "奇经八脉" -> extraMeridians
                primaryTabIndex == 1 && acupointSecondary == "五输穴" -> wushuCategories
                primaryTabIndex == 1 && acupointSecondary == "特定穴" -> specificCategories
                else -> emptyList()
            }

            val selectedTertiary = if (primaryTabIndex == 0) {
                meridianTertiary
            } else {
                acupointTertiary
            }

            if (tertiaryList.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = tertiaryList.indexOf(selectedTertiary).coerceAtLeast(0),
                    edgePadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tertiaryList.forEach { item ->
                        val selected = selectedTertiary == item
                        Tab(
                            selected = selected,
                            onClick = {
                                if (primaryTabIndex == 0) {
                                    meridianTertiary = item
                                } else {
                                    acupointTertiary = item
                                }
                            },
                            text = { Text(item, fontSize = 13.sp) }
                        )
                    }
                }
            }

            // 列表内容
            if (primaryTabIndex == 0) {
                if (filteredMeridians.isEmpty()) {
                    EmptyState("暂无经络数据")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(filteredMeridians, key = { it.meridianId }) { meridian ->
                            MeridianItem(
                                meridian = meridian,
                                onClick = { selectedMeridian = meridian }
                            )
                            Divider(modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            } else {
                if (groupedAcupoints.values.all { it.isEmpty() }) {
                    EmptyState("暂无穴位数据")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        groupedAcupoints.forEach { (groupName, items) ->
                            if (acupointSecondary == "经穴" && groupName.isNotBlank()) {
                                item(key = "group_$groupName") {
                                    Text(
                                        text = groupName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = Ochre,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                            items(items, key = { it.acupointId }) { acupoint ->
                                AcupointItem(acupoint = acupoint)
                                Divider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // 经络详情占位对话框
    selectedMeridian?.let { meridian ->
        AlertDialog(
            onDismissRequest = { selectedMeridian = null },
            title = {
                Text(
                    text = meridian.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "分类：${meridian.category}",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (meridian.course.isNotBlank()) {
                        Text(
                            text = "循行路线：${meridian.course}",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    if (meridian.connection.isNotBlank()) {
                        Text(
                            text = "属络关系：${meridian.connection}",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    if (meridian.indications.isNotBlank()) {
                        Text(
                            text = "主治概要：${meridian.indications}",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMeridian = null }) {
                    Text("关闭")
                }
            }
        )
    }
}

@Composable
private fun MeridianItem(
    meridian: Meridian,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = meridian.name,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        if (meridian.course.isNotBlank()) {
            Text(
                text = meridian.course,
                fontSize = 13.sp,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun AcupointItem(acupoint: Acupoint) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = acupoint.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (acupoint.code.isNotBlank()) {
                Text(
                    text = " (${acupoint.code})",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (acupoint.meridianName.isNotBlank()) {
                Text(
                    text = acupoint.meridianName,
                    fontSize = 13.sp,
                    color = Ochre
                )
            }
            if (acupoint.location.isNotBlank()) {
                if (acupoint.meridianName.isNotBlank()) {
                    Text(
                        text = " · ",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = acupoint.location,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
