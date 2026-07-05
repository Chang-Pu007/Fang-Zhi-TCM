package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_formulas")
data class FavoriteFormula(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String = "",
    val sourceCaseId: Long = 0,
    val sourceCaseTitle: String = "",
    val sourceDoctor: String = "",
    val sourceBook: String = "",
    val medicines: String = "", // JSON List<MedicineItem>
    val customTags: String = "",
    val remark: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
