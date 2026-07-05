package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "book_contents",
    foreignKeys = [
        ForeignKey(
            entity = BookChapter::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BookContent(
    @PrimaryKey(autoGenerate = true)
    val contentId: Long = 0,
    val chapterId: Long = 0,
    val sequence: Int = 0,
    val originalText: String = "",
    val annotation: String = "",
    val translation: String = "",
    val classicQuoteId: Long? = null
)
