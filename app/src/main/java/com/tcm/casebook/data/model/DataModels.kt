package com.tcm.casebook.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FemaleProfile(
    val menarcheAge: String = "",
    val cycleDays: String = "",
    val periodDays: String = "",
    val lastMenstrual: Long = 0,
    val menstrualVolume: String = "",
    val menstrualColor: String = "",
    val bloodClot: String = "",
    val dysmenorrhea: Int = 0,
    val leukorrhea: String = "",
    val pregnancies: String = "",
    val deliveries: String = "",
    val miscarriages: String = "",
    val lastDelivery: Long = 0
)

@Serializable
data class MaleProfile(
    val spermatorrheaFreq: String = "",
    val prematureEjaculation: String = "",
    val sexualFunction: String = "",
    val prostateCondition: String = ""
)

@Serializable
data class SurgeryRecord(
    val name: String = "",
    val time: Long = 0
)

@Serializable
data class InspectionData(
    val faceColor: String = "",
    val tongueQuality: List<String> = emptyList(),
    val tongueCoating: List<String> = emptyList(),
    val tongueFluid: String = "",
    val specialInspection: String = ""
)

@Serializable
data class InquiryData(
    val coldHeat: String = "",
    val coldHeatDetail: String = "",
    val sweat: List<SymptomItem> = emptyList(),
    val painLocation: List<String> = emptyList(),
    val painNature: List<String> = emptyList(),
    val painPress: String = "",
    val painTemp: String = "",
    val painTime: String = "",
    val thirst: String = "",
    val temperaturePref: String = "",
    val appetite: String = "",
    val taste: List<String> = emptyList(),
    val foodCraving: String = "",
    val sleep: List<String> = emptyList(),
    val stool: List<String> = emptyList(),
    val urine: List<String> = emptyList(),
    val chestAbdomen: List<String> = emptyList(),
    val earsEyes: List<String> = emptyList(),
    val menstruation: String = "",
    val leukorrheaDetail: String = "",
    // 新增问诊扩展字段（仅 JSON 模型，不影响数据库表结构）
    val height: String = "",
    val weight: String = "",
    val emotionState: List<String> = emptyList(),
    val symptomRhythm: List<String> = emptyList(),
    val reliefFactors: List<String> = emptyList(),
    val pastTreatment: String = "",
    val dietPreference: List<String> = emptyList(),
    val stoolDetail: List<String> = emptyList(),
    val bodyAreaSymptoms: List<String> = emptyList(),
    val skinSymptoms: List<String> = emptyList(),
    val muscleBone: List<String> = emptyList(),
    val maleSpecial: String = "",
    val femaleSpecial: String = ""
)

@Serializable
data class SymptomItem(
    val name: String = "",
    val degree: Int = 0
)

@Serializable
data class PalpationData(
    val leftCun: PulseData = PulseData(),
    val leftGuan: PulseData = PulseData(),
    val leftChi: PulseData = PulseData(),
    val rightCun: PulseData = PulseData(),
    val rightGuan: PulseData = PulseData(),
    val rightChi: PulseData = PulseData(),
    val abdomen: AbdomenData = AbdomenData(),
    val pulseSketch: String = ""
)

@Serializable
data class PulseData(
    val position: String = "",
    val rate: String = "",
    val shape: List<String> = emptyList(),
    val force: String = "",
    val momentum: String = ""
) {
    fun label(): String {
        val parts = listOf(position, rate) + shape + listOf(force, momentum)
        return parts.filter { it.isNotBlank() }.joinToString("")
    }
}

@Serializable
data class AbdomenData(
    val epigastrium: List<String> = emptyList(),
    val hypochondrium: List<String> = emptyList(),
    val periumbilical: List<String> = emptyList(),
    val lowerAbdomen: List<String> = emptyList()
)

@Serializable
data class DoctorAdvice(
    val doses: Int = 3,
    val decoctionMethod: String = "",
    val lifestyle: String = "",
    val diet: String = "",
    val emotion: String = "",
    val followUpDate: Long = 0
)

@Serializable
data class MedicineItem(
    val name: String = "",
    val dosage: Float = 0f,
    val unit: String = "g",
    val processing: String = "生",
    val specialDecoction: List<String> = emptyList()
)

@Serializable
data class FormulaMedicine(
    val name: String = "",
    val dosage: Float = 0f,
    val processing: String = "生"
)

@Serializable
data class TongueMark(
    val x: Float = 0f,
    val y: Float = 0f,
    val label: String = ""
)

@Serializable
data class Annotation(
    val text: String = "",
    val author: String = ""
)

// ===== 医案模板引擎 =====

@Serializable
data class TemplateGroup(
    val groupId: String = "",
    val name: String = "",
    val type: String = "text",          // text / prescription_quote / image_quote / classic_quote / structured
    val required: Boolean = false,
    val sort: Int = 0,
    val hint: String = ""
)

// ===== 就诊模板模块配置 =====

@Serializable
data class VisitModuleConfig(
    val moduleId: String = "",
    val name: String = "",
    val enabled: Boolean = true,
    val sort: Int = 0,
    val showInMinimal: Boolean = true   // 极简模式下是否显示
)

@Serializable
data class CustomGroupValue(
    val moduleId: String = "",
    val value: String = ""
)

@Serializable
data class CaseSection(
    val groupId: String = "",
    val name: String = "",
    val type: String = "text",
    val content: String = "",
    val annotations: List<Annotation> = emptyList(),
    val classicQuotes: List<ClassicQuoteRef> = emptyList(),
    val images: List<String> = emptyList()
)

@Serializable
data class ClassicQuoteRef(
    val source: String = "",
    val chapter: String = "",
    val text: String = ""
)

// ===== 中药扩展 =====

@Serializable
data class HerbSourceClassic(
    val book: String = "",
    val grade: String = "",
    val category: String = ""
)

@Serializable
data class ProcessingVariety(
    val name: String = "",
    val processing: String = ""
)

@Serializable
data class AttachedHerb(
    val name: String = "",
    val relation: String = ""
)

@Serializable
data class ClassicExcerpt(
    val book: String = "",
    val text: String = ""
)

// ===== 中成药处方项 =====

@Serializable
data class PrescriptionPatentItem(
    val medicineId: Long = 0,
    val name: String = "",
    val specification: String = "",
    val usage: String = "",
    val dosageNote: String = ""
)

// ===== 典籍导入 JSON =====

@Serializable
data class BookImportJson(
    val bookName: String = "",
    val author: String = "",
    val dynasty: String = "",
    val category: String = "经方",
    val structureType: String = "卷篇章",
    val chapters: List<ChapterImportJson> = emptyList()
)

@Serializable
data class ChapterImportJson(
    val title: String = "",
    val level: Int = 1,
    val sequence: Int = 0,
    val contents: List<ContentImportJson> = emptyList(),
    val children: List<ChapterImportJson> = emptyList()
)

@Serializable
data class ContentImportJson(
    val sequence: Int = 0,
    val originalText: String = "",
    val annotation: String = "",
    val translation: String = ""
)
