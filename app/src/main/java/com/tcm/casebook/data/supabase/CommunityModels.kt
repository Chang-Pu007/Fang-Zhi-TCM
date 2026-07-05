package com.tcm.casebook.data.supabase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommunityPost(
    val id: Long = 0,
    val title: String = "",
    val content: String = "",
    @SerialName("category") val category: String = "",        // 全部 / 医案 / 经典 / 杂谈 / 答疑 / 体会经验
    @SerialName("sub_category") val subCategory: String = "", // 二级分类
    @SerialName("custom_tags") val customTags: String = "",    // 自定义标签，逗号分隔
    @SerialName("author_id") val authorId: String = "",
    @SerialName("author_email") val authorEmail: String = "",
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("comment_count") val commentCount: Int = 0,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
data class CommunityComment(
    val id: Long = 0,
    @SerialName("post_id") val postId: Long = 0,
    val content: String = "",
    @SerialName("author_id") val authorId: String = "",
    @SerialName("author_email") val authorEmail: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class CommunityFavorite(
    val id: Long = 0,
    @SerialName("post_id") val postId: Long = 0,
    @SerialName("user_id") val userId: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

object CommunityCategories {
    val all = listOf("全部", "医案", "经典", "杂谈", "答疑", "体会经验")

    val subCategories = mapOf(
        "医案" to listOf("古案采验", "今案撷菁"),
        "经典" to listOf("伤寒", "温病", "金匮", "灵素", "本经"),
        "体会经验" to listOf("本草", "方剂", "诊断", "理论", "针灸推拿", "各家学说"),
        "杂谈" to emptyList(),
        "答疑" to emptyList()
    )
}
