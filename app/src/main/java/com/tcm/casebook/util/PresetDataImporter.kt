package com.tcm.casebook.util

import android.content.Context
import com.tcm.casebook.data.entity.*
import com.tcm.casebook.data.model.*
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object PresetDataImporter {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Serializable
    data class TemplatePreset(
        val name: String,
        val isDefault: Boolean = false,
        val groups: List<TemplateGroup> = emptyList()
    )

    @Serializable
    data class HerbPreset(
        val name: String,
        val category: String = "",
        val property: String = "",
        val flavor: String = "",
        val meridian: String = "",
        val dosageMin: Float = 0f,
        val dosageMax: Float = 0f,
        val usageDetail: String = "",
        val contraindications: String = "",
        val attentionDetail: String = "",
        val efficacy: String = "",
        val processingVarieties: List<ProcessingVariety> = emptyList(),
        val attachedHerbs: List<AttachedHerb> = emptyList(),
        val sourceClassics: List<HerbSourceClassic> = emptyList(),
        val classicExcerpts: List<ClassicExcerpt> = emptyList(),
        val modernResearch: String = "",
        val isToxic: Boolean = false,
        val toxicity: String = ""
    )

    @Serializable
    data class PatentMedicinePreset(
        val name: String,
        val brandName: String = "",
        val composition: String = "",
        val efficacy: String = "",
        val indication: String = "",
        val usage: String = "",
        val contraindications: String = "",
        val specification: String = "",
        val category: String = "内科",
        val sourceStandard: String = ""
    )

    @Serializable
    data class FormulaPreset(
        val name: String,
        val category: String = "",
        val subCategory: String = "",
        val dosageForm: String = "",
        val source: String = "",
        val formulaSong: String = "",
        val originalComposition: String = "",
        val dosagePerTime: String = "",
        val efficacy: String = "",
        val indication: String = "",
        val differentiationPoints: String = "",
        val composition: List<FormulaMedicine> = emptyList(),
        val analysis: String = "",
        val pageNumber: String = "",
        val originalText: String = ""
    )

    @Serializable
    data class QuotePreset(
        val source: String,
        val chapter: String = "",
        val content: String = "",
        val keywords: String = ""
    )

    @Serializable
    data class NormativePhrasePreset(
        val triggerText: String,
        val category: String,
        val suggestions: List<SuggestionItem> = emptyList()
    )

    @Serializable
    data class SuggestionItem(
        val text: String,
        val source: String = ""
    )

    @Serializable
    data class KnowledgeModulePreset(
        val name: String,
        val iconName: String = "star",
        val category: String = "custom_notebook",
        val sortOrder: Int = 0
    )

    @Serializable
    data class FamousDoctorCasePreset(
        val title: String,
        val doctorName: String = "",
        val dynasty: String = "",
        val symptoms: String = "",
        val syndrome: String = "",
        val treatment: String = "",
        val prescriptionName: String = "",
        val prescriptionComposition: String = "",
        val caseText: String = "",
        val tags: String = "",
        val sourceBook: String = ""
    )

    @Serializable
    data class BookPreset(
        val name: String,
        val author: String = "",
        val dynasty: String = "",
        val category: String = "经方",
        val structureType: String = "卷篇章",
        val chapters: List<ChapterPreset> = emptyList()
    )

    @Serializable
    data class ChapterPreset(
        val title: String,
        val level: Int = 1,
        val sequence: Int = 0,
        val contents: List<ContentPreset> = emptyList(),
        val children: List<ChapterPreset> = emptyList()
    )

    @Serializable
    data class ContentPreset(
        val sequence: Int = 0,
        val originalText: String = "",
        val annotation: String = "",
        val translation: String = ""
    )

    @Serializable
    data class DrugAnnotationCard(
        val book: String = "",
        val author: String = "",
        val content: String = "",
        val isMarked: Boolean = false,
        val isExpanded: Boolean = true
    )

    @Serializable
    data class DrugPreset(
        val name: String,
        val category: String = "",
        val drugIntroduction: String = "",
        val classicAnnotations: List<DrugAnnotationCard> = emptyList(),
        val modernResearch: String = "",
        val isMarked: Boolean = false
    )

    @Serializable
    data class PresetWrapper<T>(val items: List<T> = emptyList())

    suspend fun importCaseTemplates(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("medical_case_templates.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<TemplatePreset>>(text)
            data.items.forEach { t ->
                repo.saveTemplate(
                    MedicalCaseTemplate(
                        name = t.name,
                        groups = JsonUtil.toJson(t.groups),
                        isDefault = t.isDefault,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importHerbs(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("herbs.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<HerbPreset>>(text)
            data.items.forEach { h ->
                repo.saveHerb(
                    Herb(
                        name = h.name,
                        category = h.category,
                        property = h.property,
                        flavor = h.flavor,
                        meridian = h.meridian,
                        dosageMin = h.dosageMin,
                        dosageMax = h.dosageMax,
                        usageDetail = h.usageDetail,
                        contraindications = h.contraindications,
                        attentionDetail = h.attentionDetail,
                        efficacy = h.efficacy,
                        processingVarieties = JsonUtil.toJson(h.processingVarieties),
                        attachedHerbs = JsonUtil.toJson(h.attachedHerbs),
                        sourceClassics = JsonUtil.toJson(h.sourceClassics),
                        classicExcerpts = JsonUtil.toJson(h.classicExcerpts),
                        modernResearch = h.modernResearch,
                        isToxic = h.isToxic,
                        toxicity = h.toxicity,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importDrugs(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("drugs.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<DrugPreset>>(text)
            data.items.forEach { d ->
                repo.saveDrug(
                    Drug(
                        name = d.name,
                        category = d.category,
                        drugIntroduction = d.drugIntroduction,
                        classicAnnotations = JsonUtil.toJson(d.classicAnnotations),
                        modernResearch = d.modernResearch,
                        isMarked = d.isMarked,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importPatentMedicines(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("patent_medicines.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<PatentMedicinePreset>>(text)
            data.items.forEach { m ->
                // 去重：已存在同名中成药则跳过
                val existing = repo.patentMedicineDao.getByName(m.name)
                if (existing == null) {
                    repo.savePatentMedicine(
                        PatentMedicine(
                            name = m.name,
                            brandName = m.brandName,
                            composition = m.composition,
                            efficacy = m.efficacy,
                            indication = m.indication,
                            usage = m.usage,
                            contraindications = m.contraindications,
                            specification = m.specification,
                            category = m.category,
                            sourceStandard = m.sourceStandard,
                            sourceType = "预置"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importBooks(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("medical_books.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<BookPreset>>(text)
            data.items.forEach { b ->
                val bookId = repo.saveBook(
                    MedicalBook(
                        name = b.name,
                        author = b.author,
                        dynasty = b.dynasty,
                        category = b.category,
                        structureType = b.structureType,
                        sourceType = "预置"
                    )
                )
                importChaptersRecursive(repo, bookId, b.chapters)
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    private suspend fun importChaptersRecursive(
        repo: AppRepository,
        bookId: Long,
        chapters: List<ChapterPreset>,
        parentId: Long? = null
    ) {
        chapters.forEachIndexed { index, chapter ->
            val chapterId = repo.saveChapter(
                BookChapter(
                    bookId = bookId,
                    parentChapterId = parentId,
                    title = chapter.title,
                    sequence = if (chapter.sequence == 0) index else chapter.sequence,
                    level = chapter.level
                )
            )
            val contents = chapter.contents.mapIndexed { i, c ->
                BookContent(
                    chapterId = chapterId,
                    sequence = if (c.sequence == 0) i else c.sequence,
                    originalText = c.originalText,
                    annotation = c.annotation,
                    translation = c.translation
                )
            }
            if (contents.isNotEmpty()) repo.saveContents(contents)
            if (chapter.children.isNotEmpty()) {
                importChaptersRecursive(repo, bookId, chapter.children, chapterId)
            }
        }
    }

    suspend fun importFormulas(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("formulas.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<FormulaPreset>>(text)
            data.items.forEach { f ->
                repo.saveFormula(
                    Formula(
                        name = f.name,
                        category = f.category,
                        subCategory = f.subCategory,
                        dosageForm = f.dosageForm,
                        source = f.source,
                        formulaSong = f.formulaSong,
                        originalComposition = f.originalComposition,
                        dosagePerTime = f.dosagePerTime,
                        efficacy = f.efficacy,
                        indication = f.indication,
                        differentiationPoints = f.differentiationPoints,
                        composition = JsonUtil.toJson(f.composition),
                        analysis = f.analysis,
                        pageNumber = f.pageNumber,
                        originalText = f.originalText,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importQuotes(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("quotes.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<QuotePreset>>(text)
            data.items.forEach { q ->
                repo.saveQuote(
                    ClassicQuote(
                        source = q.source,
                        chapter = q.chapter,
                        content = q.content,
                        keywords = q.keywords,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importNormativePhrases(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("normative_phrases.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<NormativePhrasePreset>>(text)
            data.items.forEach { p ->
                repo.saveNormativePhrase(
                    NormativePhrase(
                        triggerText = p.triggerText,
                        category = p.category,
                        suggestions = JsonUtil.toJson(p.suggestions),
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importKnowledgeModules(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("knowledge_modules.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<KnowledgeModulePreset>>(text)
            data.items.forEach { m ->
                repo.saveKnowledgeModule(
                    KnowledgeModule(
                        name = m.name,
                        iconName = m.iconName,
                        category = m.category,
                        sortOrder = m.sortOrder,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }

    suspend fun importFamousDoctorCases(context: Context, repo: AppRepository) {
        try {
            val text = context.assets.open("famous_doctor_cases.json").bufferedReader().use { it.readText() }
            val data = json.decodeFromString<PresetWrapper<FamousDoctorCasePreset>>(text)
            data.items.forEach { c ->
                repo.saveFamousDoctorCase(
                    FamousDoctorCase(
                        title = c.title,
                        doctorName = c.doctorName,
                        dynasty = c.dynasty,
                        symptoms = c.symptoms,
                        syndrome = c.syndrome,
                        treatment = c.treatment,
                        prescriptionName = c.prescriptionName,
                        prescriptionComposition = c.prescriptionComposition,
                        caseText = c.caseText,
                        tags = c.tags,
                        sourceBook = c.sourceBook,
                        sourceType = "预置"
                    )
                )
            }
        } catch (e: Exception) {
            // 缺少预置数据时静默跳过
        }
    }
}
