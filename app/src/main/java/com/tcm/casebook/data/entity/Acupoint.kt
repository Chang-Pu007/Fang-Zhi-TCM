package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "acupoints")
data class Acupoint(
    @PrimaryKey(autoGenerate = true)
    val acupointId: Long = 0,
    val name: String = "",
    val code: String = "", // 穴位编码，如 LI4
    val meridianId: Long = 0,
    val meridianName: String = "",
    val category: String = "", // 五输穴 / 特定穴
    val subCategory: String = "", // 井/荥/输/经/合 或 原穴/络穴等
    val location: String = "",
    val anatomy: String = "",
    val manipulation: String = "",
    val indications: String = "",
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false
)
