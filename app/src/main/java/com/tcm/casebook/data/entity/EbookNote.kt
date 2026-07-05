package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ebook_notes",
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
    ],
    indices = [Index(value = ["ebookId"]), Index(value = ["chapterId"])]
)
data class EbookNote(
    @PrimaryKey(autoGenerate = true)
    val noteId: Long = 0,
    val ebookId: Long = 0,
    val chapterId: Long = 0,
    val selectedText: String = "",
    val noteContent: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
