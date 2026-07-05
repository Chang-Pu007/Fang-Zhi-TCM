package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_corrections")
data class BookCorrection(
    @PrimaryKey(autoGenerate = true)
    val correctionId: Long = 0,
    val contentId: Long = 0,
    val originalPresetText: String = "",
    val userText: String = "",
    val reason: String = "",
    val status: String = "已采纳",
    val sourceType: String = "自定义"
)
