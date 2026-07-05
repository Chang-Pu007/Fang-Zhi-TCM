package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tags",
    indices = [Index(value = ["category", "name"], unique = true)]
)
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val tagId: Long = 0,
    val name: String = "",
    val category: String = "",      // 分类：chief_complaint / syndrome / treatment / inspection_xxx / inquiry_xxx / custom
    val color: String = "",         // 分类颜色（可选）
    val sourceType: String = "自定义", // 预置 / 自定义
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
