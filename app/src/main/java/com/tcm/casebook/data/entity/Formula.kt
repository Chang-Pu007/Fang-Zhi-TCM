package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "formulas",
    foreignKeys = [
        ForeignKey(
            entity = MedicalBook::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = BookChapter::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class Formula(
    @PrimaryKey(autoGenerate = true)
    val formulaId: Long = 0,
    val name: String = "",
    val category: String = "",            // 功效大项分类
    val subCategory: String = "",         // 功效小分类
    val dosageForm: String = "",          // 剂型（汤剂/丸剂/散剂/膏方）
    val source: String = "",
    val formulaSong: String = "",         // 方歌
    val originalComposition: String = "", // 原组成
    val dosagePerTime: String = "",       // 每次服用量（丸散剂）
    val efficacy: String = "",
    val indication: String = "",
    val differentiationPoints: String = "", // 辩证要点
    val composition: String = "",         // JSON 数组
    val analysis: String = "",            // 方解（保留字段，UI不显示）
    val bookId: Long? = null,
    val chapterId: Long? = null,
    val pageNumber: String = "",
    val originalText: String = "",
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
