@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.supabase.CommunityPost
import com.tcm.casebook.data.supabase.CommunityRepository
import com.tcm.casebook.data.supabase.SupabaseClientManager
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.CommunityViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray

fun generateAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFFE57373),
        Color(0xFF81C784),
        Color(0xFF64B5F6),
        Color(0xFFFFB74D),
        Color(0xFFBA68C8),
        Color(0xFF4DB6AC)
    )
    return colors[Math.abs(name.hashCode()) % colors.size]
}

@Composable
fun UserProfileScreen(
    navController: NavController,
    userId: String,
    viewModel: CommunityViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by SupabaseClientManager.currentUser.collectAsState()
    val currentUserId = SupabaseClientManager.currentUserId()

    val targetUserId = if (userId == "me") currentUserId else userId
    val isMe = currentUserId != null && targetUserId == currentUserId

    val prefs = remember {
        context.getSharedPreferences("community_user_prefs", Context.MODE_PRIVATE)
    }

    var nickname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var contribution by remember { mutableStateOf(0) }

    var posts by remember { mutableStateOf<List<CommunityPost>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editNickname by remember { mutableStateOf("") }
    var editBio by remember { mutableStateOf("") }

    var isFollowing by remember { mutableStateOf(false) }

    LaunchedEffect(targetUserId) {
        isLoading = true

        if (isMe) {
            val email = currentUser?.email ?: ""
            val defaultName = if (email.contains("@")) {
                email.substringBefore("@")
            } else {
                "用户${(1000..9999).random()}"
            }
            nickname = prefs.getString("user_nickname", defaultName) ?: defaultName
            bio = prefs.getString("user_bio", "") ?: ""
            contribution = prefs.getInt("user_contribution", 0)
        } else {
            nickname = "用户"
            bio = ""
            contribution = 0
        }

        if (targetUserId != null) {
            val allPosts = CommunityRepository.fetchPosts("", "", "")
            posts = allPosts.filter { it.authorId == targetUserId }

            if (!isMe) {
                val nameFromPost = posts.firstOrNull()?.authorEmail?.substringBefore("@")
                if (!nameFromPost.isNullOrBlank()) {
                    nickname = nameFromPost
                }
            }
        } else {
            posts = emptyList()
        }

        isFollowing = if (targetUserId != null) {
            try {
                val json = prefs.getString("following_list", "[]") ?: "[]"
                val array = JSONArray(json)
                val list = List(array.length()) { array.getString(it) }
                list.contains(targetUserId)
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }

        isLoading = false
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "个人主页",
                onBack = { navController.popBackStack() },
                actions = {
                    if (isMe) {
                        IconButton(onClick = {
                            editNickname = nickname
                            editBio = bio
                            showEditDialog = true
                        }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "编辑资料",
                                tint = Ochre
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 用户信息卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val avatarColor = generateAvatarColor(nickname.ifBlank { "用户" })
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nickname.take(1).ifBlank { "用" },
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nickname.ifBlank { "匿名用户" },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bio.ifBlank { "这个人很懒，什么都没有写~" },
                                fontSize = 14.sp,
                                color = Color.Gray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 贡献度、发帖数、获赞数
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "贡献度", value = contribution.toString())
                        StatItem(label = "发帖数", value = posts.size.toString())
                        StatItem(
                            label = "获赞数",
                            value = posts.sumOf { it.viewCount }.toString()
                        )
                    }

                    // 关注按钮（对他人显示）
                    if (!isMe && currentUserId != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val currentList = try {
                                    val json = prefs.getString("following_list", "[]")
                                        ?: "[]"
                                    val array = JSONArray(json)
                                    mutableListOf<String>().apply {
                                        for (i in 0 until array.length()) {
                                            add(array.getString(i))
                                        }
                                    }
                                } catch (_: Exception) {
                                    mutableListOf()
                                }

                                if (isFollowing) {
                                    currentList.remove(targetUserId)
                                } else {
                                    targetUserId?.let {
                                        if (!currentList.contains(it)) {
                                            currentList.add(it)
                                        }
                                    }
                                }

                                prefs.edit()
                                    .putString(
                                        "following_list",
                                        JSONArray(currentList).toString()
                                    )
                                    .apply()
                                isFollowing = !isFollowing
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) Color.LightGray else Ochre
                            )
                        ) {
                            Text(
                                text = if (isFollowing) "已关注" else "+ 关注",
                                color = if (isFollowing) Color.DarkGray else Color.White
                            )
                        }
                    }
                }
            }

            // 帖子列表
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Ochre)
                }
            } else if (posts.isEmpty()) {
                EmptyState("暂无帖子")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(posts, key = { it.id }) { post ->
                        PostItemCard(
                            post = post,
                            onClick = {
                                navController.navigate("post_detail/${post.id}")
                            }
                        )
                    }
                }
            }
        }
    }

    // 编辑资料对话框
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("编辑资料") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editNickname,
                        onValueChange = { editNickname = it },
                        label = { Text("昵称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("简介") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.edit()
                            .putString("user_nickname", editNickname)
                            .putString("user_bio", editBio)
                            .apply()
                        nickname = editNickname
                        bio = editBio
                        showEditDialog = false
                    }
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ochre
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun PostItemCard(
    post: CommunityPost,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = post.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = post.content,
                fontSize = 13.sp,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (post.subCategory.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Ochre.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = post.subCategory,
                            fontSize = 11.sp,
                            color = Ochre,
                            modifier = Modifier.padding(
                                horizontal = 6.dp,
                                vertical = 2.dp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${post.viewCount} 浏览 \u00b7 ${post.commentCount} 评论",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}
