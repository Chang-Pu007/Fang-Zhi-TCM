package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ebook_books")
data class EbookBook(
    @PrimaryKey(autoGenerate = true)
    val ebookId: Long = 0,
    val title: String = "",
    val author: String = "",
    val coverPath: String? = null,
    val filePath: String = "",
    val totalChapters: Int = 0,
    val lastReadChapterId: Long? = null,
    val lastReadPosition: Int = 0,
    val importDate: Long = System.currentTimeMillis(),
    val sourceType: String = "导入"
)
