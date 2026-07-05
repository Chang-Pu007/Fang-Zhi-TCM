package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "ebook_chapters",
    foreignKeys = [
        ForeignKey(
            entity = EbookBook::class,
            parentColumns = ["ebookId"],
            childColumns = ["ebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EbookChapter(
    @PrimaryKey(autoGenerate = true)
    val chapterId: Long = 0,
    val ebookId: Long = 0,
    val parentChapterId: Long? = null,
    val title: String = "",
    val sequence: Int = 0,
    val level: Int = 1,
    val content: String = ""
)
