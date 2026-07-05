package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "book_chapters",
    foreignKeys = [
        ForeignKey(
            entity = MedicalBook::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookChapter::class,
            parentColumns = ["chapterId"],
            childColumns = ["parentChapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BookChapter(
    @PrimaryKey(autoGenerate = true)
    val chapterId: Long = 0,
    val bookId: Long = 0,
    val parentChapterId: Long? = null,
    val title: String = "",
    val sequence: Int = 0,
    val level: Int = 1
)
