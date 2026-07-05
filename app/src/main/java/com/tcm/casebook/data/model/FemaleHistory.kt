package com.tcm.casebook.data.model

@kotlinx.serialization.Serializable
data class FemaleHistory(
    // 月经
    val menarcheAge: String = "",
    val cycleDays: String = "",
    val periodDays: String = "",
    val lastMenstrual: Long = 0L,
    val menstrualVolume: String = "", // 少/中/多
    val menstrualColor: String = "", // 淡红/鲜红/暗红/紫黑/淡黯
    val bloodClot: String = "", // 无/少量/多
    val bloodClotColor: String = "", // 暗红/紫黑/淡红
    val menstrualSmell: String = "", // 无/腥/臭/酸/腐
    val dysmenorrhea: Int = 0,
    val painNature: List<String> = emptyList(),
    val painTime: List<String> = emptyList(),
    val painLocation: List<String> = emptyList(),
    val accompanyingSymptoms: List<String> = emptyList(),
    val reliefFactors: List<String> = emptyList(),

    // 经期状态
    val inMenstruation: Boolean = false,
    val periodEndDate: Long = 0L,

    // 带下
    val leukorrheaAmount: String = "", // 少/中/多
    val leukorrheaColor: String = "", // 白/黄/赤白/青/灰黑/淡红
    val leukorrheaQuality: String = "", // 清稀/黏稠/脓性/豆腐渣样/泡沫样/凝乳样/水样
    val leukorrheaSmell: String = "", // 无/腥/臭/酸

    // 胎产
    val breastfeeding: Boolean = false,
    val menopause: Boolean = false,

    // 杂项
    val regularMenstruation: Boolean = true,
    val irregularDescription: String = "",
    val premenstrualBreastTenderness: String = "", // 无/轻度/中度/重度
    val customTags: List<String> = emptyList()
)
