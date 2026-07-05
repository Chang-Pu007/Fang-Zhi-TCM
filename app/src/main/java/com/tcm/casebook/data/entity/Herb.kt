package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "herbs")
data class Herb(
    @PrimaryKey(autoGenerate = true)
    val herbId: Long = 0,
    val name: String = "",
    val category: String = "",            // 分类：解表药、清热药等
    val property: String = "",            // 性
    val flavor: String = "",              // 味
    val meridian: String = "",            // 归经
    val dosageMin: Float = 0f,
    val dosageMax: Float = 0f,
    val usageDetail: String = "",         // 详细用法用量
    val contraindications: String = "",   // 禁忌
    val attentionDetail: String = "",     // 详细使用注意
    val efficacy: String = "",            // 功效
    val processingVarieties: String = "", // JSON 数组：炮制品种
    val attachedHerbs: String = "",       // JSON 数组：附药
    val sourceClassics: String = "",      // JSON 数组：古籍来源
    val classicExcerpts: String = "",     // JSON 数组：古籍摘录
    val modernResearch: String = "",      // 现代研究摘要
    val notes: String = "",               // 个人备注
    val toxicity: String = "",            // 毒性：无/有小毒/有毒/大毒/剧毒
    val isToxic: Boolean = false,
    val sourceType: String = "预置",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false,
    val presetId: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
