package com.tcm.casebook.data.entity

import androidx.room.Entity

@Entity(tableName = "patient_custom_values", primaryKeys = ["patientId", "fieldName"])
data class PatientCustomValue(
    val patientId: Long = 0,
    val fieldName: String = "",
    val value: String = ""
)
