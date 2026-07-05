package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "famous_doctor_cases")
data class FamousDoctorCase(
    @PrimaryKey(autoGenerate = true)
    val caseId: Long = 0,
    val title: String = "",
    val doctorName: String = "",
    val dynasty: String = "",
    val symptoms: String = "",
    val syndrome: String = "",
    val treatment: String = "",
    val prescriptionName: String = "",
    val prescriptionComposition: String = "",
    val caseText: String = "",
    val tags: String = "",
    val sourceBook: String = "",
    val personalNote: String = "",
    val isMarked: Boolean = false,
    val sourceType: String = "预置",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
