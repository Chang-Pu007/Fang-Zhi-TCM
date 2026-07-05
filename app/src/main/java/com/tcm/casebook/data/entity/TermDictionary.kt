package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "term_dictionary")
data class TermDictionary(
    @PrimaryKey(autoGenerate = true)
    val termId: Long = 0,
    val colloquial: String = "",
    val standard: String = "",
    val category: String = "",       // chief_complaint / inspection / syndrome / prescription / other
    val sourceType: String = "自定义",
    val isDeleted: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
