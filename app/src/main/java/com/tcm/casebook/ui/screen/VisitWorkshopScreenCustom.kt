@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.tcm.casebook.ui.screen

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tcm.casebook.data.entity.CustomGroup
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.util.JsonUtil
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

/**
 * 自定义分组输入控件：根据 inputType 渲染文本/数字/日期/标签/图片。
 */
@Composable
fun CustomGroupInput(
    group: CustomGroup,
    value: String,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    val fields = remember(group.fieldsJson) {
        JsonUtil.fromJson(group.fieldsJson, CustomGroupFields())
    }

    when (group.inputType) {
        "number" -> {
            OutlinedTextField(
                value = value,
                onValueChange = { onValueChange(it) },
                label = { Text(group.name) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
        "date" -> {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                context,
                { _, y, m, d -> onValueChange(String.format("%04d-%02d-%02d", y, m + 1, d)) },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            OutlinedTextField(
                value = value,
                onValueChange = {},
                label = { Text(group.name) },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { datePicker.show() }) {
                        Icon(Icons.Default.DateRange, contentDescription = "选择日期")
                    }
                }
            )
        }
        "tag" -> {
            TagGroupInput(
                value = value,
                options = fields.tagOptions,
                onValueChange = onValueChange
            )
        }
        "image" -> {
            CustomGroupImageInput(
                value = value,
                onValueChange = onValueChange
            )
        }
        else -> {
            OutlinedTextField(
                value = value,
                onValueChange = { onValueChange(it) },
                label = { Text(group.name) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6
            )
        }
    }
}

@Composable
private fun TagGroupInput(
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    val selected = remember(value) {
        value.split(",", "，", "、").map { it.trim() }.filter { it.isNotBlank() }.toMutableStateList()
    }
    var newTag by remember { mutableStateOf("") }

    Column {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = selected.contains(option)
                AssistChip(
                    onClick = {
                        val updated = if (isSelected) selected - option else selected + option
                        onValueChange(updated.joinToString("、"))
                    },
                    label = { Text(option) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (isSelected) Ochre else Color.White,
                        labelColor = if (isSelected) Color.White else Color.DarkGray
                    ),
                    border = if (isSelected) null else AssistChipDefaults.assistChipBorder(true)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = newTag,
            onValueChange = { newTag = it },
            label = { Text("添加自定义标签") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (newTag.isNotBlank()) {
                            onValueChange((selected + newTag.trim()).distinct().joinToString("、"))
                            newTag = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "添加")
                }
            }
        )
    }
}

@Composable
private fun CustomGroupImageInput(
    value: String,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    var showSourcePicker by remember { mutableStateOf(false) }
    val paths = remember(value) {
        value.split(",", "，", "；", ";").map { it.trim() }.filter { it.isNotBlank() && File(it).exists() }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            saveBitmapToFile(context, it)?.let { path ->
                onValueChange((paths + path).joinToString(","))
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            copyUriToFile(context, it)?.let { path ->
                onValueChange((paths + path).joinToString(","))
            }
        }
    }

    Column {
        if (paths.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paths.forEach { path ->
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        val bitmap = remember(path) { loadBitmap(path) }
                        bitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        IconButton(
                            onClick = { onValueChange(paths.filter { it != path }.joinToString(",")) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "删除", tint = Color.White)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedButton(
            onClick = { showSourcePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("添加图片")
        }
    }

    if (showSourcePicker) {
        AlertDialog(
            onDismissRequest = { showSourcePicker = false },
            title = { Text("选择图片来源") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSourcePicker = false
                        cameraLauncher.launch(null)
                    }
                ) { Text("拍照") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSourcePicker = false
                        galleryLauncher.launch("image/*")
                    }
                ) { Text("相册") }
            }
        )
    }
}

private fun saveBitmapToFile(context: android.content.Context, bitmap: Bitmap): String? {
    return try {
        val dir = File(context.filesDir, "custom_images").apply { mkdirs() }
        val file = File(dir, "cg_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun copyUriToFile(context: android.content.Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "custom_images").apply { mkdirs() }
        val file = File(dir, "cg_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun loadBitmap(path: String): Bitmap? {
    return try {
        android.graphics.BitmapFactory.decodeFile(path)
    } catch (e: Exception) {
        null
    }
}
