package com.tcm.casebook.data.model

@kotlinx.serialization.Serializable
data class PatientEditDraft(
    val draftId: Long = 0,
    val name: String = "",
    val gender: String = "男",
    val birthDate: String = "",
    val marriage: String = "",
    val occupation: String = "",
    val address: String = "",
    val phone: String = "",
    val medicalHistory: String = "",
    val surgeryHistory: String = "",
    val allergyHistory: String = "",
    val familyHistory: String = "",
    val customValues: Map<String, String> = emptyMap(),
    val femaleHistory: FemaleHistory = FemaleHistory()
)
