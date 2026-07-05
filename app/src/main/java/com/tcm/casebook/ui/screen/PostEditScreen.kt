@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tcm.casebook.data.supabase.CommunityCategories
import com.tcm.casebook.data.supabase.CommunityPost
import com.tcm.casebook.data.supabase.CommunityRepository
import com.tcm.casebook.data.supabase.SupabaseClientManager
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.RichTextToolbar
import com.tcm.casebook.ui.component.TagInputField
import com.tcm.casebook.ui.theme.Ochre
import kotlinx.coroutines.launch

@Composable
fun PostEditScreen(navController: NavController, postId: Long) {
    val scope = rememberCoroutineScope()
    val currentUserId = SupabaseClientManager.currentUserId()
    val currentEmail = SupabaseClientManager.currentUser.value?.email ?: ""

    var title by remember { mutableStateOf("") }
    var contentValue by remember { mutableStateOf(TextFieldValue("")) }
    var category by remember { mutableStateOf("医案") }
    var subCategory by remember { mutableStateOf("") }
    var customTags by remember { mutableStateOf(listOf<String>()) }
    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var subCategoryExpanded by remember { mutableStateOf(false) }

    // 如果是编辑模式，加载原帖数据
    LaunchedEffect(postId) {
        if (postId > 0) {
            isLoading = true
            val post = CommunityRepository.fetchPostById(postId)
            post?.let {
                title = it.title
                contentValue = TextFieldValue(it.content)
                category = it.category
                subCategory = it.subCategory
                customTags = it.customTags.split(",").map { t -> t.trim() }.filter { it.isNotBlank() }
            }
            isLoading = false
        }
    }

    // 未登录提示
    if (currentUserId == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("请先登录后再发帖", color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { navController.navigate("auth") }, colors = ButtonDefaults.buttonColors(containerColor = Ochre)) {
                    Text("去登录")
                }
            }
        }
        return
    }

    val availableSubs = CommunityCategories.subCategories[category] ?: emptyList()

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (postId > 0) "编辑帖子" else "发布帖子",
                onBack = { navController.popBackStack() },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isBlank() || contentValue.text.isBlank()) {
                                errorMsg = "标题和内容不能为空"
                                return@TextButton
                            }
                            isSaving = true
                            scope.launch {
                                val result = if (postId > 0) {
                                    CommunityRepository.updatePost(
                                        postId = postId,
                                        title = title,
                                        content = contentValue.text,
                                        category = category,
                                        subCategory = subCategory,
                                        customTags = customTags.joinToString(",")
                                    )
                                } else {
                                    CommunityRepository.createPost(
                                        CommunityPost(
                                            title = title,
                                            content = contentValue.text,
                                            category = category,
                                            subCategory = subCategory,
                                            customTags = customTags.joinToString(","),
                                            authorId = currentUserId,
                                            authorEmail = currentEmail
                                        )
                                    )
                                }
                                isSaving = false
                                result.onSuccess {
                                    navController.popBackStack()
                                }.onFailure {
                                    errorMsg = it.message ?: "保存失败"
                                }
                            }
                        },
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Ochre, strokeWidth = 2.dp)
                        } else {
                            Text("保存", color = Ochre, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Ochre)
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 标题
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("标题 *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // 分类选择
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("分类") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    CommunityCategories.all.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                subCategory = ""
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // 二级分类
            if (availableSubs.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = subCategoryExpanded,
                    onExpandedChange = { subCategoryExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = subCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("二级分类") },
                        placeholder = { Text("请选择") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                    )
                    ExposedDropdownMenu(
                        expanded = subCategoryExpanded,
                        onDismissRequest = { subCategoryExpanded = false }
                    ) {
                        availableSubs.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub) },
                                onClick = {
                                    subCategory = sub
                                    subCategoryExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 自定义标签（标签化输入）
            TagInputField(
                tags = customTags,
                onTagsChange = { customTags = it },
                label = { Text("自定义标签") },
                placeholder = { Text("输入标签后按完成，支持逗号分隔多个") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // 富文本工具栏
            Text("正文内容 *", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            RichTextToolbar(
                value = contentValue,
                onValueChange = { contentValue = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))

            // 内容
            OutlinedTextField(
                value = contentValue,
                onValueChange = { contentValue = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp),
                minLines = 6,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            errorMsg?.let {
                Spacer(modifier = Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        }
    }
}
