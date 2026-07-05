package com.tcm.casebook.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "prescriptions",
    foreignKeys = [
        ForeignKey(
            entity = Visit::class,
            parentColumns = ["visitId"],
            childColumns = ["visitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Prescription(
    @PrimaryKey(autoGenerate = true)
    val prescriptionId: Long = 0,
    val visitId: Long = 0,
    val formulaName: String = "",
    val medicines: String = "",           // JSON 数组（中药饮片）
    val patentMedicines: String = "",     // JSON 数组（中成药）
    val totalDoses: Int = 3,
    val decoctionMethod: String = "水煎服，日一剂，分两次温服",
    val createdAt: Long = System.currentTimeMillis()
)
