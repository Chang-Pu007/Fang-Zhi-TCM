@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.supabase.SupabaseClientManager
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LocalDrawerState
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.AuthViewModel
import com.tcm.casebook.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val drawerState = LocalDrawerState.current
    val scope = rememberCoroutineScope()
    val navBarHeight = LocalNavBarHeight.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val prefs = remember { context.getSharedPreferences("app_settings", Context.MODE_PRIVATE) }
    var doctorName by remember { mutableStateOf(prefs.getString("doctor_name", "") ?: "") }
    var showNameDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "我的",
                actions = {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "打开抽屉", tint = Ochre)
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(navController, "profile") }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = navBarHeight + 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Ochre.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = doctorName.take(1).ifBlank { "医" },
                        fontSize = 28.sp,
                        color = Ochre,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doctorName.ifBlank { "医师姓名" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (doctorName.isBlank()) "点击设置姓名" else "点击修改姓名",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                IconButton(onClick = { showNameDialog = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Ochre)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 社区账号状态
            val currentUser by SupabaseClientManager.currentUser.collectAsState()
            val authViewModel: AuthViewModel = viewModel()
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (currentUser != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("已登录", fontSize = 16.sp)
                            Text(currentUser?.email ?: "", fontSize = 13.sp, color = Color.Gray)
                        }
                        TextButton(onClick = { authViewModel.signOut() }) {
                            Text("退出", color = Color.Gray)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("未登录社区账号", fontSize = 16.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { navController.navigate("auth") }) {
                            Text("登录/注册", color = Ochre)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("常用入口", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            ProfileMenuItem(
                icon = Icons.Default.Groups,
                label = "社区",
                onClick = { navController.navigate("community") }
            )
            ProfileMenuItem(
                icon = Icons.Default.Delete,
                label = "回收站",
                onClick = { navController.navigate("recycle_bin") }
            )
            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                label = "帮助与反馈",
                onClick = { navController.navigate("help_feedback") }
            )
            ProfileMenuItem(
                icon = Icons.Default.Settings,
                label = "系统设置",
                onClick = { navController.navigate("system_settings") }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("关于", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("方知·中医医案录 v3.0.0", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    var dbPath by remember { mutableStateOf("") }
                    LaunchedEffect(Unit) { dbPath = viewModel.repo.getDatabasePath() }
                    Text(
                        text = "数据库路径：$dbPath",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                clipboard.setText(AnnotatedString(dbPath))
                                android.widget.Toast.makeText(context, "路径已复制", android.widget.Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 4.dp)
                    )
                    Text("长按可复制路径", fontSize = 11.sp, color = Color.LightGray)
                }
            }
        }
    }

    if (showNameDialog) {
        var input by remember { mutableStateOf(doctorName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("设置医师姓名") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    label = { Text("姓名") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        doctorName = input.trim()
                        prefs.edit().putString("doctor_name", doctorName).apply()
                        showNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Ochre, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = "进入", tint = Color.Gray)
        }
    }
}
