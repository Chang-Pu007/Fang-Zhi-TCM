package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(
    contentEntity = EbookChapter::class,
    tokenizer = "unicode61"
)
@Entity(tableName = "ebook_chapter_fts")
data class EbookChapterFts(
    val content: String = ""
)
