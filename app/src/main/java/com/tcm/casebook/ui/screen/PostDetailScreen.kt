@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.supabase.CommunityComment
import com.tcm.casebook.data.supabase.CommunityPost
import com.tcm.casebook.data.supabase.CommunityRepository
import com.tcm.casebook.data.supabase.SupabaseClientManager
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.RichText
import com.tcm.casebook.ui.theme.Ochre
import kotlinx.coroutines.launch

@Composable
fun PostDetailScreen(navController: NavController, postId: Long) {
    val scope = rememberCoroutineScope()
    var post by remember { mutableStateOf<CommunityPost?>(null) }
    var comments by remember { mutableStateOf<List<CommunityComment>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var commentText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var isFavorited by remember { mutableStateOf(false) }
    var commentError by remember { mutableStateOf<String?>(null) }
    val currentUser by SupabaseClientManager.currentUser.collectAsState()
    val currentUserId = SupabaseClientManager.currentUserId()

    fun loadData() {
        scope.launch {
            isLoading = true
            post = CommunityRepository.fetchPostById(postId)
            comments = CommunityRepository.fetchComments(postId)
            isFavorited = CommunityRepository.isFavorited(postId)
            isLoading = false
        }
    }

    LaunchedEffect(postId) { loadData() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "帖子详情",
                onBack = { navController.popBackStack() },
                actions = {
                    post?.let { p ->
                        if (currentUserId != null && p.authorId == currentUserId) {
                            IconButton(onClick = { navController.navigate("post_edit/${p.id}") }) {
                                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = Ochre)
                            }
                        }
                        IconButton(onClick = {
                            scope.launch {
                                isFavorited = CommunityRepository.toggleFavorite(postId)
                            }
                        }) {
                            Icon(
                                if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "收藏",
                                tint = if (isFavorited) Color.Red else Ochre
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (currentUserId != null) {
                Surface(
                    tonalElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column {
                        commentError?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .windowInsetsPadding(WindowInsets.ime),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = commentText,
                                onValueChange = {
                                    commentText = it
                                    commentError = null
                                },
                                placeholder = { Text("写评论...") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (commentText.isBlank()) return@IconButton
                                    isSending = true
                                    commentError = null
                                    scope.launch {
                                        CommunityRepository.addComment(postId, commentText).onSuccess {
                                            commentText = ""
                                            comments = CommunityRepository.fetchComments(postId)
                                        }.onFailure {
                                            commentError = it.message
                                        }
                                        isSending = false
                                    }
                                },
                                enabled = !isSending && commentText.isNotBlank()
                            ) {
                                if (isSending) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Ochre, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = Ochre)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Ochre)
            }
            return@Scaffold
        }
        post?.let { p ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(p.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        p.authorEmail.takeIf { it.isNotBlank() } ?: "匿名",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text("  ·  ", fontSize = 13.sp, color = Color.LightGray)
                    Text(p.createdAt.take(16), fontSize = 13.sp, color = Color.LightGray)
                }
                Spacer(modifier = Modifier.height(12.dp))
                // 分类标签
                Row {
                    if (p.category.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Ochre.copy(alpha = 0.1f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(p.category, fontSize = 12.sp, color = Ochre, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    if (p.subCategory.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFF5F5F5),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(p.subCategory, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                // 使用富文本组件显示内容
                RichText(
                    text = p.content,
                    baseFontSize = 15.sp,
                    baseLineHeight = 24.sp
                )
                if (p.customTags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        p.customTags.split(",").filter { it.isNotBlank() }.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFE8F5E9),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(tag.trim(), fontSize = 12.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                Text("评论 (${comments.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                if (comments.isEmpty()) {
                    Text("暂无评论，快来抢沙发吧~", color = Color.Gray, fontSize = 14.sp)
                } else {
                    comments.forEach { comment ->
                        CommentItem(comment)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("帖子不存在或已删除", color = Color.Gray)
            }
        }
    }
}

@Composable
private fun CommentItem(comment: CommunityComment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    comment.authorEmail.takeIf { it.isNotBlank() } ?: "匿名用户",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ochre
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(comment.createdAt.take(16), fontSize = 11.sp, color = Color.LightGray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(comment.content, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
