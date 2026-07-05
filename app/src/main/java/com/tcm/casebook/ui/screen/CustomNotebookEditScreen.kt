package com.tcm.casebook.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.CustomNotebookItem
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.launch
import java.io.File
import java.util.*

@Composable
fun CustomNotebookEditScreen(
    navController: NavController,
    itemId: Long,
    moduleId: Long,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var imagePaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(itemId != 0L) }

    LaunchedEffect(itemId) {
        if (itemId != 0L) {
            viewModel.repo.getCustomNotebookItem(itemId)?.let { item ->
                title = item.title
                content = item.content
                imagePaths = JsonUtil.fromJsonList(item.images ?: "")
            }
        }
        isLoading = false
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val copiedPath = copyImageToAppFiles(context, uri)
            copiedPath?.let { path ->
                imagePaths = imagePaths + path
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (itemId == 0L) "新建笔记" else "编辑笔记",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { imagePicker.launch("image/*") }) {
                        Icon(Icons.Default.Image, contentDescription = "插入图片")
                    }
                    IconButton(onClick = {
                        scope.launch {
                            val now = System.currentTimeMillis()
                            val item = CustomNotebookItem(
                                itemId = itemId,
                                moduleId = moduleId,
                                title = title.trim(),
                                content = content,
                                images = if (imagePaths.isEmpty()) null else JsonUtil.toJson(imagePaths),
                                updatedAt = now,
                                createdAt = if (itemId == 0L) now else (viewModel.repo.getCustomNotebookItem(itemId)?.createdAt ?: now)
                            )
                            if (itemId == 0L) {
                                viewModel.repo.saveCustomNotebookItem(item)
                            } else {
                                viewModel.repo.updateCustomNotebookItem(item)
                            }
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "保存")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator(color = Ochre)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("内容") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp),
                    minLines = 8,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (imagePaths.isNotEmpty()) {
                    Text("已插入图片：", fontSize = 14.sp, color = Color.Gray)
                    imagePaths.forEach { path ->
                        Text(path, fontSize = 12.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Button(
                    onClick = {
                        scope.launch {
                            val now = System.currentTimeMillis()
                            val item = CustomNotebookItem(
                                itemId = itemId,
                                moduleId = moduleId,
                                title = title.trim(),
                                content = content,
                                images = if (imagePaths.isEmpty()) null else JsonUtil.toJson(imagePaths),
                                updatedAt = now,
                                createdAt = if (itemId == 0L) now else (viewModel.repo.getCustomNotebookItem(itemId)?.createdAt ?: now)
                            )
                            if (itemId == 0L) {
                                viewModel.repo.saveCustomNotebookItem(item)
                            } else {
                                viewModel.repo.updateCustomNotebookItem(item)
                            }
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("保存")
                }
            }
        }
    }
}

private fun copyImageToAppFiles(context: android.content.Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "notebook_images").apply { mkdirs() }
        val ext = context.contentResolver.getType(uri)?.substringAfter("/") ?: "jpg"
        val destFile = File(dir, "${UUID.randomUUID()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
