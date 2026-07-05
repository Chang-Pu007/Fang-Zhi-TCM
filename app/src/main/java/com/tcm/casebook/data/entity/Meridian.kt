package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meridians")
data class Meridian(
    @PrimaryKey(autoGenerate = true)
    val meridianId: Long = 0,
    val name: String = "",
    val category: String = "", // 十二经脉 / 奇经八脉 / 经外奇穴
    val course: String = "", // 循行路线
    val connection: String = "", // 属络关系
    val indications: String = "", // 主治概要
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false
)
