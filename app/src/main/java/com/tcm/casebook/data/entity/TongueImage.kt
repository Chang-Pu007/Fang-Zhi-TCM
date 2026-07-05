package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "tongue_images",
    foreignKeys = [
        ForeignKey(
            entity = Visit::class,
            parentColumns = ["visitId"],
            childColumns = ["visitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TongueImage(
    @PrimaryKey(autoGenerate = true)
    val imageId: Long = 0,
    val visitId: Long = 0,
    val patientId: Long = 0,             // 冗余患者 ID，便于舌象历史查询
    val filePath: String = "",
    val thumbnailPath: String = "",
    val captureTime: Long = System.currentTimeMillis(),
    val notes: String = "",              // 标注信息 JSON（兼容旧数据）
    val photoType: String = "upper"      // upper / lower
)
