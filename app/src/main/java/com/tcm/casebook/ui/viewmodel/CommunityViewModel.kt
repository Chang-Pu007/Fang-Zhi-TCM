package com.tcm.casebook.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.casebook.data.supabase.CommunityPost
import com.tcm.casebook.data.supabase.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CommunityViewModel : ViewModel() {
    enum class CommunitySortMode { LATEST, VIEWS, COMMENTS }

    private val _sortMode = MutableStateFlow(CommunitySortMode.LATEST)
    val sortMode: StateFlow<CommunitySortMode> = _sortMode.asStateFlow()

    var posts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var selectedCategory by mutableStateOf("医案")
        private set
    var selectedSubCategory by mutableStateOf("")
        private set
    var myFavorites by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var myPosts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set
    var favoriteStates by mutableStateOf<Map<Long, Boolean>>(emptyMap())
        private set
    var errorMsg by mutableStateOf<String?>(null)
        private set

    fun onSearchQueryChange(value: String) { searchQuery = value }
    fun onCategoryChange(category: String) {
        selectedCategory = category
        selectedSubCategory = ""
        loadPosts()
    }
    fun onSubCategoryChange(sub: String) {
        selectedSubCategory = if (selectedSubCategory == sub) "" else sub
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            isLoading = true
            errorMsg = null
            try {
                val effectiveCategory = if (selectedCategory == "全部") "" else selectedCategory
                var result = CommunityRepository.fetchPosts(
                    category = effectiveCategory,
                    subCategory = selectedSubCategory,
                    search = searchQuery
                )
                result = when (_sortMode.value) {
                    CommunitySortMode.LATEST -> result.sortedByDescending { it.createdAt }
                    CommunitySortMode.VIEWS -> result.sortedByDescending { it.viewCount }
                    CommunitySortMode.COMMENTS -> result.sortedByDescending { it.commentCount }
                }
                posts = result
                // 加载收藏状态
                val favMap = mutableMapOf<Long, Boolean>()
                posts.forEach { post ->
                    favMap[post.id] = CommunityRepository.isFavorited(post.id)
                }
                favoriteStates = favMap
            } catch (e: Exception) {
                errorMsg = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun setSortMode(mode: CommunitySortMode) {
        if (_sortMode.value != mode) {
            _sortMode.value = mode
            loadPosts()
        }
    }

    fun loadMyData() {
        viewModelScope.launch {
            isLoading = true
            try {
                myFavorites = CommunityRepository.fetchMyFavorites()
                myPosts = CommunityRepository.fetchMyPosts()
            } catch (e: Exception) {
                errorMsg = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleFavorite(postId: Long) {
        viewModelScope.launch {
            val newState = CommunityRepository.toggleFavorite(postId)
            favoriteStates = favoriteStates.toMutableMap().apply { put(postId, newState) }
            // 如果在"我的"页面，刷新数据
            if (selectedCategory == "我的") {
                loadMyData()
            }
        }
    }

    fun refresh() {
        if (selectedCategory == "我的") {
            loadMyData()
        } else {
            loadPosts()
        }
    }
}
