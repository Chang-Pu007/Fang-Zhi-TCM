package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_field_config")
data class PatientFieldConfig(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fieldName: String = "",
    val fieldType: String = "text", // text/textarea/number/date/single_tag/multi_tag/switch
    val isRequired: Boolean = false,
    val showInSummary: Boolean = false,
    val sortOrder: Int = 0,
    val optionsJson: String = "", // 单选/多选标签的可选项，JSON 数组
    val category: String = "基础信息" // 用于模板工坊分组
)
