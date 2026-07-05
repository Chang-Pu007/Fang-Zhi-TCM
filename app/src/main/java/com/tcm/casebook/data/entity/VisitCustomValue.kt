package com.tcm.casebook.data.entity

import androidx.room.Entity

/**
 * 单次就诊中自定义分组的填写值。
 * 与 CustomGroup 通过 moduleId 关联，而非 groupId，
 * 以便模板修改后仍能找到对应填写内容。
 */
@Entity(tableName = "visit_custom_values", primaryKeys = ["visitId", "moduleId"])
data class VisitCustomValue(
    val visitId: Long = 0,
    val moduleId: String = "",
    val value: String = ""
)
