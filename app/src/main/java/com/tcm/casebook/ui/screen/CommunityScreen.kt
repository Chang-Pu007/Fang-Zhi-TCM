@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.supabase.CommunityCategories
import com.tcm.casebook.data.supabase.CommunityPost
import com.tcm.casebook.data.supabase.SupabaseClientManager
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LocalNavBarHeight
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.viewmodel.CommunityViewModel
import kotlinx.coroutines.launch

@Composable
fun CommunityScreen(navController: NavController, viewModel: CommunityViewModel = viewModel()) {
    val navBarHeight = LocalNavBarHeight.current
    val scope = rememberCoroutineScope()
    val categories = CommunityCategories.all + "我的"
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { categories.size })
    val currentUser by SupabaseClientManager.currentUser.collectAsState()
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("community_prefs", Context.MODE_PRIVATE) }

    // 初始化时读取并应用保存的排序方式
    LaunchedEffect(Unit) {
        val savedMode = prefs.getString("sort_mode", "LATEST") ?: "LATEST"
        val enumMode = try {
            CommunityViewModel.CommunitySortMode.valueOf(savedMode)
        } catch (_: IllegalArgumentException) {
            CommunityViewModel.CommunitySortMode.LATEST
        }
        if (viewModel.sortMode.value != enumMode) {
            viewModel.setSortMode(enumMode)
        }
    }

    // 页面切换时加载对应数据
    LaunchedEffect(pagerState.currentPage) {
        val cat = categories[pagerState.currentPage]
        viewModel.onCategoryChange(cat)
        if (cat == "我的") {
            viewModel.loadMyData()
        } else {
            viewModel.loadPosts()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "社区",
                actions = {
                    if (categories[pagerState.currentPage] != "我的") {
                        var sortMenuExpanded by remember { mutableStateOf(false) }
                        val sortOptions = listOf(
                            CommunityViewModel.CommunitySortMode.LATEST to "最新发布",
                            CommunityViewModel.CommunitySortMode.VIEWS to "最多浏览",
                            CommunityViewModel.CommunitySortMode.COMMENTS to "最多评论"
                        )
                        Box {
                            IconButton(onClick = { sortMenuExpanded = true }) {
                                Icon(Icons.Default.Sort, contentDescription = "排序", tint = Ochre)
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false }
                            ) {
                                sortOptions.forEach { (mode, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            prefs.edit().putString("sort_mode", mode.name).apply()
                                            viewModel.setSortMode(mode)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (currentUser != null) {
                        IconButton(onClick = { navController.navigate("user_profile/me") }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "我的主页", tint = Ochre)
                        }
                    } else {
                        TextButton(onClick = { navController.navigate("auth") }) {
                            Text("登录", color = Ochre)
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(navController, "community") },
        floatingActionButton = {
            if (categories[pagerState.currentPage] != "我的" && currentUser != null) {
                FloatingActionButton(
                    onClick = { navController.navigate("post_edit/0") },
                    containerColor = Ochre,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "发帖", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // 搜索栏
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = {
                    viewModel.onSearchQueryChange(it)
                    if (it.isBlank()) viewModel.refresh()
                },
                placeholder = { Text("搜索帖子...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange(""); viewModel.refresh() }) {
                            Icon(Icons.Default.Clear, contentDescription = "清除")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ochre),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.refresh() })
            )

            // 分类标签
            ScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                contentColor = Ochre
            ) {
                categories.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(title, fontSize = 14.sp) }
                    )
                }
            }

            // 二级分类
            val currentCat = categories[pagerState.currentPage]
            val subs = CommunityCategories.subCategories[currentCat] ?: emptyList()
            if (subs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subs.forEach { sub ->
                        val selected = viewModel.selectedSubCategory == sub
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onSubCategoryChange(sub) },
                            label = { Text(sub) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Ochre.copy(alpha = 0.15f),
                                selectedLabelColor = Ochre
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = if (selected) Ochre else Color.LightGray
                            )
                        )
                    }
                }
            }

            // 内容分页
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val cat = categories[page]
                if (cat == "我的") {
                    MyCommunityTab(viewModel, navController)
                } else {
                    CommunityPostList(viewModel, navController)
                }
            }
        }
    }
}

@Composable
private fun CommunityPostList(viewModel: CommunityViewModel, navController: NavController) {
    val posts = viewModel.posts
    if (viewModel.isLoading && posts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Ochre)
        }
        return
    }
    if (posts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Inbox, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("暂无帖子", color = Color.Gray)
            }
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(posts, key = { it.id }) { post ->
            SwipeablePostItem(
                post = post,
                isFavorited = viewModel.favoriteStates[post.id] ?: false,
                onFavorite = { viewModel.toggleFavorite(post.id) },
                onComment = { navController.navigate("post_detail/${post.id}") },
                onClick = { navController.navigate("post_detail/${post.id}") },
                currentUserId = SupabaseClientManager.currentUserId(),
                navController = navController
            )
        }
    }
}

@Composable
private fun MyCommunityTab(viewModel: CommunityViewModel, navController: NavController) {
    if (SupabaseClientManager.currentUserId() == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("请先登录", color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { navController.navigate("auth") }, colors = ButtonDefaults.buttonColors(containerColor = Ochre)) {
                    Text("去登录")
                }
            }
        }
        return
    }
    val favorites = viewModel.myFavorites
    val myPosts = viewModel.myPosts
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("我的收藏", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
        }
        if (favorites.isEmpty()) {
            item { Text("暂无收藏", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp)) }
        } else {
            items(favorites, key = { "fav_${it.id}" }) { post ->
                SwipeablePostItem(
                    post = post,
                    isFavorited = true,
                    onFavorite = { viewModel.toggleFavorite(post.id) },
                    onComment = { navController.navigate("post_detail/${post.id}") },
                    onClick = { navController.navigate("post_detail/${post.id}") },
                    currentUserId = SupabaseClientManager.currentUserId(),
                    navController = navController
                )
            }
        }
        item {
            Text("我的发帖", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        }
        if (myPosts.isEmpty()) {
            item { Text("暂无发帖", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp)) }
        } else {
            items(myPosts, key = { "my_${it.id}" }) { post ->
                SwipeablePostItem(
                    post = post,
                    isFavorited = viewModel.favoriteStates[post.id] ?: false,
                    onFavorite = { viewModel.toggleFavorite(post.id) },
                    onComment = { navController.navigate("post_detail/${post.id}") },
                    onClick = { navController.navigate("post_detail/${post.id}") },
                    currentUserId = SupabaseClientManager.currentUserId(),
                    navController = navController
                )
            }
        }
    }
}

@Composable
private fun SwipeablePostItem(
    post: CommunityPost,
    isFavorited: Boolean,
    onFavorite: () -> Unit,
    onComment: () -> Unit,
    onClick: () -> Unit,
    currentUserId: String?,
    navController: NavController
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val maxSwipe = -160f
    val isMyPost = currentUserId != null && post.authorId == currentUserId

    Box(modifier = Modifier.fillMaxWidth()) {
        // 背景操作按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF5F5F5)),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 收藏按钮
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
                    .background(if (isFavorited) Color(0xFFFFE0E0) else Color(0xFFFFF3E0))
                    .clickable {
                        onFavorite()
                        scope.launch { offsetX.animateTo(0f, tween(200)) }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (isFavorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (isFavorited) Color.Red else Ochre
                    )
                    Text(if (isFavorited) "取消" else "收藏", fontSize = 12.sp, color = if (isFavorited) Color.Red else Ochre)
                }
            }
            // 评论按钮
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE3F2FD))
                    .clickable {
                        onComment()
                        scope.launch { offsetX.animateTo(0f, tween(200)) }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "评论", tint = Color(0xFF1976D2))
                    Text("评论", fontSize = 12.sp, color = Color(0xFF1976D2))
                }
            }
        }

        // 前景卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset { androidx.compose.ui.unit.IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                offsetX.animateTo(
                                    if (offsetX.value < maxSwipe / 2) maxSwipe else 0f,
                                    tween(200)
                                )
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val newValue = (offsetX.value + dragAmount).coerceIn(maxSwipe, 0f)
                            scope.launch { offsetX.snapTo(newValue) }
                        }
                    )
                }
                .clickable {
                    scope.launch { offsetX.animateTo(0f, tween(150)) }
                    onClick()
                },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isMyPost) {
                        IconButton(
                            onClick = { /* 编辑通过onClick进入详情后处理 */ },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "我的帖子", tint = Ochre, modifier = Modifier.size(16.dp))
                        }
                    }
                }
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
                            color = Ochre.copy(alpha = 0.1f),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text(post.subCategory, fontSize = 11.sp, color = Ochre, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    if (post.customTags.isNotBlank()) {
                        val tags = post.customTags.split(",").filter { it.isNotBlank() }.take(2)
                        tags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFE8F5E9),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text(tag.trim(), fontSize = 11.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = post.authorEmail.takeIf { it.isNotBlank() } ?: "匿名",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        modifier = Modifier.clickable { navController.navigate("user_profile/${post.authorId}") }
                    )
                }
            }
        }
    }
}
