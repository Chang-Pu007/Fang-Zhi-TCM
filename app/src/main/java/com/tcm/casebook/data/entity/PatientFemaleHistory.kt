package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_female_history")
data class PatientFemaleHistory(
    @PrimaryKey
    val patientId: Long = 0,
    val detailsJson: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
