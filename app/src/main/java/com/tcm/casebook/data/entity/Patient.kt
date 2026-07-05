package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true)
    val patientId: Long = 0,
    val name: String = "",
    val gender: String = "男",
    val birthDate: Long = 0,
    val age: Int = 0,
    val marriage: String = "",
    val occupation: String = "",
    val address: String = "",
    val phone: String = "",
    val medicalHistory: String = "",      // JSON 数组
    val surgeryHistory: String = "",      // JSON 数组
    val traumaHistory: String = "",
    val allergyHistory: String = "",
    val familyHistory: String = "",
    val femaleProfile: String = "",       // JSON 字符串
    val maleProfile: String = "",         // JSON 字符串
    val marked: Boolean = false,          // 重点标记（星标）
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
