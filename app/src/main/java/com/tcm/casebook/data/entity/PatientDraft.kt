package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_drafts")
data class PatientDraft(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val draftJson: String = "",
    val updateTime: Long = System.currentTimeMillis()
)
