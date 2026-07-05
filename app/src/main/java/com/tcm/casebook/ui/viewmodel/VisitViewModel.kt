package com.tcm.casebook.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.casebook.CaseBookApplication
import com.tcm.casebook.data.entity.*
import com.tcm.casebook.data.model.*
import com.tcm.casebook.data.repository.AppRepository
import com.tcm.casebook.util.ContraindicationUtil
import com.tcm.casebook.util.JsonUtil
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class VisitViewModel(application: Application) : AndroidViewModel(application) {
    private val repo: AppRepository = (application as CaseBookApplication).repository
    private val ctx = application.applicationContext

    private val _patient = MutableStateFlow<Patient?>(null)
    val patient: StateFlow<Patient?> = _patient.asStateFlow()

    private val _previousVisit = MutableStateFlow<Visit?>(null)
    val previousVisit: StateFlow<Visit?> = _previousVisit.asStateFlow()

    private val _visitId = MutableStateFlow(0L)
    val visitId: StateFlow<Long> = _visitId.asStateFlow()

    private val _visitType = MutableStateFlow("初诊")
    val visitType: StateFlow<String> = _visitType.asStateFlow()

    private val _templateId = MutableStateFlow(0L)
    val templateId: StateFlow<Long> = _templateId.asStateFlow()

    var visitDate = MutableStateFlow(System.currentTimeMillis())

    // Step 1
    var chiefComplaint = MutableStateFlow("")
    var presentIllness = MutableStateFlow("")
    var patientSymptoms = MutableStateFlow("")

    // Step 2
    var inspection = MutableStateFlow(InspectionData())
    var auscultationOlfaction = MutableStateFlow("")

    // Step 3
    var inquiry = MutableStateFlow(InquiryData())

    fun updateInquiry(update: (InquiryData) -> InquiryData) {
        inquiry.value = update(inquiry.value)
    }

    // Step 4
    var palpation = MutableStateFlow(PalpationData())

    // Step 5
    var syndromeDifferentiation = MutableStateFlow("")
    var treatmentPrinciple = MutableStateFlow("")
    var syndromeBasis = MutableStateFlow("")
    var doctorAdvice = MutableStateFlow(DoctorAdvice())
    var formulaName = MutableStateFlow("")
    var efficacyEvaluation = MutableStateFlow("")
    var tags = MutableStateFlow("")

    private val _medicines = MutableStateFlow<List<MedicineItem>>(emptyList())
    val medicines: StateFlow<List<MedicineItem>> = _medicines.asStateFlow()

    private val _patentMedicines = MutableStateFlow<List<PrescriptionPatentItem>>(emptyList())
    val patentMedicines: StateFlow<List<PrescriptionPatentItem>> = _patentMedicines.asStateFlow()

    private val _warnings = MutableStateFlow<Map<String, String>>(emptyMap())
    val warnings: StateFlow<Map<String, String>> = _warnings.asStateFlow()

    private val _tongueImages = MutableStateFlow<List<TongueImage>>(emptyList())
    val tongueImages: StateFlow<List<TongueImage>> = _tongueImages.asStateFlow()

    private val _previousTongueImages = MutableStateFlow<List<TongueImage>>(emptyList())
    val previousTongueImages: StateFlow<List<TongueImage>> = _previousTongueImages.asStateFlow()

    private val _previousPrescription = MutableStateFlow<Prescription?>(null)
    val previousPrescription: StateFlow<Prescription?> = _previousPrescription.asStateFlow()

    private val _pendingTongueImages = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val pendingTongueImages: StateFlow<List<Pair<String, String>>> = _pendingTongueImages.asStateFlow()

    private val _customGroupValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val customGroupValues: StateFlow<Map<String, String>> = _customGroupValues.asStateFlow()

    fun initPatient(patientId: Long, existingVisitId: Long, selectedTemplateId: Long = 0L, followUp: Boolean = false) {
        viewModelScope.launch {
            if (existingVisitId > 0) {
                val visit = repo.getVisit(existingVisitId)
                visit?.let {
                    _patient.value = repo.getPatient(it.patientId)
                    _templateId.value = selectedTemplateId
                    // 复诊：加载上次就诊用于顶部对比
                    if (it.visitType == "复诊") {
                        _previousVisit.value = it.previousVisitId?.let { pid -> repo.getVisit(pid) }
                    }
                    loadVisit(it)
                }
            } else {
                _patient.value = repo.getPatient(patientId)
                _templateId.value = selectedTemplateId
                // 复诊：带入上次记录
                val lastVisit = repo.getVisitsByPatient(patientId).firstOrNull()?.firstOrNull()
                if (followUp && lastVisit != null) {
                    _previousVisit.value = lastVisit
                    _visitType.value = "复诊"
                    loadVisit(lastVisit, copyForFollowUp = true)
                } else if (lastVisit != null) {
                    _previousVisit.value = lastVisit
                }
            }
        }
    }

    private suspend fun loadVisit(visit: Visit, copyForFollowUp: Boolean = false) {
        _visitId.value = if (copyForFollowUp) 0L else visit.visitId
        _visitType.value = if (copyForFollowUp) "复诊" else visit.visitType
        visitDate.value = visit.visitDate
        chiefComplaint.value = visit.chiefComplaint
        presentIllness.value = visit.presentIllness
        patientSymptoms.value = visit.patientSymptoms
        inspection.value = JsonUtil.fromJson(visit.inspection, InspectionData())
        auscultationOlfaction.value = visit.auscultationOlfaction
        inquiry.value = JsonUtil.fromJson(visit.inquiry, InquiryData())
        palpation.value = JsonUtil.fromJson(visit.palpation, PalpationData())
        syndromeDifferentiation.value = visit.syndromeDifferentiation
        treatmentPrinciple.value = visit.treatmentPrinciple
        syndromeBasis.value = visit.syndromeBasis
        doctorAdvice.value = JsonUtil.fromJson(visit.doctorAdvice, DoctorAdvice())
        efficacyEvaluation.value = visit.efficacyEvaluation
        tags.value = visit.tags
        repo.getPrescriptionByVisit(visit.visitId)?.let { p ->
            formulaName.value = p.formulaName
            _medicines.value = JsonUtil.fromJsonList<MedicineItem>(p.medicines)
            _patentMedicines.value = JsonUtil.fromJsonList<PrescriptionPatentItem>(p.patentMedicines)
            doctorAdvice.value = doctorAdvice.value.copy(
                doses = p.totalDoses,
                decoctionMethod = p.decoctionMethod
            )
        }
        _tongueImages.value = if (visit.visitId > 0) repo.getTongueImagesByVisit(visit.visitId).first() else emptyList()
        _pendingTongueImages.value = emptyList()
        _customGroupValues.value = if (visit.visitId > 0) {
            repo.getVisitCustomValues(visit.visitId).associate { it.moduleId to it.value }
        } else emptyMap()

        // 加载上一次就诊的舌象与处方，用于复诊对比
        _previousVisit.value?.let { prev ->
            _previousTongueImages.value = repo.getTongueImagesByVisit(prev.visitId).first()
            _previousPrescription.value = repo.getPrescriptionByVisit(prev.visitId)
        } ?: run {
            _previousTongueImages.value = emptyList()
            _previousPrescription.value = null
        }

        recheckWarnings()
    }

    fun addMedicine(medicine: MedicineItem) {
        _medicines.value += medicine
        recheckWarnings()
    }

    fun addMedicines(items: List<MedicineItem>) {
        _medicines.value = _medicines.value + items
        recheckWarnings()
    }

    fun addMedicineAt(index: Int, medicine: MedicineItem) {
        _medicines.value = _medicines.value.toMutableList().apply { add(index, medicine) }
        recheckWarnings()
    }

    fun updateMedicine(index: Int, updated: MedicineItem) {
        _medicines.value = _medicines.value.toMutableList().apply { set(index, updated) }
        recheckWarnings()
    }

    fun removeMedicine(index: Int) {
        _medicines.value = _medicines.value.toMutableList().apply { removeAt(index) }
        recheckWarnings()
    }

    fun reorderMedicines(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        _medicines.value = _medicines.value.toMutableList().apply {
            val item = removeAt(fromIndex)
            add(toIndex, item)
        }
        recheckWarnings()
    }

    fun addPatentMedicine(item: PrescriptionPatentItem) {
        _patentMedicines.value += item
    }

    fun updatePatentMedicine(index: Int, updated: PrescriptionPatentItem) {
        _patentMedicines.value = _patentMedicines.value.toMutableList().apply { set(index, updated) }
    }

    fun removePatentMedicine(index: Int) {
        _patentMedicines.value = _patentMedicines.value.toMutableList().apply { removeAt(index) }
    }

    fun recheckWarnings() {
        viewModelScope.launch {
            val map = mutableMapOf<String, String>()
            val isPregnancy = _patient.value?.let { p ->
                val female = JsonUtil.fromJson(p.femaleProfile, FemaleProfile())
                female.pregnancies.isNotBlank() && (female.pregnancies.toIntOrNull() ?: 0) > 0
            } ?: false

            _medicines.value.forEachIndexed { index, med ->
                val herb = repo.getHerbByName(med.name)
                val result = ContraindicationUtil.checkMedicine(med, _medicines.value, herb, isPregnancy)
                if (result.hasWarning) {
                    map["$index"] = result.message
                }
            }
            _warnings.value = map
        }
    }

    fun saveVisit(onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val p = _patient.value ?: return@launch
            val visit = Visit(
                visitId = _visitId.value,
                patientId = p.patientId,
                visitType = _visitType.value,
                visitDate = visitDate.value,
                chiefComplaint = chiefComplaint.value,
                presentIllness = presentIllness.value,
                patientSymptoms = patientSymptoms.value,
                inspection = JsonUtil.toJson(inspection.value),
                auscultationOlfaction = auscultationOlfaction.value,
                inquiry = JsonUtil.toJson(inquiry.value),
                palpation = JsonUtil.toJson(palpation.value),
                syndromeDifferentiation = syndromeDifferentiation.value,
                treatmentPrinciple = treatmentPrinciple.value,
                syndromeBasis = syndromeBasis.value,
                doctorAdvice = JsonUtil.toJson(doctorAdvice.value),
                efficacyEvaluation = efficacyEvaluation.value,
                tags = tags.value,
                previousVisitId = _previousVisit.value?.visitId,
                isUpgradedToCase = false
            )
            val savedVisitId = repo.saveVisit(visit)
            val prescription = Prescription(
                prescriptionId = if (_visitId.value > 0) {
                    repo.getPrescriptionByVisit(_visitId.value)?.prescriptionId ?: 0
                } else 0,
                visitId = savedVisitId,
                formulaName = formulaName.value,
                medicines = JsonUtil.toJson(_medicines.value),
                patentMedicines = JsonUtil.toJson(_patentMedicines.value),
                totalDoses = doctorAdvice.value.doses,
                decoctionMethod = doctorAdvice.value.decoctionMethod
            )
            repo.savePrescription(prescription)

            // 保存本次拍摄的舌象图片
            val patientId = p.patientId
            _pendingTongueImages.value.forEach { (path, type) ->
                repo.saveTongueImage(
                    TongueImage(
                        visitId = savedVisitId,
                        patientId = patientId,
                        filePath = path,
                        thumbnailPath = path,
                        photoType = type,
                        notes = JsonUtil.toJson(mapOf("type" to type))
                    )
                )
            }
            _pendingTongueImages.value = emptyList()
            _tongueImages.value = repo.getTongueImagesByVisit(savedVisitId).first()

            // 保存自定义分组值
            repo.saveVisitCustomValues(savedVisitId, _customGroupValues.value)

            onDone(savedVisitId)
        }
    }

    /**
     * 为指定患者创建一次复诊就诊记录，并返回新就诊 ID。
     * 若存在最近一次就诊，则自动复制其主诉、症候、四诊、辨证、处方等数据。
     */
    suspend fun createRevisit(patientId: Long, date: Long): Long {
        val lastVisit = repo.getVisitsByPatient(patientId).first().firstOrNull()
        return if (lastVisit != null) {
            val newVisit = lastVisit.copy(
                visitId = 0,
                visitType = "复诊",
                visitDate = date,
                previousVisitId = lastVisit.visitId,
                createdAt = System.currentTimeMillis(),
                isUpgradedToCase = false,
                prescriptionId = 0
            )
            val newId = repo.saveVisit(newVisit)
            repo.getPrescriptionByVisit(lastVisit.visitId)?.let { prev ->
                repo.savePrescription(prev.copy(prescriptionId = 0, visitId = newId))
            }
            newId
        } else {
            val visit = Visit(
                patientId = patientId,
                visitType = "复诊",
                visitDate = date,
                createdAt = System.currentTimeMillis()
            )
            repo.saveVisit(visit)
        }
    }

    /**
     * 从相册选择一张图片复制到应用目录，并作为附加图片加入待保存列表。
     */
    fun addExtraImage(uri: Uri): String? {
        return try {
            val dir = File(ctx.filesDir, "tongue_images").apply { mkdirs() }
            val file = File(dir, "extra_${System.currentTimeMillis()}.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input: InputStream ->
                FileOutputStream(file).use { out ->
                    input.copyTo(out)
                }
            }
            _pendingTongueImages.value += file.absolutePath to "extra"
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun captureTongueImage(bitmap: Bitmap, type: String): String? {
        val path = saveTongueImage(bitmap) ?: return null
        _pendingTongueImages.value += path to type
        return path
    }

    fun removePendingTongueImage(path: String) {
        _pendingTongueImages.value = _pendingTongueImages.value.filter { it.first != path }
        File(path).delete()
    }

    fun saveTongueImage(bitmap: Bitmap, _marks: List<TongueMark> = emptyList()): String? {
        val dir = File(ctx.filesDir, "tongue_images").apply { mkdirs() }
        val file = File(dir, "tongue_${System.currentTimeMillis()}.jpg")
        return try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun bmiLabel(): String {
        val hCm = inquiry.value.height.toFloatOrNull() ?: return ""
        val w = inquiry.value.weight.toFloatOrNull() ?: return ""
        val h = hCm / 100f
        if (h <= 0) return ""
        val bmi = w / (h * h)
        return when {
            bmi < 18.5 -> "瘦"
            bmi < 24 -> "标准"
            else -> "胖"
        }
    }

    fun updateCustomGroupValue(moduleId: String, value: String) {
        _customGroupValues.value = _customGroupValues.value.toMutableMap().apply { put(moduleId, value) }
    }

    suspend fun getAnnotationsForImage(imageId: Long): List<TonguePhotoAnnotation> {
        return repo.getTonguePhotoAnnotationsByImageSync(imageId)
    }

    suspend fun saveAnnotationsForImage(imageId: Long, annotations: List<TonguePhotoAnnotation>) {
        repo.deleteTonguePhotoAnnotationsByImage(imageId)
        repo.saveTonguePhotoAnnotations(annotations.map { it.copy(imageId = imageId) })
    }

    suspend fun addTongueImage(visitId: Long, path: String, marks: List<TongueMark>) {
        repo.saveTongueImage(
            TongueImage(
                visitId = visitId,
                filePath = path,
                thumbnailPath = path,
                notes = JsonUtil.toJson(marks)
            )
        )
    }
}
