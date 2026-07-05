package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "custom_notebook_items",
    foreignKeys = [
        ForeignKey(
            entity = KnowledgeModule::class,
            parentColumns = ["moduleId"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CustomNotebookItem(
    @PrimaryKey(autoGenerate = true)
    val itemId: Long = 0,
    val moduleId: Long = 0,
    val title: String = "",
    val content: String = "",
    val images: String? = null,      // JSON 数组
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
