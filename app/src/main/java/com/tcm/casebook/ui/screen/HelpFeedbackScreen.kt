@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun HelpFeedbackScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val tabs = listOf("功能导览", "操作手册", "关于与反馈")
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "帮助与反馈",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, fontSize = 14.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            when (selectedTab) {
                0 -> FeatureTourPage(navController)
                1 -> ManualPage()
                2 -> AboutFeedbackPage(viewModel)
            }
        }
    }
}

@Composable
private fun FeatureTourPage(navController: NavController) {
    val navBarHeight = LocalNavBarHeight.current
    val features = listOf(
        Triple("初诊录入", "记录新患者首次就诊信息，建立完整中医档案。", "visit_workshop?patientId=0"),
        Triple("复诊管理", "快速调用历史患者，连续记录每次就诊变化。", "quick_revisit"),
        Triple("患者档案", "查看全部患者列表与个人就诊时间轴。", "patients"),
        Triple("知识库工坊", "管理中药、方剂、中成药等个人知识库。", "knowledge_workshop"),
        Triple("典籍阅览室", "导入与阅读中医电子书，支持目录与笔记。", "ebook_shelf"),
        Triple("数据导出", "将患者、医案、知识库备份为本地文件。", "data_export")
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = navBarHeight + 16.dp)
    ) {
        features.forEach { (title, desc, route) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { navController.navigate(route) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Ochre.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = Ochre,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 13.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "跳转", tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun ManualPage() {
    val navBarHeight = LocalNavBarHeight.current
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("help_manual", Context.MODE_PRIVATE) }
    val manuals = listOf(
        "如何完成一次初诊" to "进入首页点击新建初诊，填写患者基本信息、四诊资料、辨证与处方后保存。",
        "如何导入电子书" to "在典籍阅览室点击导入，选择本地 MD 或 TXT 文件，确认章节后即可阅读。",
        "如何批量导入药典" to "在知识库工坊选择中药页，点击导入按钮按模板格式一次性导入药材。",
        "如何自定义就诊模板" to "进入模板工坊，基于基础问诊模式增删字段，保存为常用模板。"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = navBarHeight + 16.dp)
    ) {
        manuals.forEachIndexed { index, (title, content) ->
            var favorite by remember { mutableStateOf(prefs.getBoolean("manual_$index", false)) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            favorite = !favorite
                            prefs.edit().putBoolean("manual_$index", favorite).apply()
                        }) {
                            Icon(
                                if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "收藏",
                                tint = if (favorite) Ochre else Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Ochre.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("步骤占位图", color = Color.Gray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(content, fontSize = 14.sp, color = Color.DarkGray)
                }
            }
        }
    }
}

@Composable
private fun AboutFeedbackPage(viewModel: MainViewModel) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val navBarHeight = LocalNavBarHeight.current
    var feedback by remember { mutableStateOf("") }
    var dbPath by remember { mutableStateOf("") }
    var logPath by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        dbPath = viewModel.repo.getDatabasePath()
        logPath = context.getExternalFilesDir(null)?.absolutePath
            ?: context.filesDir.absolutePath
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = navBarHeight + 16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("方知·中医医案录", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ochre)
                Text("版本号：v3.0.0", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("开发者信息", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("石菖蒲", fontSize = 14.sp)
                Text("邮箱：2132684757@qq.com", fontSize = 14.sp)
                Text("微信号：goufugui8888wxw", fontSize = 14.sp)
                Text("公众号：青蘘", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("数据库路径", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    dbPath,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            clipboard.setText(AnnotatedString(dbPath))
                            Toast.makeText(context, "路径已复制", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 4.dp)
                )
                Text("长按可复制路径", fontSize = 12.sp, color = Color.LightGray)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("提交反馈", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = feedback,
            onValueChange = { feedback = it },
            placeholder = { Text("请输入您遇到的问题或建议…") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            minLines = 4,
            maxLines = 6,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                val deviceInfo = """
                    应用：方知·中医医案录 v3.0.0
                    设备：${Build.MANUFACTURER} ${Build.MODEL}
                    系统：Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
                    数据库路径：$dbPath
                    日志路径：$logPath/app_feedback.log
                    反馈内容：
                    $feedback
                """.trimIndent()
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "方知·中医医案录 用户反馈")
                    putExtra(Intent.EXTRA_TEXT, deviceInfo)
                }
                context.startActivity(Intent.createChooser(intent, "发送反馈"))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Ochre),
            shape = RoundedCornerShape(12.dp),
            enabled = feedback.isNotBlank()
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("提交反馈")
        }
    }
}
