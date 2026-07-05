package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_notes")
data class BookNote(
    @PrimaryKey(autoGenerate = true)
    val noteId: Long = 0,
    val bookId: Long = 0,
    val chapterId: Long = 0,
    val contentId: Long = 0,
    val anchorText: String = "",
    val noteText: String = "",
    val highlightColor: String = "黄",
    val createdAt: Long = System.currentTimeMillis()
)
