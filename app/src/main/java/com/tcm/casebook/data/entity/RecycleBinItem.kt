package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recycle_bin")
data class RecycleBinItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String = "",
    val originalId: Long? = null,
    val name: String = "",
    val contentJson: String = "",
    val deletedAt: Long = System.currentTimeMillis()
)
