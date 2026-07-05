package com.tcm.casebook.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.tcm.casebook.data.database.AppDatabase
import com.tcm.casebook.data.entity.*
import com.tcm.casebook.data.model.*
import com.tcm.casebook.util.DateUtil
import com.tcm.casebook.util.DocxExporter
import com.tcm.casebook.util.HerbTxtParser
import com.tcm.casebook.util.JsonUtil
import com.tcm.casebook.util.PresetDataImporter
import com.tcm.casebook.util.TagMigrationUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class AppRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val ctx = context.applicationContext

    val patientDao = db.patientDao()
    val visitDao = db.visitDao()
    val prescriptionDao = db.prescriptionDao()
    val tongueImageDao = db.tongueImageDao()
    val medicalCaseDao = db.medicalCaseDao()
    val medicalCaseTemplateDao = db.medicalCaseTemplateDao()
    val visitTemplateDao = db.visitTemplateDao()
    val customGroupDao = db.customGroupDao()
    val herbDao = db.herbDao()
    val formulaDao = db.formulaDao()
    val classicQuoteDao = db.classicQuoteDao()
    val patentMedicineDao = db.patentMedicineDao()
    val medicalBookDao = db.medicalBookDao()
    val bookChapterDao = db.bookChapterDao()
    val bookContentDao = db.bookContentDao()
    val bookNoteDao = db.bookNoteDao()
    val bookCorrectionDao = db.bookCorrectionDao()
    val normativePhraseDao = db.normativePhraseDao()
    val knowledgeModuleDao = db.knowledgeModuleDao()
    val customNotebookItemDao = db.customNotebookItemDao()
    val ebookBookDao = db.ebookBookDao()
    val ebookChapterDao = db.ebookChapterDao()
    val ebookCommentDao = db.ebookCommentDao()
    val ebookChapterFtsDao = db.ebookChapterFtsDao()
    val ebookNoteDao = db.ebookNoteDao()
    val recycleBinDao = db.recycleBinDao()
    val famousDoctorCaseDao = db.famousDoctorCaseDao()
    val patientDraftDao = db.patientDraftDao()
    val patientFieldConfigDao = db.patientFieldConfigDao()
    val patientFemaleHistoryDao = db.patientFemaleHistoryDao()
    val patientCustomValueDao = db.patientCustomValueDao()
    val visitCustomValueDao = db.visitCustomValueDao()
    val tagDao = db.tagDao()
    val tonguePhotoAnnotationDao = db.tonguePhotoAnnotationDao()
    val termDictionaryDao = db.termDictionaryDao()
    val herbalClassicDao = db.herbalClassicDao()
    val drugDao = db.drugDao()
    val proprietaryDrugDao = db.proprietaryDrugDao()
    val bookDao = db.bookDao()
    val meridianDao = db.meridianDao()
    val acupointDao = db.acupointDao()
    val favoriteFormulaDao = db.favoriteFormulaDao()

    suspend fun ensurePatientFieldConfigs() {
        if (patientFieldConfigDao.getAll().first().isEmpty()) {
            val defaults = listOf(
                PatientFieldConfig(fieldName = "姓名", fieldType = "text", isRequired = true, showInSummary = true, sortOrder = 0, category = "基础信息"),
                PatientFieldConfig(fieldName = "性别", fieldType = "single_tag", isRequired = false, showInSummary = true, sortOrder = 1, category = "基础信息", optionsJson = JsonUtil.toJson(listOf("男", "女"))),
                PatientFieldConfig(fieldName = "出生年月", fieldType = "date", isRequired = false, showInSummary = false, sortOrder = 2, category = "基础信息"),
                PatientFieldConfig(fieldName = "年龄", fieldType = "number", isRequired = false, showInSummary = true, sortOrder = 3, category = "基础信息"),
                PatientFieldConfig(fieldName = "电话", fieldType = "text", isRequired = false, showInSummary = true, sortOrder = 4, category = "基础信息"),
                PatientFieldConfig(fieldName = "常住地址", fieldType = "textarea", isRequired = false, showInSummary = false, sortOrder = 5, category = "基础信息"),
                PatientFieldConfig(fieldName = "婚姻状况", fieldType = "single_tag", isRequired = false, showInSummary = false, sortOrder = 6, category = "基础信息", optionsJson = JsonUtil.toJson(listOf("未婚", "已婚", "离异", "丧偶"))),
                PatientFieldConfig(fieldName = "职业", fieldType = "single_tag", isRequired = false, showInSummary = false, sortOrder = 7, category = "基础信息", optionsJson = JsonUtil.toJson(listOf("学生", "教师", "工人", "务农", "商人", "职员", "无业", "退休"))),
                PatientFieldConfig(fieldName = "既往史", fieldType = "multi_tag", isRequired = false, showInSummary = false, sortOrder = 8, category = "病史", optionsJson = JsonUtil.toJson(listOf("高血压", "糖尿病", "冠心病", "肝炎", "结核", "手术史", "过敏史"))),
                PatientFieldConfig(fieldName = "既往史备注", fieldType = "textarea", isRequired = false, showInSummary = false, sortOrder = 9, category = "病史"),
                PatientFieldConfig(fieldName = "家族史", fieldType = "textarea", isRequired = false, showInSummary = false, sortOrder = 10, category = "病史")
            )
            defaults.forEach { patientFieldConfigDao.insert(it) }
        }
    }

    suspend fun ensurePresetsImported() {
        ensurePatientFieldConfigs()
        TagMigrationUtil.migrateIfNeeded(ctx, this)
        ensureDefaultTags()
        if (medicalCaseTemplateDao.count() == 0) {
            PresetDataImporter.importCaseTemplates(ctx, this)
        }
        if (visitTemplateDao.count() == 0) {
            insertDefaultVisitTemplates()
        } else {
            ensureRevisitTemplateExists()
            ensureBasicTemplateExists()
            migrateVisitTemplatesIfNeeded()
        }
        // 导入用户整理的中药饮片库数据（619味）
        if (herbDao.count() == 0) {
            PresetDataImporter.importHerbs(ctx, this)
        }
        // 导入用户整理的本草库数据
        if (drugDao.count() == 0) {
            PresetDataImporter.importDrugs(ctx, this)
        }
        val prefs = ctx.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (prefs.getInt("patent_medicine_preset_version", 0) < 2) {
            PresetDataImporter.importPatentMedicines(ctx, this)
            prefs.edit().putInt("patent_medicine_preset_version", 2).apply()
        }
        if (medicalBookDao.count() == 0) {
            PresetDataImporter.importBooks(ctx, this)
        }
        if (prefs.getInt("formula_preset_version", 0) < 2) {
            // 清除旧版预置方剂，重新导入新版510首
            formulaDao.getAll().first().filter { it.sourceType == "预置" }.forEach {
                formulaDao.delete(it)
            }
            PresetDataImporter.importFormulas(ctx, this)
            prefs.edit().putInt("formula_preset_version", 2).apply()
        }
        if (classicQuoteDao.count() == 0) {
            PresetDataImporter.importQuotes(ctx, this)
        }
        if (normativePhraseDao.count() == 0) {
            PresetDataImporter.importNormativePhrases(ctx, this)
        }
        if (knowledgeModuleDao.count() == 0) {
            PresetDataImporter.importKnowledgeModules(ctx, this)
        }
        if (famousDoctorCaseDao.count() == 0) {
            PresetDataImporter.importFamousDoctorCases(ctx, this)
        }
        syncV21TablesIfNeeded()
        // 本草库（drugs表）数据由用户手动导入，不再自动导入 herbs.txt 的 467 条数据
        // HerbTxtParser.importIfNeeded(ctx, this)
    }

    private suspend fun syncV21TablesIfNeeded() {
        // herbal_classics 表已废弃，不再从 herbs 表同步复制
        // 中药库 = herbs 表（145味），本草库 = drugs 表（468味）
        if (proprietaryDrugDao.count() == 0 && patentMedicineDao.count() > 0) {
            val patents = patentMedicineDao.getAll().first()
            patents.forEach { p ->
                proprietaryDrugDao.insert(
                    ProprietaryDrug(
                        proprietaryDrugId = p.medicineId,
                        name = p.name,
                        brandName = p.brandName,
                        composition = p.composition,
                        efficacy = p.efficacy,
                        indication = p.indication,
                        usage = p.usage,
                        contraindications = p.contraindications,
                        specification = p.specification,
                        category = p.category,
                        sourceStandard = p.sourceStandard,
                        sourceType = p.sourceType,
                        isDeleted = p.isDeleted,
                        isMarked = p.isMarked,
                        presetId = p.presetId,
                        updatedAt = p.updatedAt
                    )
                )
            }
        }
        if (bookDao.count() == 0 && medicalBookDao.count() > 0) {
            val books = medicalBookDao.getAll().first()
            books.forEach { b ->
                bookDao.insert(
                    Book(
                        bookId = b.bookId,
                        name = b.name,
                        author = b.author,
                        dynasty = b.dynasty,
                        category = b.category,
                        structureType = b.structureType,
                        sourceType = b.sourceType,
                        isDeleted = b.isDeleted,
                        presetId = b.presetId,
                        updatedAt = b.updatedAt
                    )
                )
            }
        }
    }

    fun getAllPatients(): Flow<List<Patient>> = patientDao.getAll()
    fun searchPatients(keyword: String): Flow<List<Patient>> = patientDao.search(keyword)
    suspend fun getPatient(id: Long): Patient? = patientDao.getById(id)
    suspend fun savePatient(patient: Patient): Long = patientDao.insert(patient)
    suspend fun updatePatient(patient: Patient) = patientDao.update(patient)
    suspend fun deletePatient(patient: Patient) = patientDao.delete(patient)
    suspend fun getPatientById(id: Long): Patient? = patientDao.getById(id)
    suspend fun setPatientMarked(id: Long, marked: Boolean) = patientDao.setMarked(id, marked)

    //region 患者草稿
    suspend fun getLatestPatientDraft(): PatientDraft? = patientDraftDao.getLatest()
    suspend fun getRecentPatientDraft(since: Long): PatientDraft? = patientDraftDao.getRecent(since)
    suspend fun savePatientDraft(draft: PatientDraft): Long = patientDraftDao.insert(draft)
    suspend fun clearExpiredPatientDrafts(thresholdDays: Int = 30) {
        val before = System.currentTimeMillis() - thresholdDays * 24 * 60 * 60 * 1000L
        patientDraftDao.deleteOlderThan(before)
    }
    suspend fun clearAllPatientDrafts() = patientDraftDao.deleteAll()
    //endregion

    //region 患者档案字段配置
    fun getPatientFieldConfigs(): Flow<List<PatientFieldConfig>> = patientFieldConfigDao.getAll()
    fun getPatientSummaryFields(): Flow<List<PatientFieldConfig>> = patientFieldConfigDao.getSummaryFields()
    suspend fun getPatientFieldConfig(id: Long): PatientFieldConfig? = patientFieldConfigDao.getById(id)
    suspend fun savePatientFieldConfig(config: PatientFieldConfig): Long = patientFieldConfigDao.insert(config)
    suspend fun updatePatientFieldConfig(config: PatientFieldConfig) = patientFieldConfigDao.update(config)
    suspend fun deletePatientFieldConfig(config: PatientFieldConfig) = patientFieldConfigDao.delete(config)
    suspend fun resetPatientFieldConfigs() = patientFieldConfigDao.deleteAll()
    //endregion

    //region 女性专项病史
    suspend fun getPatientFemaleHistory(patientId: Long): PatientFemaleHistory? = patientFemaleHistoryDao.getByPatient(patientId)
    suspend fun savePatientFemaleHistory(history: PatientFemaleHistory): Long = patientFemaleHistoryDao.insert(history)
    suspend fun deletePatientFemaleHistory(history: PatientFemaleHistory) = patientFemaleHistoryDao.delete(history)
    //endregion

    //region 患者自定义字段值
    suspend fun getPatientCustomValues(patientId: Long): List<PatientCustomValue> = patientCustomValueDao.getByPatient(patientId)
    suspend fun savePatientCustomValues(patientId: Long, values: Map<String, String>) {
        patientCustomValueDao.deleteByPatient(patientId)
        if (values.isNotEmpty()) {
            patientCustomValueDao.insertAll(values.map { PatientCustomValue(patientId, it.key, it.value) })
        }
    }
    //endregion

    //region 就诊自定义分组值
    suspend fun getVisitCustomValues(visitId: Long): List<VisitCustomValue> = visitCustomValueDao.getByVisit(visitId)
    suspend fun saveVisitCustomValues(visitId: Long, values: Map<String, String>) {
        visitCustomValueDao.deleteByVisit(visitId)
        if (values.isNotEmpty()) {
            visitCustomValueDao.insertAll(values.map { VisitCustomValue(visitId, it.key, it.value) })
        }
    }
    //endregion

    fun getVisitsByPatient(patientId: Long): Flow<List<Visit>> = visitDao.getByPatient(patientId)
    fun getRecentVisits(limit: Int = 50): Flow<List<Visit>> = visitDao.getRecent(limit)
    suspend fun getVisit(id: Long): Visit? = visitDao.getById(id)
    suspend fun saveVisit(visit: Visit): Long = visitDao.insert(visit)
    suspend fun updateVisit(visit: Visit) = visitDao.update(visit)
    suspend fun deleteVisit(visit: Visit) = visitDao.delete(visit)

    suspend fun getPrescriptionByVisit(visitId: Long): Prescription? = prescriptionDao.getByVisit(visitId)
    suspend fun getPrescription(id: Long): Prescription? = prescriptionDao.getById(id)
    suspend fun savePrescription(prescription: Prescription): Long = prescriptionDao.insert(prescription)

    fun getTongueImagesByVisit(visitId: Long): Flow<List<TongueImage>> = tongueImageDao.getByVisit(visitId)
    fun getTongueImagesByPatient(patientId: Long): Flow<List<TongueImage>> = tongueImageDao.getByPatient(patientId)
    suspend fun getTongueImage(id: Long): TongueImage? = tongueImageDao.getById(id)
    suspend fun saveTongueImage(image: TongueImage): Long = tongueImageDao.insert(image)
    suspend fun updateTongueImage(image: TongueImage) = tongueImageDao.update(image)
    suspend fun deleteTongueImage(image: TongueImage) = tongueImageDao.delete(image)

    fun getTonguePhotoAnnotationsByImage(imageId: Long): Flow<List<TonguePhotoAnnotation>> = tonguePhotoAnnotationDao.getByImage(imageId)
    suspend fun getTonguePhotoAnnotationsByImageSync(imageId: Long): List<TonguePhotoAnnotation> = tonguePhotoAnnotationDao.getByImageSync(imageId)
    suspend fun saveTonguePhotoAnnotation(annotation: TonguePhotoAnnotation): Long = tonguePhotoAnnotationDao.insert(annotation)
    suspend fun saveTonguePhotoAnnotations(annotations: List<TonguePhotoAnnotation>) = tonguePhotoAnnotationDao.insertAll(annotations)
    suspend fun deleteTonguePhotoAnnotation(annotation: TonguePhotoAnnotation) = tonguePhotoAnnotationDao.delete(annotation)
    suspend fun deleteTonguePhotoAnnotationsByImage(imageId: Long) = tonguePhotoAnnotationDao.deleteByImage(imageId)

    fun getAllTermDictionary(): Flow<List<TermDictionary>> = termDictionaryDao.getAll()
    fun getTermDictionaryByCategory(category: String): Flow<List<TermDictionary>> = termDictionaryDao.getByCategory(category)
    fun searchTermDictionary(keyword: String): Flow<List<TermDictionary>> = termDictionaryDao.search(keyword)
    suspend fun getTermDictionary(id: Long): TermDictionary? = termDictionaryDao.getById(id)
    suspend fun saveTermDictionary(term: TermDictionary): Long = termDictionaryDao.insert(term)
    suspend fun updateTermDictionary(term: TermDictionary) = termDictionaryDao.update(term)
    suspend fun deleteTermDictionary(term: TermDictionary) = termDictionaryDao.delete(term)
    suspend fun softDeleteTermDictionary(id: Long) = termDictionaryDao.softDelete(id)

    fun getAllCases(): Flow<List<MedicalCase>> = medicalCaseDao.getAll()
    suspend fun getCase(id: Long): MedicalCase? = medicalCaseDao.getById(id)
    suspend fun getCaseByVisit(visitId: Long): MedicalCase? = medicalCaseDao.getByVisit(visitId)
    suspend fun saveCase(medicalCase: MedicalCase): Long = medicalCaseDao.insert(medicalCase)
    suspend fun updateCase(medicalCase: MedicalCase) = medicalCaseDao.update(medicalCase)
    suspend fun deleteCase(medicalCase: MedicalCase) = medicalCaseDao.delete(medicalCase)
    suspend fun setCaseMarked(id: Long, marked: Boolean) = medicalCaseDao.setMarked(id, marked)

    fun getAllTemplates(): Flow<List<MedicalCaseTemplate>> = medicalCaseTemplateDao.getAll()
    suspend fun getDefaultTemplate(): MedicalCaseTemplate? = medicalCaseTemplateDao.getDefault()
    suspend fun getTemplate(id: Long): MedicalCaseTemplate? = medicalCaseTemplateDao.getById(id)
    suspend fun saveTemplate(template: MedicalCaseTemplate): Long = medicalCaseTemplateDao.insert(template)
    suspend fun updateTemplate(template: MedicalCaseTemplate) = medicalCaseTemplateDao.update(template)
    suspend fun deleteTemplate(template: MedicalCaseTemplate) = medicalCaseTemplateDao.delete(template)
    suspend fun softDeleteTemplate(id: Long) = medicalCaseTemplateDao.softDelete(id)
    suspend fun setDefaultTemplate(id: Long) {
        medicalCaseTemplateDao.clearDefault()
        getTemplate(id)?.let { updateTemplate(it.copy(isDefault = true)) }
    }

    //region 就诊模板
    fun getAllVisitTemplates(): Flow<List<VisitTemplate>> = visitTemplateDao.getAll()
    suspend fun getDefaultVisitTemplate(): VisitTemplate? = visitTemplateDao.getDefault()
    suspend fun getVisitTemplate(id: Long): VisitTemplate? = visitTemplateDao.getById(id)
    suspend fun saveVisitTemplate(template: VisitTemplate): Long = visitTemplateDao.insert(template)
    suspend fun updateVisitTemplate(template: VisitTemplate) = visitTemplateDao.update(template)
    suspend fun deleteVisitTemplate(template: VisitTemplate) = visitTemplateDao.delete(template)
    suspend fun softDeleteVisitTemplate(id: Long) = visitTemplateDao.softDelete(id)
    suspend fun setDefaultVisitTemplate(id: Long) {
        visitTemplateDao.clearDefault()
        getVisitTemplate(id)?.let { updateVisitTemplate(it.copy(isDefault = true)) }
    }

    private suspend fun insertDefaultVisitTemplates() {
        // 所有内置模块基线
        val baseModules = listOf(
            VisitModuleConfig("patient_info", "患者信息", enabled = true, sort = 0, showInMinimal = true),
            VisitModuleConfig("patient_symptoms", "患者症候", enabled = false, sort = 1, showInMinimal = false),
            VisitModuleConfig("chief_complaint", "主诉与症候", enabled = true, sort = 2, showInMinimal = true),
            VisitModuleConfig("inspection", "望诊", enabled = true, sort = 3, showInMinimal = true),
            VisitModuleConfig("auscultation", "闻诊", enabled = true, sort = 4, showInMinimal = false),
            VisitModuleConfig("inquiry", "问诊", enabled = true, sort = 5, showInMinimal = false),
            VisitModuleConfig("palpation", "切诊", enabled = true, sort = 6, showInMinimal = true),
            VisitModuleConfig("syndrome", "辨证", enabled = true, sort = 7, showInMinimal = true),
            VisitModuleConfig("prescription", "处方", enabled = true, sort = 8, showInMinimal = true),
            VisitModuleConfig("notes", "按语与附件", enabled = true, sort = 9, showInMinimal = false),
            VisitModuleConfig("preview", "医案总览预览", enabled = true, sort = 10, showInMinimal = false)
        )

        // 基础问诊：患者信息固定，患者症候自由输入，含舌象拍摄与图片，保留处方医嘱随访
        val basicModules = baseModules.map {
            when (it.moduleId) {
                "patient_info" -> it.copy(showInMinimal = true)
                "patient_symptoms" -> it.copy(enabled = true, showInMinimal = true)
                "chief_complaint" -> it.copy(enabled = false, showInMinimal = false)
                "inspection" -> it.copy(enabled = false, showInMinimal = false)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(enabled = false, showInMinimal = false)
                "palpation" -> it.copy(enabled = false, showInMinimal = false)
                "syndrome" -> it.copy(enabled = true, showInMinimal = true)
                "prescription" -> it.copy(enabled = true, showInMinimal = true)
                "notes" -> it.copy(name = "医嘱与随访", showInMinimal = true)
                else -> it
            }
        }

        // 六段式医案：完整流程，六段式结构
        val sixSectionModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "主诉与现病史", showInMinimal = true)
                "inspection" -> it.copy(showInMinimal = true)
                "inquiry" -> it.copy(showInMinimal = true)
                "palpation" -> it.copy(showInMinimal = true)
                "syndrome" -> it.copy(showInMinimal = true)
                "prescription" -> it.copy(showInMinimal = true)
                "notes" -> it.copy(name = "医嘱与随访", showInMinimal = true)
                "preview" -> it.copy(showInMinimal = true)
                else -> it
            }
        }

        // 叶天士式：极简、文言、核心模块
        val yeTianshiModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "症状", showInMinimal = true)
                "inspection" -> it.copy(name = "舌脉", showInMinimal = true)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(enabled = false, showInMinimal = false)
                "palpation" -> it.copy(enabled = false, showInMinimal = false)
                "syndrome" -> it.copy(name = "辨证", showInMinimal = true)
                "prescription" -> it.copy(name = "处方", showInMinimal = true)
                "notes" -> it.copy(name = "按语", showInMinimal = true)
                "preview" -> it.copy(showInMinimal = true)
                else -> it
            }
        }

        // 自由空白：仅保留患者信息与自由记录
        val freeBlankModules = baseModules.map {
            when (it.moduleId) {
                "patient_info" -> it.copy(showInMinimal = true)
                "notes" -> it.copy(name = "自由记录", showInMinimal = true)
                else -> it.copy(enabled = false, showInMinimal = false)
            }
        }

        // 妇科初诊：突出妇科问诊与月经带下
        val gynecologyModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "妇科主诉", showInMinimal = true)
                "inspection" -> it.copy(name = "望诊（面色、舌象）", showInMinimal = true)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(name = "妇科问诊（经带胎产）", showInMinimal = true)
                "palpation" -> it.copy(name = "切诊（乳腹、脉象）", showInMinimal = true)
                "syndrome" -> it.copy(name = "辨证", showInMinimal = true)
                "prescription" -> it.copy(name = "处方", showInMinimal = true)
                "notes" -> it.copy(name = "医嘱与调护", showInMinimal = true)
                else -> it
            }
        }

        // 外感急诊：突出寒热、咳嗽、急症处理
        val emergencyModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "外感主诉", showInMinimal = true)
                "inspection" -> it.copy(name = "望诊（咽喉、舌象）", showInMinimal = true)
                "auscultation" -> it.copy(name = "闻诊（咳嗽、呼吸）", showInMinimal = true)
                "inquiry" -> it.copy(name = "问诊（寒热汗痛）", showInMinimal = true)
                "palpation" -> it.copy(name = "切诊（脉象、体温）", showInMinimal = true)
                "syndrome" -> it.copy(name = "辨证", showInMinimal = true)
                "prescription" -> it.copy(name = "处方", showInMinimal = true)
                "notes" -> it.copy(name = "急症医嘱", showInMinimal = true)
                else -> it
            }
        }

        // 复诊简案：精简模块，突出变化对比
        val revisitModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "复诊主诉", showInMinimal = true)
                "inspection" -> it.copy(name = "望诊（舌象对比）", showInMinimal = true)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(name = "问诊变化", showInMinimal = false)
                "palpation" -> it.copy(name = "切诊（脉象对比）", showInMinimal = true)
                "syndrome" -> it.copy(name = "辨证", showInMinimal = true)
                "prescription" -> it.copy(name = "处方", showInMinimal = true)
                "notes" -> it.copy(name = "医嘱调护", showInMinimal = true)
                "preview" -> it.copy(showInMinimal = false)
                else -> it
            }
        }

        val templates = listOf(
            VisitTemplate(
                name = "基础问诊",
                description = "患者信息固定，患者症候可自由输入，含舌象拍摄与图片，保留处方医嘱随访",
                category = "基础",
                moduleConfigJson = JsonUtil.toJson(basicModules),
                mode = "complete",
                isDefault = false,
                sourceType = "预置",
                sortOrder = 0
            ),
            VisitTemplate(
                name = "六段式医案",
                description = "一般资料、四诊、辨证、治法、处方、医嘱随访的完整六段式结构",
                category = "门诊",
                moduleConfigJson = JsonUtil.toJson(sixSectionModules),
                mode = "complete",
                isDefault = true,
                sourceType = "预置",
                sortOrder = 1
            ),
            VisitTemplate(
                name = "叶天士式",
                description = "极简文言医案：症状、舌脉、辨证处方、按语",
                category = "门诊",
                moduleConfigJson = JsonUtil.toJson(yeTianshiModules),
                mode = "minimal",
                sourceType = "预置",
                sortOrder = 2
            ),
            VisitTemplate(
                name = "自由空白",
                description = "仅保留患者信息与自由记录，适合自定义书写",
                category = "通用",
                moduleConfigJson = JsonUtil.toJson(freeBlankModules),
                mode = "complete",
                sourceType = "预置",
                sortOrder = 3
            ),
            VisitTemplate(
                name = "妇科初诊",
                description = "针对妇科患者的初诊信息采集",
                category = "妇科",
                moduleConfigJson = JsonUtil.toJson(gynecologyModules),
                mode = "complete",
                sourceType = "预置",
                sortOrder = 4
            ),
            VisitTemplate(
                name = "外感急诊",
                description = "外感发热、急症就诊的快速采集模板",
                category = "急诊",
                moduleConfigJson = JsonUtil.toJson(emergencyModules),
                mode = "complete",
                sourceType = "预置",
                sortOrder = 5
            ),
            VisitTemplate(
                name = "复诊简案",
                description = "复诊专用：聚焦病情变化、舌脉对比与处方调整",
                category = "复诊",
                moduleConfigJson = JsonUtil.toJson(revisitModules),
                mode = "minimal",
                sourceType = "预置",
                sortOrder = 6
            )
        )
        templates.forEach { visitTemplateDao.insert(it) }
    }

    private suspend fun ensureRevisitTemplateExists() {
        val all = visitTemplateDao.getAll().first()
        if (all.any { it.name == "复诊简案" && !it.isDeleted }) return
        val baseModules = listOf(
            VisitModuleConfig("patient_info", "患者信息", enabled = true, sort = 0, showInMinimal = true),
            VisitModuleConfig("patient_symptoms", "患者症候", enabled = false, sort = 1, showInMinimal = false),
            VisitModuleConfig("chief_complaint", "主诉与症候", enabled = true, sort = 2, showInMinimal = true),
            VisitModuleConfig("inspection", "望诊", enabled = true, sort = 3, showInMinimal = true),
            VisitModuleConfig("auscultation", "闻诊", enabled = true, sort = 4, showInMinimal = false),
            VisitModuleConfig("inquiry", "问诊", enabled = true, sort = 5, showInMinimal = false),
            VisitModuleConfig("palpation", "切诊", enabled = true, sort = 6, showInMinimal = true),
            VisitModuleConfig("syndrome", "辨证", enabled = true, sort = 7, showInMinimal = true),
            VisitModuleConfig("prescription", "处方", enabled = true, sort = 8, showInMinimal = true),
            VisitModuleConfig("notes", "按语与附件", enabled = true, sort = 9, showInMinimal = false),
            VisitModuleConfig("preview", "医案总览预览", enabled = true, sort = 10, showInMinimal = false)
        )
        val revisitModules = baseModules.map {
            when (it.moduleId) {
                "chief_complaint" -> it.copy(name = "复诊主诉", showInMinimal = true)
                "inspection" -> it.copy(name = "望诊（舌象对比）", showInMinimal = true)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(name = "问诊变化", showInMinimal = false)
                "palpation" -> it.copy(name = "切诊（脉象对比）", showInMinimal = true)
                "syndrome" -> it.copy(name = "辨证", showInMinimal = true)
                "prescription" -> it.copy(name = "处方", showInMinimal = true)
                "notes" -> it.copy(name = "医嘱调护", showInMinimal = true)
                "preview" -> it.copy(showInMinimal = false)
                else -> it
            }
        }
        visitTemplateDao.insert(
            VisitTemplate(
                name = "复诊简案",
                description = "复诊专用：聚焦病情变化、舌脉对比与处方调整",
                category = "复诊",
                moduleConfigJson = JsonUtil.toJson(revisitModules),
                mode = "minimal",
                sourceType = "预置",
                sortOrder = 5
            )
        )
    }

    private suspend fun ensureBasicTemplateExists() {
        val all = visitTemplateDao.getAll().first()
        if (all.any { it.name == "基础问诊" && !it.isDeleted }) return
        val baseModules = listOf(
            VisitModuleConfig("patient_info", "患者信息", enabled = true, sort = 0, showInMinimal = true),
            VisitModuleConfig("patient_symptoms", "患者症候", enabled = false, sort = 1, showInMinimal = false),
            VisitModuleConfig("chief_complaint", "主诉与症候", enabled = true, sort = 2, showInMinimal = true),
            VisitModuleConfig("inspection", "望诊", enabled = true, sort = 3, showInMinimal = true),
            VisitModuleConfig("auscultation", "闻诊", enabled = true, sort = 4, showInMinimal = false),
            VisitModuleConfig("inquiry", "问诊", enabled = true, sort = 5, showInMinimal = false),
            VisitModuleConfig("palpation", "切诊", enabled = true, sort = 6, showInMinimal = true),
            VisitModuleConfig("syndrome", "辨证", enabled = true, sort = 7, showInMinimal = true),
            VisitModuleConfig("prescription", "处方", enabled = true, sort = 8, showInMinimal = true),
            VisitModuleConfig("notes", "按语与附件", enabled = true, sort = 9, showInMinimal = false),
            VisitModuleConfig("preview", "医案总览预览", enabled = true, sort = 10, showInMinimal = false)
        )
        val basicModules = baseModules.map {
            when (it.moduleId) {
                "patient_info" -> it.copy(showInMinimal = true)
                "patient_symptoms" -> it.copy(enabled = true, showInMinimal = true)
                "chief_complaint" -> it.copy(enabled = false, showInMinimal = false)
                "inspection" -> it.copy(enabled = false, showInMinimal = false)
                "auscultation" -> it.copy(enabled = false, showInMinimal = false)
                "inquiry" -> it.copy(enabled = false, showInMinimal = false)
                "palpation" -> it.copy(enabled = false, showInMinimal = false)
                "syndrome" -> it.copy(enabled = true, showInMinimal = true)
                "prescription" -> it.copy(enabled = true, showInMinimal = true)
                "notes" -> it.copy(name = "医嘱与随访", showInMinimal = true)
                else -> it
            }
        }
        val maxOrder = all.maxOfOrNull { it.sortOrder } ?: 0
        visitTemplateDao.insert(
            VisitTemplate(
                name = "基础问诊",
                description = "患者信息固定，患者症候可自由输入，含舌象拍摄与图片，保留处方医嘱随访",
                category = "基础",
                moduleConfigJson = JsonUtil.toJson(basicModules),
                mode = "complete",
                sourceType = "预置",
                sortOrder = maxOrder + 1
            )
        )
    }

    /**
     * 将旧版合并的 syndrome_prescription 模块迁移为独立的 syndrome 和 prescription 模块。
     * 仅处理预置模板，且只执行一次（通过 SharedPreferences 标记）。
     */
    private suspend fun migrateVisitTemplatesIfNeeded() {
        val prefs = ctx.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("visit_template_syndrome_split_migrated", false)) return

        val all = visitTemplateDao.getAll().first()
        all.filter { it.sourceType == "预置" }.forEach { template ->
            val modules = JsonUtil.fromJsonList<VisitModuleConfig>(template.moduleConfigJson)
            if (modules.none { it.moduleId == "syndrome_prescription" }) return@forEach

            val newModules = modules.flatMap { mod ->
                when (mod.moduleId) {
                    "syndrome_prescription" -> listOf(
                        VisitModuleConfig("syndrome", "辨证", enabled = mod.enabled, sort = mod.sort, showInMinimal = mod.showInMinimal),
                        VisitModuleConfig("prescription", "处方", enabled = mod.enabled, sort = mod.sort + 1, showInMinimal = mod.showInMinimal)
                    )
                    else -> listOf(mod)
                }
            }.sortedBy { it.sort }
                .mapIndexed { index, mod -> mod.copy(sort = index) }

            visitTemplateDao.update(template.copy(moduleConfigJson = JsonUtil.toJson(newModules)))
        }

        prefs.edit().putBoolean("visit_template_syndrome_split_migrated", true).apply()
    }
    //endregion

    //region 自定义分组
    fun getAllCustomGroups(): Flow<List<CustomGroup>> = customGroupDao.getAll()
    fun getCustomGroupsByTemplate(templateId: Long): Flow<List<CustomGroup>> = customGroupDao.getByTemplate(templateId)
    suspend fun getCustomGroupsByTemplateSync(templateId: Long?): List<CustomGroup> = customGroupDao.getByTemplateSync(templateId)
    suspend fun getCustomGroup(id: Long): CustomGroup? = customGroupDao.getById(id)
    suspend fun saveCustomGroup(group: CustomGroup): Long = customGroupDao.insert(group)
    suspend fun updateCustomGroup(group: CustomGroup) = customGroupDao.update(group)
    suspend fun deleteCustomGroup(group: CustomGroup) = customGroupDao.delete(group)
    suspend fun softDeleteCustomGroup(id: Long) = customGroupDao.softDelete(id)
    //endregion

    fun getAllHerbs(): Flow<List<Herb>> = herbDao.getAll()
    fun searchHerbs(keyword: String): Flow<List<Herb>> = herbDao.search(keyword)
    fun getHerbsByCategory(category: String): Flow<List<Herb>> = herbDao.getByCategory(category)
    suspend fun getHerbByName(name: String): Herb? = herbDao.getByName(name)
    suspend fun getHerb(id: Long): Herb? = herbDao.getById(id)
    suspend fun saveHerb(herb: Herb): Long = herbDao.insert(herb)
    suspend fun updateHerb(herb: Herb) = herbDao.update(herb)
    suspend fun deleteHerb(herb: Herb) = herbDao.delete(herb)
    suspend fun softDeleteHerb(id: Long) = herbDao.softDelete(id)
    suspend fun setHerbMarked(id: Long, marked: Boolean) = herbDao.setMarked(id, marked)

    fun getAllFormulas(): Flow<List<Formula>> = formulaDao.getAll()
    fun searchFormulas(keyword: String): Flow<List<Formula>> = formulaDao.search(keyword)
    fun getFormulasByBook(bookId: Long): Flow<List<Formula>> = formulaDao.getByBook(bookId)
    fun getFormulasByChapter(chapterId: Long): Flow<List<Formula>> = formulaDao.getByChapter(chapterId)
    suspend fun getFormula(id: Long): Formula? = formulaDao.getById(id)
    suspend fun saveFormula(formula: Formula): Long = formulaDao.insert(formula)
    suspend fun updateFormula(formula: Formula) = formulaDao.update(formula)
    suspend fun deleteFormula(formula: Formula) = formulaDao.delete(formula)
    suspend fun softDeleteFormula(id: Long) = formulaDao.softDelete(id)
    suspend fun setFormulaMarked(id: Long, marked: Boolean) = formulaDao.setMarked(id, marked)

    fun getAllQuotes(): Flow<List<ClassicQuote>> = classicQuoteDao.getAll()
    fun searchQuotes(keyword: String): Flow<List<ClassicQuote>> = classicQuoteDao.search(keyword)
    suspend fun getQuote(id: Long): ClassicQuote? = classicQuoteDao.getById(id)
    suspend fun saveQuote(quote: ClassicQuote): Long = classicQuoteDao.insert(quote)
    suspend fun updateQuote(quote: ClassicQuote) = classicQuoteDao.update(quote)
    suspend fun deleteQuote(quote: ClassicQuote) = classicQuoteDao.delete(quote)
    suspend fun softDeleteQuote(id: Long) = classicQuoteDao.softDelete(id)

    fun getAllPatentMedicines(): Flow<List<PatentMedicine>> = patentMedicineDao.getAll()
    fun searchPatentMedicines(keyword: String): Flow<List<PatentMedicine>> = patentMedicineDao.search(keyword)
    fun getPatentMedicinesByCategory(category: String): Flow<List<PatentMedicine>> = patentMedicineDao.getByCategory(category)
    suspend fun getPatentMedicine(id: Long): PatentMedicine? = patentMedicineDao.getById(id)
    suspend fun savePatentMedicine(medicine: PatentMedicine): Long = patentMedicineDao.insert(medicine)
    suspend fun updatePatentMedicine(medicine: PatentMedicine) = patentMedicineDao.update(medicine)
    suspend fun deletePatentMedicine(medicine: PatentMedicine) = patentMedicineDao.delete(medicine)
    suspend fun softDeletePatentMedicine(id: Long) = patentMedicineDao.softDelete(id)
    suspend fun setPatentMedicineMarked(id: Long, marked: Boolean) = patentMedicineDao.setMarked(id, marked)

    fun getAllBooks(): Flow<List<MedicalBook>> = medicalBookDao.getAll()
    suspend fun getBook(id: Long): MedicalBook? = medicalBookDao.getById(id)
    suspend fun saveBook(book: MedicalBook): Long = medicalBookDao.insert(book)
    suspend fun updateBook(book: MedicalBook) = medicalBookDao.update(book)
    suspend fun deleteBook(book: MedicalBook) = medicalBookDao.delete(book)
    suspend fun softDeleteBook(id: Long) = medicalBookDao.softDelete(id)

    fun getChaptersByBook(bookId: Long): Flow<List<BookChapter>> = bookChapterDao.getByBook(bookId)
    suspend fun getChapter(id: Long): BookChapter? = bookChapterDao.getById(id)
    suspend fun saveChapter(chapter: BookChapter): Long = bookChapterDao.insert(chapter)
    suspend fun saveChapters(chapters: List<BookChapter>) = bookChapterDao.insertAll(chapters)
    suspend fun deleteChaptersByBook(bookId: Long) = bookChapterDao.deleteByBook(bookId)

    fun getContentsByChapter(chapterId: Long): Flow<List<BookContent>> = bookContentDao.getByChapter(chapterId)
    suspend fun getContent(id: Long): BookContent? = bookContentDao.getById(id)
    suspend fun saveContent(content: BookContent): Long = bookContentDao.insert(content)
    suspend fun saveContents(contents: List<BookContent>) = bookContentDao.insertAll(contents)
    suspend fun deleteContentsByChapter(chapterId: Long) = bookContentDao.deleteByChapter(chapterId)
    fun searchContents(keyword: String): Flow<List<BookContent>> = bookContentDao.search(keyword)

    fun getNotesByBook(bookId: Long): Flow<List<BookNote>> = bookNoteDao.getByBook(bookId)
    fun getNotesByContent(contentId: Long): Flow<List<BookNote>> = bookNoteDao.getByContent(contentId)
    suspend fun saveNote(note: BookNote): Long = bookNoteDao.insert(note)
    suspend fun updateNote(note: BookNote) = bookNoteDao.update(note)
    suspend fun deleteNote(note: BookNote) = bookNoteDao.delete(note)

    fun getCorrectionsByContent(contentId: Long): Flow<List<BookCorrection>> = bookCorrectionDao.getByContent(contentId)
    suspend fun saveCorrection(correction: BookCorrection): Long = bookCorrectionDao.insert(correction)
    suspend fun updateCorrection(correction: BookCorrection) = bookCorrectionDao.update(correction)
    suspend fun deleteCorrection(correction: BookCorrection) = bookCorrectionDao.delete(correction)

    fun getAllNormativePhrases(): Flow<List<NormativePhrase>> = normativePhraseDao.getAll()
    fun getNormativePhrasesByCategory(category: String): Flow<List<NormativePhrase>> = normativePhraseDao.getByCategory(category)
    fun searchNormativePhrases(input: String): Flow<List<NormativePhrase>> = normativePhraseDao.search(input)
    suspend fun getNormativePhraseByTrigger(triggerText: String): NormativePhrase? = normativePhraseDao.getByTrigger(triggerText)
    suspend fun saveNormativePhrase(phrase: NormativePhrase): Long = normativePhraseDao.insert(phrase)
    suspend fun updateNormativePhrase(phrase: NormativePhrase) = normativePhraseDao.update(phrase)
    suspend fun deleteNormativePhrase(phrase: NormativePhrase) = normativePhraseDao.delete(phrase)
    suspend fun softDeleteNormativePhrase(id: Long) = normativePhraseDao.softDelete(id)

    fun getAllKnowledgeModules(): Flow<List<KnowledgeModule>> = knowledgeModuleDao.getAll()
    suspend fun getKnowledgeModule(id: Long): KnowledgeModule? = knowledgeModuleDao.getById(id)
    suspend fun saveKnowledgeModule(module: KnowledgeModule): Long = knowledgeModuleDao.insert(module)
    suspend fun updateKnowledgeModule(module: KnowledgeModule) = knowledgeModuleDao.update(module)
    suspend fun deleteKnowledgeModule(module: KnowledgeModule) = knowledgeModuleDao.delete(module)
    suspend fun softDeleteKnowledgeModule(id: Long) = knowledgeModuleDao.softDelete(id)

    fun getCustomNotebookItems(moduleId: Long): Flow<List<CustomNotebookItem>> = customNotebookItemDao.getByModule(moduleId)
    suspend fun getCustomNotebookItem(id: Long): CustomNotebookItem? = customNotebookItemDao.getById(id)
    suspend fun saveCustomNotebookItem(item: CustomNotebookItem): Long = customNotebookItemDao.insert(item)
    suspend fun updateCustomNotebookItem(item: CustomNotebookItem) = customNotebookItemDao.update(item)
    suspend fun deleteCustomNotebookItem(item: CustomNotebookItem) = customNotebookItemDao.delete(item)

    fun getAllEbooks(): Flow<List<EbookBook>> = ebookBookDao.getAll()
    fun searchEbooks(keyword: String): Flow<List<EbookBook>> = ebookBookDao.search(keyword)
    suspend fun getEbook(id: Long): EbookBook? = ebookBookDao.getById(id)
    suspend fun saveEbook(book: EbookBook): Long = ebookBookDao.insert(book)
    suspend fun updateEbook(book: EbookBook) = ebookBookDao.update(book)
    suspend fun deleteEbook(book: EbookBook) = ebookBookDao.delete(book)

    fun getEbookChapters(ebookId: Long): Flow<List<EbookChapter>> = ebookChapterDao.getByBook(ebookId)
    suspend fun getEbookChapter(id: Long): EbookChapter? = ebookChapterDao.getById(id)
    suspend fun saveEbookChapter(chapter: EbookChapter): Long = ebookChapterDao.insert(chapter)
    suspend fun saveEbookChapters(chapters: List<EbookChapter>) = ebookChapterDao.insertAll(chapters)
    suspend fun deleteEbookChaptersByBook(ebookId: Long) = ebookChapterDao.deleteByBook(ebookId)

    fun getEbookCommentsByBook(ebookId: Long): Flow<List<EbookComment>> = ebookCommentDao.getByBook(ebookId)
    fun getEbookCommentsByChapter(chapterId: Long): Flow<List<EbookComment>> = ebookCommentDao.getByChapter(chapterId)
    suspend fun countEbookCommentsByChapter(chapterId: Long): Int = ebookCommentDao.countByChapter(chapterId)
    suspend fun saveEbookComment(comment: EbookComment): Long = ebookCommentDao.insert(comment)
    suspend fun updateEbookComment(comment: EbookComment) = ebookCommentDao.update(comment)
    suspend fun deleteEbookComment(comment: EbookComment) = ebookCommentDao.delete(comment)

    suspend fun searchEbookChapters(query: String): List<EbookChapter> {
        val match = buildFtsQuery(query)
        return if (match.isBlank()) emptyList() else ebookChapterFtsDao.search(match)
    }

    suspend fun searchEbookChaptersByBook(ebookId: Long, query: String): List<EbookChapter> {
        val match = buildFtsQuery(query)
        return if (match.isBlank()) emptyList() else ebookChapterFtsDao.searchByBook(ebookId, match)
    }

    fun getEbookNotesByBook(ebookId: Long): Flow<List<EbookNote>> = ebookNoteDao.getByBook(ebookId)
    fun getEbookNotesByChapter(chapterId: Long): Flow<List<EbookNote>> = ebookNoteDao.getByChapter(chapterId)
    suspend fun saveEbookNote(note: EbookNote): Long = ebookNoteDao.insert(note)
    suspend fun updateEbookNote(note: EbookNote) = ebookNoteDao.update(note)
    suspend fun deleteEbookNote(note: EbookNote) = ebookNoteDao.delete(note)

    //region 名医医案
    fun getAllFamousDoctorCases(): Flow<List<FamousDoctorCase>> = famousDoctorCaseDao.getAll()
    fun searchFamousDoctorCases(keyword: String): Flow<List<FamousDoctorCase>> = famousDoctorCaseDao.search(keyword)
    fun getFamousDoctorCasesByDoctor(doctorName: String): Flow<List<FamousDoctorCase>> = famousDoctorCaseDao.getByDoctor(doctorName)
    fun getAllFamousDoctors(): Flow<List<String>> = famousDoctorCaseDao.getAllDoctors()
    suspend fun getFamousDoctorCase(id: Long): FamousDoctorCase? = famousDoctorCaseDao.getById(id)
    suspend fun saveFamousDoctorCase(case: FamousDoctorCase): Long = famousDoctorCaseDao.insert(case)
    suspend fun updateFamousDoctorCase(case: FamousDoctorCase) = famousDoctorCaseDao.update(case)
    suspend fun deleteFamousDoctorCase(case: FamousDoctorCase) = famousDoctorCaseDao.delete(case)
    suspend fun setFamousDoctorCaseMarked(id: Long, marked: Boolean) = famousDoctorCaseDao.setMarked(id, marked)

    suspend fun importFamousFormulaAsPrescriptionNote(case: FamousDoctorCase): Prescription? {
        val medicines = parseMedicineComposition(case.prescriptionComposition)
        if (medicines.isEmpty()) return null
        return Prescription(
            prescriptionId = 0,
            visitId = 0,
            formulaName = case.prescriptionName,
            medicines = JsonUtil.toJson(medicines),
            patentMedicines = "[]",
            totalDoses = 1
        )
    }

    suspend fun importFamousFormulaToLibrary(case: FamousDoctorCase): Long? {
        if (case.prescriptionName.isBlank()) return null
        val existing = formulaDao.search(case.prescriptionName).first().firstOrNull { it.name == case.prescriptionName }
        if (existing != null) return existing.formulaId
        val medicines = parseMedicineComposition(case.prescriptionComposition)
        val formula = Formula(
            name = case.prescriptionName,
            composition = JsonUtil.toJson(medicines),
            efficacy = case.treatment,
            indication = case.symptoms,
            source = case.sourceBook,
            sourceType = "名医医案导入",
            updatedAt = System.currentTimeMillis()
        )
        return formulaDao.insert(formula)
    }

    private fun parseMedicineComposition(composition: String): List<MedicineItem> {
        return composition.split("，", ",", "、", " ").map { it.trim() }.filter { it.isNotBlank() }
            .mapNotNull { part ->
                val regex = Regex("([^0-9\\s]+)([0-9.]+)(.*)")
                val match = regex.find(part.replace(" ", ""))
                if (match != null) {
                    MedicineItem(
                        name = match.groupValues[1].trim(),
                        dosage = match.groupValues[2].toFloatOrNull() ?: 0f,
                        unit = match.groupValues[3].trim().ifBlank { "g" },
                        processing = ""
                    )
                } else {
                    MedicineItem(name = part, dosage = 0f, unit = "g", processing = "")
                }
            }
    }

    fun getAllFavoriteFormulas(): Flow<List<FavoriteFormula>> = favoriteFormulaDao.getAll()
    suspend fun saveFavoriteFormula(formula: FavoriteFormula): Long = favoriteFormulaDao.insert(formula)
    suspend fun updateFavoriteFormula(formula: FavoriteFormula) = favoriteFormulaDao.update(formula)
    suspend fun deleteFavoriteFormula(formula: FavoriteFormula) = favoriteFormulaDao.delete(formula)
    suspend fun getFavoriteFormula(id: Long): FavoriteFormula? = favoriteFormulaDao.getById(id)
    //endregion

    //region 回收站
    fun getRecycleBinItems(type: String): Flow<List<RecycleBinItem>> = recycleBinDao.getByType(type)
    suspend fun getRecycleBinItem(id: Long): RecycleBinItem? = recycleBinDao.getById(id)
    suspend fun saveRecycleBinItem(item: RecycleBinItem): Long = recycleBinDao.insert(item)
    suspend fun deleteRecycleBinItem(item: RecycleBinItem) = recycleBinDao.delete(item)
    suspend fun clearExpiredRecycleBin(thresholdDays: Int = 30) {
        val before = System.currentTimeMillis() - thresholdDays * 24 * 60 * 60 * 1000L
        recycleBinDao.deleteOlderThan(before)
    }

    suspend fun deletePatientToRecycleBin(patient: Patient) {
        val pid = patient.patientId
        val visits = visitDao.getByPatientSync(pid)
        val visitIds = visits.map { it.visitId }
        val cases = medicalCaseDao.getByVisitIdsSync(visitIds)
        val prescriptions = prescriptionDao.getByVisitIdsSync(visitIds)
        val tongueImages = mutableListOf<TongueImage>()
        visits.forEach { tongueImages.addAll(tongueImageDao.getByVisitSync(it.visitId)) }

        saveRecycleBinItem(
            RecycleBinItem(
                type = "patient",
                originalId = pid,
                name = patient.name,
                contentJson = JsonUtil.toJsonGson(
                    PatientRecycleContent(
                        patient = patient,
                        visits = visits,
                        cases = cases,
                        prescriptions = prescriptions,
                        tongueImages = tongueImages
                    )
                )
            )
        )
        tongueImages.forEach { tongueImageDao.delete(it) }
        cases.forEach { medicalCaseDao.delete(it) }
        prescriptions.forEach { prescriptionDao.delete(it) }
        visits.forEach { visitDao.delete(it) }
        patientDao.delete(patient)
    }

    suspend fun deleteVisitToRecycleBin(visit: Visit) {
        val case = medicalCaseDao.getByVisit(visit.visitId)
        val prescription = prescriptionDao.getByVisit(visit.visitId)
        val tongueImages = tongueImageDao.getByVisitSync(visit.visitId)
        saveRecycleBinItem(
            RecycleBinItem(
                type = "visit",
                originalId = visit.visitId,
                name = "就诊 ${DateUtil.formatDateTime(visit.visitDate)}",
                contentJson = JsonUtil.toJsonGson(
                    VisitRecycleContent(
                        visit = visit,
                        case = case,
                        prescription = prescription,
                        tongueImages = tongueImages
                    )
                )
            )
        )
        tongueImages.forEach { tongueImageDao.delete(it) }
        case?.let { medicalCaseDao.delete(it) }
        prescription?.let { prescriptionDao.delete(it) }
        visitDao.delete(visit)
    }

    suspend fun restoreRecycleBinItem(item: RecycleBinItem) {
        when (item.type) {
            "patient" -> {
                val content = JsonUtil.fromJsonGson<PatientRecycleContent>(item.contentJson) ?: return
                patientDao.insert(content.patient)
                content.visits.forEach { visitDao.insert(it) }
                content.prescriptions.forEach { prescriptionDao.insert(it) }
                content.cases.forEach { medicalCaseDao.insert(it) }
                content.tongueImages.forEach { tongueImageDao.insert(it) }
            }
            "visit" -> {
                val content = JsonUtil.fromJsonGson<VisitRecycleContent>(item.contentJson) ?: return
                visitDao.insert(content.visit)
                content.prescription?.let { prescriptionDao.insert(it) }
                content.case?.let { medicalCaseDao.insert(it) }
                content.tongueImages.forEach { tongueImageDao.insert(it) }
            }
            "herb" -> {
                val herb = JsonUtil.fromJsonGson<Herb>(item.contentJson) ?: return
                herbDao.insert(herb)
            }
            "formula" -> {
                val formula = JsonUtil.fromJsonGson<Formula>(item.contentJson) ?: return
                formulaDao.insert(formula)
            }
            "patent" -> {
                val patent = JsonUtil.fromJsonGson<PatentMedicine>(item.contentJson) ?: return
                patentMedicineDao.insert(patent)
            }
            "case" -> {
                val case = JsonUtil.fromJsonGson<MedicalCase>(item.contentJson) ?: return
                medicalCaseDao.insert(case)
            }
            "famous_doctor_case" -> {
                val case = JsonUtil.fromJsonGson<FamousDoctorCase>(item.contentJson) ?: return
                famousDoctorCaseDao.insert(case)
            }
            "tag" -> {
                val tag = JsonUtil.fromJsonGson<Tag>(item.contentJson) ?: return
                tagDao.insert(tag)
            }
        }
        recycleBinDao.delete(item)
    }

    suspend fun deleteHerbToRecycleBin(herb: Herb) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "herb",
                originalId = herb.herbId,
                name = herb.name,
                contentJson = JsonUtil.toJsonGson(herb)
            )
        )
        herbDao.delete(herb)
    }

    suspend fun deleteFormulaToRecycleBin(formula: Formula) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "formula",
                originalId = formula.formulaId,
                name = formula.name,
                contentJson = JsonUtil.toJsonGson(formula)
            )
        )
        formulaDao.delete(formula)
    }

    suspend fun deletePatentMedicineToRecycleBin(pm: PatentMedicine) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "patent",
                originalId = pm.medicineId,
                name = pm.name,
                contentJson = JsonUtil.toJsonGson(pm)
            )
        )
        patentMedicineDao.delete(pm)
    }

    suspend fun deleteCaseToRecycleBin(case: MedicalCase) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "case",
                originalId = case.caseId,
                name = case.title.ifBlank { "未命名医案" },
                contentJson = JsonUtil.toJsonGson(case)
            )
        )
        medicalCaseDao.delete(case)
    }

    suspend fun deleteFamousDoctorCaseToRecycleBin(case: FamousDoctorCase) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "famous_doctor_case",
                originalId = case.caseId,
                name = case.title.ifBlank { "未命名名医医案" },
                contentJson = JsonUtil.toJsonGson(case)
            )
        )
        famousDoctorCaseDao.delete(case)
    }

    suspend fun deleteTagToRecycleBin(tag: Tag) {
        saveRecycleBinItem(
            RecycleBinItem(
                type = "tag",
                originalId = tag.tagId,
                name = tag.name,
                contentJson = JsonUtil.toJsonGson(tag)
            )
        )
        tagDao.delete(tag)
    }
    //endregion

    //region 全局标签中心
    fun getTagsByCategory(category: String): Flow<List<Tag>> = tagDao.getByCategory(category)
    fun getAllTags(): Flow<List<Tag>> = tagDao.getAll()
    suspend fun getTag(id: Long): Tag? = tagDao.getById(id)
    suspend fun findTagByName(category: String, name: String): Tag? = tagDao.findByName(category, name)
    suspend fun saveTag(tag: Tag): Long = tagDao.insert(tag)
    suspend fun saveTags(tags: List<Tag>): List<Long> = tagDao.insertAll(tags)
    suspend fun updateTag(tag: Tag) = tagDao.update(tag)
    suspend fun deleteTag(tag: Tag) = tagDao.delete(tag)
    suspend fun softDeleteTag(id: Long) = tagDao.softDelete(id)

    suspend fun ensureDefaultTags() {
        val defaults = listOf(
            // 主诉
            Tag(name = "月经后期", category = "chief_complaint", sourceType = "预置", sortOrder = 0),
            Tag(name = "不孕", category = "chief_complaint", sourceType = "预置", sortOrder = 1),
            Tag(name = "失眠", category = "chief_complaint", sourceType = "预置", sortOrder = 2),
            Tag(name = "胃脘痛", category = "chief_complaint", sourceType = "预置", sortOrder = 3),
            Tag(name = "头痛", category = "chief_complaint", sourceType = "预置", sortOrder = 4),
            Tag(name = "眩晕", category = "chief_complaint", sourceType = "预置", sortOrder = 5),
            Tag(name = "咳嗽", category = "chief_complaint", sourceType = "预置", sortOrder = 6),
            Tag(name = "便秘", category = "chief_complaint", sourceType = "预置", sortOrder = 7),
            Tag(name = "心悸", category = "chief_complaint", sourceType = "预置", sortOrder = 8),
            Tag(name = "腰痛", category = "chief_complaint", sourceType = "预置", sortOrder = 9),
            // 辨证
            Tag(name = "阴", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 0),
            Tag(name = "阳", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 1),
            Tag(name = "表", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 2),
            Tag(name = "里", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 3),
            Tag(name = "寒", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 4),
            Tag(name = "热", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 5),
            Tag(name = "虚", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 6),
            Tag(name = "实", category = "syndrome", color = "#E8B86D", sourceType = "预置", sortOrder = 7),
            Tag(name = "肝郁", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 8),
            Tag(name = "脾虚", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 9),
            Tag(name = "肾虚", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 10),
            Tag(name = "心虚", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 11),
            Tag(name = "肺虚", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 12),
            Tag(name = "胃热", category = "syndrome", color = "#8FBC8F", sourceType = "预置", sortOrder = 13),
            Tag(name = "气虚", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 14),
            Tag(name = "血虚", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 15),
            Tag(name = "血瘀", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 16),
            Tag(name = "痰湿", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 17),
            Tag(name = "阴虚", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 18),
            Tag(name = "阳虚", category = "syndrome", color = "#87CEEB", sourceType = "预置", sortOrder = 19),
            // 治法
            Tag(name = "发汗解表", category = "treatment", color = "#FFB6C1", sourceType = "预置", sortOrder = 0),
            Tag(name = "涌吐痰涎", category = "treatment", color = "#DDA0DD", sourceType = "预置", sortOrder = 1),
            Tag(name = "泻下攻积", category = "treatment", color = "#F0E68C", sourceType = "预置", sortOrder = 2),
            Tag(name = "和解少阳", category = "treatment", color = "#98FB98", sourceType = "预置", sortOrder = 3),
            Tag(name = "温里散寒", category = "treatment", color = "#FFA07A", sourceType = "预置", sortOrder = 4),
            Tag(name = "清热泻火", category = "treatment", color = "#87CEFA", sourceType = "预置", sortOrder = 5),
            Tag(name = "消食导滞", category = "treatment", color = "#D2B48C", sourceType = "预置", sortOrder = 6),
            Tag(name = "补气养血", category = "treatment", color = "#E6E6FA", sourceType = "预置", sortOrder = 7),
            // 八纲辨证
            Tag(name = "阴", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 0),
            Tag(name = "阳", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 1),
            Tag(name = "表", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 2),
            Tag(name = "里", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 3),
            Tag(name = "寒", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 4),
            Tag(name = "热", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 5),
            Tag(name = "虚", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 6),
            Tag(name = "实", category = "syndrome_bagang", color = "#E8B86D", sourceType = "预置", sortOrder = 7),
            // 五脏六腑辨证
            Tag(name = "肝", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 0),
            Tag(name = "心", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 1),
            Tag(name = "脾", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 2),
            Tag(name = "肺", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 3),
            Tag(name = "肾", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 4),
            Tag(name = "胆", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 5),
            Tag(name = "胃", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 6),
            Tag(name = "小肠", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 7),
            Tag(name = "大肠", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 8),
            Tag(name = "膀胱", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 9),
            Tag(name = "三焦", category = "syndrome_zangfu", color = "#8FBC8F", sourceType = "预置", sortOrder = 10),
            // 伤寒六经辨证
            Tag(name = "太阳", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 0),
            Tag(name = "阳明", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 1),
            Tag(name = "少阳", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 2),
            Tag(name = "太阴", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 3),
            Tag(name = "少阴", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 4),
            Tag(name = "厥阴", category = "syndrome_shanghan", color = "#87CEEB", sourceType = "预置", sortOrder = 5),
            // 三焦辨证
            Tag(name = "上焦", category = "syndrome_sanjiao", color = "#DDA0DD", sourceType = "预置", sortOrder = 0),
            Tag(name = "中焦", category = "syndrome_sanjiao", color = "#DDA0DD", sourceType = "预置", sortOrder = 1),
            Tag(name = "下焦", category = "syndrome_sanjiao", color = "#DDA0DD", sourceType = "预置", sortOrder = 2),
            // 饮片特殊处理
            Tag(name = "捣碎", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 0),
            Tag(name = "先煎", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 1),
            Tag(name = "后下", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 2),
            Tag(name = "包煎", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 3),
            Tag(name = "烊化", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 4),
            Tag(name = "冲服", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 5),
            Tag(name = "另炖", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 6),
            Tag(name = "布包", category = "herb_special", color = "#87CEFA", sourceType = "预置", sortOrder = 7),
            // 女性专区自定义
            Tag(name = "痛经", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 0),
            Tag(name = "月经先期", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 1),
            Tag(name = "月经后期", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 2),
            Tag(name = "月经先后不定期", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 3),
            Tag(name = "闭经", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 4),
            Tag(name = "崩漏", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 5),
            Tag(name = "带下量多", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 6),
            Tag(name = "带下色黄", category = "female_custom", color = "#FFB6C1", sourceType = "预置", sortOrder = 7)
        )
        defaults.forEach { tagDao.insert(it) }
    }
    //endregion

    //region 本草库
    fun getAllHerbalClassics(): Flow<List<HerbalClassic>> = herbalClassicDao.getAll()
    fun searchHerbalClassics(keyword: String): Flow<List<HerbalClassic>> = herbalClassicDao.search(keyword)
    fun getHerbalClassicsByCategory(category: String): Flow<List<HerbalClassic>> = herbalClassicDao.getByCategory(category)
    suspend fun getHerbalClassic(id: Long): HerbalClassic? = herbalClassicDao.getById(id)
    suspend fun getHerbalClassicByName(name: String): HerbalClassic? = herbalClassicDao.getByName(name)
    suspend fun saveHerbalClassic(classic: HerbalClassic): Long = herbalClassicDao.insert(classic)
    suspend fun updateHerbalClassic(classic: HerbalClassic) = herbalClassicDao.update(classic)
    suspend fun deleteHerbalClassic(classic: HerbalClassic) = herbalClassicDao.delete(classic)
    suspend fun softDeleteHerbalClassic(id: Long) = herbalClassicDao.softDelete(id)
    suspend fun setHerbalClassicMarked(id: Long, marked: Boolean) = herbalClassicDao.setMarked(id, marked)
    //endregion

    //region 中药库
    fun getAllDrugs(): Flow<List<Drug>> = drugDao.getAll()
    fun searchDrugs(keyword: String): Flow<List<Drug>> = drugDao.search(keyword)
    fun getDrugsByCategory(category: String): Flow<List<Drug>> = drugDao.getByCategory(category)
    fun getDrugsByProperty(property: String): Flow<List<Drug>> = drugDao.getByProperty(property)
    suspend fun getDrug(id: Long): Drug? = drugDao.getById(id)
    suspend fun getDrugByName(name: String): Drug? = drugDao.getByName(name)
    suspend fun saveDrug(drug: Drug): Long = drugDao.insert(drug)
    suspend fun saveDrugs(drugs: List<Drug>): List<Long> = drugDao.insertAll(drugs)
    suspend fun updateDrug(drug: Drug) = drugDao.update(drug)
    suspend fun deleteDrug(drug: Drug) = drugDao.delete(drug)
    suspend fun softDeleteDrug(id: Long) = drugDao.softDelete(id)
    suspend fun setDrugMarked(id: Long, marked: Boolean) = drugDao.setMarked(id, marked)
    suspend fun linkDrugToClassic(drugId: Long, classicId: Long?) = drugDao.linkToClassic(drugId, classicId)
    //endregion

    //region 中成药库
    fun getAllProprietaryDrugs(): Flow<List<ProprietaryDrug>> = proprietaryDrugDao.getAll()
    fun searchProprietaryDrugs(keyword: String): Flow<List<ProprietaryDrug>> = proprietaryDrugDao.search(keyword)
    fun getProprietaryDrugsByCategory(category: String): Flow<List<ProprietaryDrug>> = proprietaryDrugDao.getByCategory(category)
    suspend fun getProprietaryDrug(id: Long): ProprietaryDrug? = proprietaryDrugDao.getById(id)
    suspend fun saveProprietaryDrug(drug: ProprietaryDrug): Long = proprietaryDrugDao.insert(drug)
    suspend fun updateProprietaryDrug(drug: ProprietaryDrug) = proprietaryDrugDao.update(drug)
    suspend fun deleteProprietaryDrug(drug: ProprietaryDrug) = proprietaryDrugDao.delete(drug)
    suspend fun softDeleteProprietaryDrug(id: Long) = proprietaryDrugDao.softDelete(id)
    suspend fun setProprietaryDrugMarked(id: Long, marked: Boolean) = proprietaryDrugDao.setMarked(id, marked)
    //endregion

    //region 典籍库
    fun getAllBooksV2(): Flow<List<Book>> = bookDao.getAll()
    fun searchBooksV2(keyword: String): Flow<List<Book>> = bookDao.search(keyword)
    suspend fun getBookV2(id: Long): Book? = bookDao.getById(id)
    suspend fun saveBookV2(book: Book): Long = bookDao.insert(book)
    suspend fun updateBookV2(book: Book) = bookDao.update(book)
    suspend fun deleteBookV2(book: Book) = bookDao.delete(book)
    suspend fun softDeleteBookV2(id: Long) = bookDao.softDelete(id)
    //endregion

    private fun buildFtsQuery(input: String): String {
        return input.split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { "\"${it.replace("\"", "")}\"" }
    }

    suspend fun getStatistics(): Triple<Int, Int, Int> {
        return Triple(patientDao.count(), visitDao.count(), medicalCaseDao.count())
    }

    suspend fun exportAllData(): Uri? = withContext(Dispatchers.IO) {
        val exportDir = File(ctx.getExternalFilesDir(null), "Export").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
        val zipFile = File(exportDir, "中医医案录备份_$timeStamp.zip")
        val dbFile = ctx.getDatabasePath("casebook_database.db")
        val imageDir = File(ctx.filesDir, "tongue_images")

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            if (dbFile.exists()) {
                zos.putNextEntry(ZipEntry("casebook_database.db"))
                FileInputStream(dbFile).use { it.copyTo(zos) }
                zos.closeEntry()
            }
            if (imageDir.exists()) {
                imageDir.listFiles()?.forEach { file ->
                    zos.putNextEntry(ZipEntry("tongue_images/${file.name}"))
                    FileInputStream(file).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", zipFile)
    }

    private fun buildCaseText(case: MedicalCase): String {
        val sections = JsonUtil.fromJsonList<CaseSection>(case.sections)
        return buildString {
            appendLine("# ${case.title.ifBlank { "未命名医案" }}")
            appendLine()
            sections.forEach { section ->
                appendLine("## ${section.name}")
                appendLine(section.content)
                section.annotations.forEach { annotation ->
                    appendLine("> 批注：${annotation.text}")
                }
                appendLine()
            }
        }
    }

    suspend fun exportCaseAsMarkdown(case: MedicalCase, patientName: String = ""): Uri? = withContext(Dispatchers.IO) {
        val exportDir = File(ctx.getExternalFilesDir(null), "Export").apply { mkdirs() }
        val safeName = (case.title.ifBlank { "未命名医案" }).replace(Regex("[\\\\/:*?\"<>|]"), "_")
        val file = File(exportDir, "${safeName}_${DateUtil.formatDate(case.updatedAt)}.md")
        file.writeText(buildString {
            appendLine("# ${case.title.ifBlank { "未命名医案" }}")
            if (patientName.isNotBlank()) appendLine("- 患者：$patientName")
            appendLine("- 更新时间：${DateUtil.formatDateTime(case.updatedAt)}")
            appendLine()
            append(buildCaseText(case).substringAfter("# ${case.title.ifBlank { "未命名医案" }}\n\n"))
        })
        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    }

    suspend fun exportCaseAsText(case: MedicalCase, patientName: String = ""): Uri? = withContext(Dispatchers.IO) {
        val exportDir = File(ctx.getExternalFilesDir(null), "Export").apply { mkdirs() }
        val safeName = (case.title.ifBlank { "未命名医案" }).replace(Regex("[\\\\/:*?\"<>|]"), "_")
        val file = File(exportDir, "${safeName}_${DateUtil.formatDate(case.updatedAt)}.txt")
        file.writeText(buildString {
            appendLine(case.title.ifBlank { "未命名医案" })
            if (patientName.isNotBlank()) appendLine("患者：$patientName")
            appendLine("更新时间：${DateUtil.formatDateTime(case.updatedAt)}")
            appendLine()
            appendLine(buildCaseText(case))
        })
        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    }

    suspend fun exportCaseAsDocx(case: MedicalCase, patientName: String = ""): Uri? = withContext(Dispatchers.IO) {
        DocxExporter.exportCase(ctx, case, patientName)
    }

    suspend fun exportPrescriptionCsv(): Uri? = withContext(Dispatchers.IO) {
        val exportDir = File(ctx.getExternalFilesDir(null), "Export").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date())
        val file = File(exportDir, "处方统计_$timeStamp.csv")
        file.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write("\uFEFF")
            writer.writeLine("患者名,日期,病名,证型,治法,中药饮片,饮片剂量,中成药,剂数,疗效")
            val visits = visitDao.getAll()
            visits.forEach { visit ->
                val patient = patientDao.getById(visit.patientId) ?: return@forEach
                val prescription = visit.prescriptionId?.let { prescriptionDao.getById(it) }
                val medicines = prescription?.let { JsonUtil.fromJsonList<MedicineItem>(it.medicines) } ?: emptyList()
                val patentMedicines = prescription?.let { JsonUtil.fromJsonList<PrescriptionPatentItem>(it.patentMedicines) } ?: emptyList()
                val medicineNames = medicines.joinToString("、") { it.name }
                val medicineDosages = medicines.joinToString("、") { "${it.dosage}${it.unit}" }
                val patentNames = patentMedicines.joinToString("、") { it.name }
                val tags = visit.tags.split(",").map { it.trim() }
                val disease = tags.firstOrNull { it.isNotBlank() } ?: ""
                writer.writeLine(
                    buildString {
                        appendCsv(patient.name)
                        append(",")
                        appendCsv(DateUtil.formatDate(visit.visitDate))
                        append(",")
                        appendCsv(disease)
                        append(",")
                        appendCsv(visit.syndromeDifferentiation)
                        append(",")
                        appendCsv(visit.treatmentPrinciple)
                        append(",")
                        appendCsv(medicineNames)
                        append(",")
                        appendCsv(medicineDosages)
                        append(",")
                        appendCsv(patentNames)
                        append(",")
                        appendCsv(prescription?.totalDoses?.toString() ?: "")
                        append(",")
                        appendCsv(visit.efficacyEvaluation)
                    }
                )
            }
        }
        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    }

    private fun StringBuilder.appendCsv(value: String) {
        val escaped = value.replace("\"", "\"\"")
        if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\"")) {
            append("\"").append(escaped).append("\"")
        } else {
            append(escaped)
        }
    }

    private fun java.io.Writer.writeLine(line: String) {
        write(line)
        write("\n")
    }

    suspend fun getDatabasePath(): String = ctx.getDatabasePath("casebook_database.db").absolutePath
}

// Gson serializable content wrappers for recycle bin
data class PatientRecycleContent(
    val patient: Patient,
    val visits: List<Visit>,
    val cases: List<MedicalCase>,
    val prescriptions: List<Prescription>,
    val tongueImages: List<TongueImage>
)

data class VisitRecycleContent(
    val visit: Visit,
    val case: MedicalCase?,
    val prescription: Prescription?,
    val tongueImages: List<TongueImage>
)
