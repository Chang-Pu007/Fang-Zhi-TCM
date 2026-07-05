package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "knowledge_modules")
data class KnowledgeModule(
    @PrimaryKey(autoGenerate = true)
    val moduleId: Long = 0,
    val name: String = "",
    val iconName: String = "",
    val category: String = "",       // herb, formula, patent, book, meridian, wuyun, dongshi, food, convert, tongue, custom_notebook
    val sortOrder: Int = 0,
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
