package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "medical_cases",
    foreignKeys = [
        ForeignKey(
            entity = Visit::class,
            parentColumns = ["visitId"],
            childColumns = ["visitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MedicalCaseTemplate::class,
            parentColumns = ["templateId"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.SET_DEFAULT
        )
    ]
)
data class MedicalCase(
    @PrimaryKey(autoGenerate = true)
    val caseId: Long = 0,
    val visitId: Long = 0,
    val templateId: Long = 0,
    val title: String = "",
    val sections: String = "",            // JSON 数组，按模板分组
    val tags: String = "",                // 逗号分隔标签
    val efficacyEvaluation: String = "",  // 疗效判定
    val difficultyLevel: String = "中",
    val createdAt: Long = System.currentTimeMillis(),
    val isMarked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val visitIdsJson: String = "",         // JSON 数组，记录关联的多次诊疗 visitId
    val personalNote: String = ""           // 个人笔记
)
