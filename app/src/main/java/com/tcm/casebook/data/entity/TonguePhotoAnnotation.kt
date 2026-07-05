package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "tongue_photo_annotations",
    foreignKeys = [
        ForeignKey(
            entity = TongueImage::class,
            parentColumns = ["imageId"],
            childColumns = ["imageId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TonguePhotoAnnotation(
    @PrimaryKey(autoGenerate = true)
    val annotationId: Long = 0,
    val imageId: Long = 0,
    val type: String = "circle",      // circle / arrow / text
    val x: Float = 0f,
    val y: Float = 0f,
    val endX: Float = 0f,
    val endY: Float = 0f,
    val radius: Float = 0f,
    val text: String = "",
    val color: String = "#E07A5F",
    val createdAt: Long = System.currentTimeMillis()
)
