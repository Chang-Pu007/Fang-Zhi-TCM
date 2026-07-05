package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "ebook_comments",
    foreignKeys = [
        ForeignKey(
            entity = EbookBook::class,
            parentColumns = ["ebookId"],
            childColumns = ["ebookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EbookChapter::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EbookComment(
    @PrimaryKey(autoGenerate = true)
    val commentId: Long = 0,
    val ebookId: Long = 0,
    val chapterId: Long = 0,
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
