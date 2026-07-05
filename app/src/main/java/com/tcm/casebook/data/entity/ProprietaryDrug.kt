package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proprietary_drugs")
data class ProprietaryDrug(
    @PrimaryKey(autoGenerate = true)
    val proprietaryDrugId: Long = 0,
    val name: String = "",
    val brandName: String = "",
    val composition: String = "",
    val efficacy: String = "",
    val indication: String = "",
    val usage: String = "",
    val contraindications: String = "",
    val specification: String = "",
    val category: String = "",
    val sourceStandard: String = "",
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
