@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.OliveGreen
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

val LocalDrawerState = staticCompositionLocalOf<DrawerState> {
    error("LocalDrawerState not provided")
}

@Composable
fun AppDrawer(
    navController: NavController,
    drawerState: DrawerState,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var doctorName by remember { mutableStateOf(prefs.getString("doctor_name", "") ?: "") }
    var showNameEditDialog by remember { mutableStateOf(false) }
    val stats by viewModel.statistics.collectAsState()

    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.75f)
            .widthIn(max = 320.dp),
        drawerContainerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 顶部个人资料区
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Ochre, OliveGreen)
                        )
                    )
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "关闭抽屉",
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = doctorName.take(1).ifBlank { "医" },
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ochre
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.clickable { showNameEditDialog = true }
                        ) {
                            Text(
                                text = doctorName.ifBlank { "医师姓名" },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "点击设置姓名",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "患者 ${stats.first}  |  就诊 ${stats.second}  |  医案 ${stats.third}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Text(
                        text = "数据最后备份：2026-06-24",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            // 核心功能
            DrawerSection(title = "核心功能") {
                DrawerItem(Icons.Default.MedicalServices, "就诊工作台", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("visit_workshop?patientId=0")
                }
                DrawerItem(Icons.AutoMirrored.Filled.LibraryBooks, "医案文库", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("cases")
                }
                DrawerItem(Icons.Default.People, "患者档案", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("patients")
                }
                DrawerItem(Icons.Default.Groups, "社区", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("community")
                }
                DrawerItem(Icons.Default.Search, "全局检索", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("global_search")
                }
            }

            // 知识典籍
            DrawerSection(title = "知识典籍") {
                DrawerItem(Icons.AutoMirrored.Filled.MenuBook, "经典书架", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("ebook_shelf")
                }
                DrawerItem(Icons.Default.School, "知识库工坊", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("knowledge")
                }
                DrawerItem(Icons.AutoMirrored.Filled.Article, "常用方笺", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("favorite_formula")
                }
                DrawerItem(Icons.Default.SwapHoriz, "计量转换", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("unit_convert")
                }
            }

            // 数据与工具
            DrawerSection(title = "数据与工具") {
                DrawerItem(Icons.Default.CloudUpload, "导出数据", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("profile")
                }
                DrawerItem(Icons.Default.Download, "导入数据", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("classic")
                }
                DrawerItem(Icons.Default.DeleteOutline, "回收站", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("recycle_bin")
                }
                DrawerItem(Icons.Default.BarChart, "使用统计", Ochre) {
                    scope.launch { drawerState.close() }
                    navController.navigate("usage_stats")
                }
            }

            // 个性化与系统
            DrawerSection(title = "个性化与系统") {
                DrawerItem(Icons.Default.Palette, "外观设置", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("appearance_settings")
                }
                DrawerItem(Icons.AutoMirrored.Filled.Label, "标签管理", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("tag_manager/syndrome")
                }
                DrawerItem(Icons.Default.Description, "模板工坊", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("template_manager")
                }
                DrawerItem(Icons.Default.Settings, "系统设置", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("system_settings")
                }
                DrawerItem(Icons.AutoMirrored.Filled.HelpOutline, "帮助与反馈", OliveGreen) {
                    scope.launch { drawerState.close() }
                    navController.navigate("help_feedback")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 底部操作栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { scope.launch { drawerState.close() } }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("退出", color = Color.DarkGray)
                }
                TextButton(
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("switch_account")
                    }
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("切换账号", color = Color.DarkGray)
                }
            }
        }
    }

    if (showNameEditDialog) {
        var input by remember { mutableStateOf(doctorName) }
        AlertDialog(
            onDismissRequest = { showNameEditDialog = false },
            title = { Text("设置姓名") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    label = { Text("医师姓名") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newName = input.trim()
                        doctorName = newName
                        prefs.edit().putString("doctor_name", newName).apply()
                        showNameEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showNameEditDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun DrawerSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5F5F0))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun DrawerItem(icon: ImageVector, label: String, iconTint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, fontSize = 15.sp, color = Color.DarkGray)
    }
}
