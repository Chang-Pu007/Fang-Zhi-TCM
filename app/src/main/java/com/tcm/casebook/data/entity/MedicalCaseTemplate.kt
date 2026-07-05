package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medical_case_templates")
data class MedicalCaseTemplate(
    @PrimaryKey(autoGenerate = true)
    val templateId: Long = 0,
    val name: String = "",
    val groups: String = "",              // JSON 数组
    val isDefault: Boolean = false,
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
