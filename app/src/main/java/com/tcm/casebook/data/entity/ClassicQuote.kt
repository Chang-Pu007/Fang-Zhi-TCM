package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classic_quotes")
data class ClassicQuote(
    @PrimaryKey(autoGenerate = true)
    val quoteId: Long = 0,
    val source: String = "",
    val chapter: String = "",
    val content: String = "",
    val keywords: String = "",
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
