package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_groups")
data class CustomGroup(
    @PrimaryKey(autoGenerate = true)
    val groupId: Long = 0,
    val templateId: Long? = null,       // 归属模板，null 表示全局通用
    val moduleId: String = "",          // 在模块配置中的唯一标识，如 custom_1
    val name: String = "",
    val hint: String = "",
    val sort: Int = 0,
    val inputType: String = "text",     // text / number / date / tag / image
    val isRequired: Boolean = false,
    val showInSummary: Boolean = false,
    val fieldsJson: String = "",        // 扩展字段：tag 选项等
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
