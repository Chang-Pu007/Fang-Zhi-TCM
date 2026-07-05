package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "normative_phrases")
data class NormativePhrase(
    @PrimaryKey(autoGenerate = true)
    val phraseId: Long = 0,
    val triggerText: String = "",
    val category: String = "",
    val suggestions: String = "",         // JSON 数组
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
