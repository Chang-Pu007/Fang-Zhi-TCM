package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medical_books")
data class MedicalBook(
    @PrimaryKey(autoGenerate = true)
    val bookId: Long = 0,
    val name: String = "",
    val author: String = "",
    val dynasty: String = "",
    val category: String = "",            // 经方、时方、验方、个人
    val structureType: String = "卷篇章",   // 卷篇章/条文号/无章节
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
