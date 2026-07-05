package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drugs")
data class Drug(
    @PrimaryKey(autoGenerate = true)
    val drugId: Long = 0,
    val name: String = "",
    val category: String = "",            // 功效/性味分类，如解表药、清热药
    val property: String = "",            // 性（已剔除毒性描述）
    val flavor: String = "",              // 味
    val toxicity: String = "",            // 毒性：有小毒/有毒/大毒/剧毒等
    val meridian: String = "",            // 归经
    val drugIntroduction: String = "",    // 药物介绍（来源、性味归经综述等）
    val usageDosage: String = "",         // 用法用量原文
    val efficacy: String = "",            // 功效
    val precautions: String = "",         // 注意事项/禁忌
    val classicAnnotations: String = "",  // 历代本草汇言（JSON数组：书名+原文）
    val modernResearch: String = "",      // 现代药理学研究
    val linkedClassicId: Long? = null,    // 关联本草库条目
    val sourceType: String = "herbs.txt导入",
    val isDeleted: Boolean = false,
    val isMarked: Boolean = false,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
