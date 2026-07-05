package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "visits",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Visit(
    @PrimaryKey(autoGenerate = true)
    val visitId: Long = 0,
    val patientId: Long = 0,
    val visitType: String = "初诊",
    val visitDate: Long = System.currentTimeMillis(),
    val chiefComplaint: String = "",
    val presentIllness: String = "",
    val patientSymptoms: String = "",     // 患者症候（基础问诊模板自由输入）
    val inspection: String = "",          // JSON 望诊
    val auscultationOlfaction: String = "", // JSON 闻诊
    val inquiry: String = "",             // JSON 问诊
    val palpation: String = "",           // JSON 切诊
    val syndromeDifferentiation: String = "",
    val treatmentPrinciple: String = "",
    val syndromeBasis: String = "",
    val prescriptionId: Long = 0,
    val doctorAdvice: String = "",        // JSON 医嘱
    val efficacyEvaluation: String = "",
    val tags: String = "",
    val isUpgradedToCase: Boolean = false,
    val previousVisitId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
