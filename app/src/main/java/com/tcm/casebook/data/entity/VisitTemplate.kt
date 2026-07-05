package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visit_templates")
data class VisitTemplate(
    @PrimaryKey(autoGenerate = true)
    val templateId: Long = 0,
    val name: String = "",
    val description: String = "",
    val category: String = "通用",          // 模板分类：通用、门诊、住院、复诊、经方等
    val moduleConfigJson: String = "",      // JSON 数组：模块开关、顺序、极简模式显示
    val mode: String = "complete",          // 默认渲染模式：minimal / complete
    val isDefault: Boolean = false,
    val sourceType: String = "预置",         // 预置 / 自定义
    val isDeleted: Boolean = false,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
