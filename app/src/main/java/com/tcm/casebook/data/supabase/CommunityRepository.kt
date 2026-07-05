package com.tcm.casebook.data.supabase

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object CommunityRepository {

    // ===================== Posts =====================
    suspend fun fetchPosts(category: String = "", subCategory: String = "", search: String = ""): List<CommunityPost> {
        return withContext(Dispatchers.IO) {
            try {
                val query = SupabaseClientManager.postgrest.from("community_posts").select {
                    order("created_at", Order.DESCENDING)
                }
                val all = query.decodeList<CommunityPost>()
                all.filter {
                    (category.isBlank() || it.category == category) &&
                    (subCategory.isBlank() || it.subCategory == subCategory) &&
                    (search.isBlank() || it.title.contains(search) || it.content.contains(search))
                }
            } catch (e: Exception) { e.printStackTrace(); emptyList() }
        }
    }

    suspend fun fetchPostById(postId: Long): CommunityPost? {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClientManager.postgrest.from("community_posts")
                    .select { filter { eq("id", postId) } }
                    .decodeList<CommunityPost>()
                    .firstOrNull()
            } catch (e: Exception) { e.printStackTrace(); null }
        }
    }

    suspend fun createPost(post: CommunityPost): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 使用 JsonObject 插入，排除自增 id 字段，避免主键冲突
                val json = buildJsonObject {
                    put("title", post.title)
                    put("content", post.content)
                    put("category", post.category)
                    put("sub_category", post.subCategory)
                    put("custom_tags", post.customTags)
                    put("author_id", post.authorId)
                    put("author_email", post.authorEmail)
                }
                SupabaseClientManager.postgrest.from("community_posts").insert(json)
                Result.success(Unit)
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: "发布失败"
                // 对常见错误给出更友好的提示
                val friendly = when {
                    msg.contains("community_posts") && msg.contains("schema cache") ->
                        "数据库表未初始化，请在 Supabase SQL Editor 中执行 Community_Supabase_Tables.sql"
                    msg.contains("JWT") || msg.contains("auth") ->
                        "登录已过期，请重新登录"
                    else -> msg
                }
                Result.failure(Exception(friendly))
            }
        }
    }

    suspend fun updatePost(postId: Long, title: String, content: String, category: String, subCategory: String, customTags: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClientManager.postgrest.from("community_posts").update(
                    {
                        set("title", title)
                        set("content", content)
                        set("category", category)
                        set("sub_category", subCategory)
                        set("custom_tags", customTags)
                    }
                ) {
                    filter { eq("id", postId) }
                }
                Result.success(Unit)
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    // ===================== Comments =====================
    suspend fun fetchComments(postId: Long): List<CommunityComment> {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClientManager.postgrest.from("community_comments")
                    .select {
                        filter { eq("post_id", postId) }
                        order("created_at", Order.ASCENDING)
                    }
                    .decodeList<CommunityComment>()
            } catch (e: Exception) { e.printStackTrace(); emptyList() }
        }
    }

    suspend fun addComment(postId: Long, content: String): Result<Unit> {
        val userId = SupabaseClientManager.currentUserId() ?: return Result.failure(Exception("未登录"))
        val email = SupabaseClientManager.currentUser.value?.email ?: ""
        return withContext(Dispatchers.IO) {
            try {
                // 使用 JsonObject 插入，排除自增 id 字段
                val json = buildJsonObject {
                    put("post_id", postId)
                    put("content", content)
                    put("author_id", userId)
                    put("author_email", email)
                }
                SupabaseClientManager.postgrest.from("community_comments").insert(json)
                Result.success(Unit)
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: "评论失败"
                val friendly = when {
                    msg.contains("community_comments") && msg.contains("schema cache") ->
                        "数据库表未初始化，请在 Supabase SQL Editor 中执行 Community_Supabase_Tables.sql"
                    msg.contains("JWT") || msg.contains("auth") ->
                        "登录已过期，请重新登录"
                    else -> msg
                }
                Result.failure(Exception(friendly))
            }
        }
    }

    // ===================== Favorites =====================
    suspend fun fetchMyFavorites(): List<CommunityPost> {
        val userId = SupabaseClientManager.currentUserId() ?: return emptyList()
        return withContext(Dispatchers.IO) {
            try {
                val favorites = SupabaseClientManager.postgrest.from("community_favorites")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<CommunityFavorite>()
                val postIds = favorites.map { it.postId }
                if (postIds.isEmpty()) return@withContext emptyList()
                SupabaseClientManager.postgrest.from("community_posts")
                    .select { filter { isIn("id", postIds) } }
                    .decodeList<CommunityPost>()
            } catch (e: Exception) { e.printStackTrace(); emptyList() }
        }
    }

    suspend fun isFavorited(postId: Long): Boolean {
        val userId = SupabaseClientManager.currentUserId() ?: return false
        return withContext(Dispatchers.IO) {
            try {
                val list = SupabaseClientManager.postgrest.from("community_favorites")
                    .select {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<CommunityFavorite>()
                list.isNotEmpty()
            } catch (e: Exception) { false }
        }
    }

    suspend fun toggleFavorite(postId: Long): Boolean {
        val userId = SupabaseClientManager.currentUserId() ?: return false
        return withContext(Dispatchers.IO) {
            try {
                val existing = SupabaseClientManager.postgrest.from("community_favorites")
                    .select {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<CommunityFavorite>()

                if (existing.isNotEmpty()) {
                    SupabaseClientManager.postgrest.from("community_favorites").delete {
                        filter {
                            eq("post_id", postId)
                            eq("user_id", userId)
                        }
                    }
                    false
                } else {
                    SupabaseClientManager.postgrest.from("community_favorites").insert(
                        CommunityFavorite(postId = postId, userId = userId)
                    )
                    true
                }
            } catch (e: Exception) { e.printStackTrace(); false }
        }
    }

    suspend fun fetchMyPosts(): List<CommunityPost> {
        val userId = SupabaseClientManager.currentUserId() ?: return emptyList()
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClientManager.postgrest.from("community_posts")
                    .select {
                        filter { eq("author_id", userId) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<CommunityPost>()
            } catch (e: Exception) { e.printStackTrace(); emptyList() }
        }
    }
}
