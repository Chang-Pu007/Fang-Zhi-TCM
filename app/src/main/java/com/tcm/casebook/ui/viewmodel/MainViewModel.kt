@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.tcm.casebook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tcm.casebook.CaseBookApplication
import com.tcm.casebook.data.entity.*
import com.tcm.casebook.data.model.*
import com.tcm.casebook.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repo: AppRepository = (application as CaseBookApplication).repository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val patients: StateFlow<List<Patient>> = _searchQuery
        .flatMapLatest { if (it.isBlank()) repo.getAllPatients() else repo.searchPatients(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentVisits: StateFlow<List<Visit>> = repo.getRecentVisits(20)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCases: StateFlow<List<MedicalCase>> = repo.getAllCases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTemplates: StateFlow<List<MedicalCaseTemplate>> = repo.getAllTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVisitTemplates: StateFlow<List<VisitTemplate>> = repo.getAllVisitTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomGroups: StateFlow<List<CustomGroup>> = repo.getAllCustomGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHerbs: StateFlow<List<Herb>> = repo.getAllHerbs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFormulas: StateFlow<List<Formula>> = repo.getAllFormulas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuotes: StateFlow<List<ClassicQuote>> = repo.getAllQuotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPatentMedicines: StateFlow<List<PatentMedicine>> = repo.getAllPatentMedicines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBooks: StateFlow<List<MedicalBook>> = repo.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHerbalClassics: StateFlow<List<HerbalClassic>> = repo.getAllHerbalClassics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDrugs: StateFlow<List<Drug>> = repo.getAllDrugs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProprietaryDrugs: StateFlow<List<ProprietaryDrug>> = repo.getAllProprietaryDrugs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBooksV2: StateFlow<List<Book>> = repo.getAllBooksV2()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMeridians: StateFlow<List<Meridian>> = repo.meridianDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAcupoints: StateFlow<List<Acupoint>> = repo.acupointDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNormativePhrases: StateFlow<List<NormativePhrase>> = repo.getAllNormativePhrases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allKnowledgeModules: StateFlow<List<KnowledgeModule>> = repo.getAllKnowledgeModules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFamousDoctorCases: StateFlow<List<FamousDoctorCase>> = repo.getAllFamousDoctorCases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val famousDoctorDoctors: StateFlow<List<String>> = repo.getAllFamousDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFavoriteFormulas: StateFlow<List<FavoriteFormula>> = repo.getAllFavoriteFormulas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patientFieldConfigs: StateFlow<List<PatientFieldConfig>> = repo.getPatientFieldConfigs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTags: StateFlow<List<Tag>> = repo.getAllTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _ebookSearchQuery = MutableStateFlow("")
    val ebookSearchQuery: StateFlow<String> = _ebookSearchQuery.asStateFlow()

    val allEbooks: StateFlow<List<EbookBook>> = _ebookSearchQuery
        .flatMapLatest { if (it.isBlank()) repo.getAllEbooks() else repo.searchEbooks(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statistics = MutableStateFlow(Triple(0, 0, 0))
    val statistics: StateFlow<Triple<Int, Int, Int>> = _statistics.asStateFlow()

    init {
        loadStatistics()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setEbookSearchQuery(query: String) {
        _ebookSearchQuery.value = query
    }

    fun saveEbook(book: EbookBook, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.saveEbook(book)
            onDone(id)
        }
    }

    fun deleteEbook(book: EbookBook) {
        viewModelScope.launch { repo.deleteEbook(book) }
    }

    fun saveEbookComment(comment: EbookComment) {
        viewModelScope.launch { repo.saveEbookComment(comment) }
    }

    fun deleteEbookComment(comment: EbookComment) {
        viewModelScope.launch { repo.deleteEbookComment(comment) }
    }

    fun loadStatistics() {
        viewModelScope.launch {
            _statistics.value = repo.getStatistics()
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch { repo.deletePatient(patient) }
    }

    fun togglePatientMark(patient: Patient) {
        viewModelScope.launch { repo.setPatientMarked(patient.patientId, !patient.marked) }
    }

    fun deletePatientToRecycleBin(patient: Patient, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.deletePatientToRecycleBin(patient)
            loadStatistics()
            onDone()
        }
    }

    fun deleteVisit(visit: Visit) {
        viewModelScope.launch { repo.deleteVisit(visit) }
    }

    fun deleteVisitToRecycleBin(visit: Visit, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.deleteVisitToRecycleBin(visit)
            loadStatistics()
            onDone()
        }
    }

    fun restoreRecycleBinItem(item: RecycleBinItem, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.restoreRecycleBinItem(item)
            loadStatistics()
            onDone()
        }
    }

    fun permanentlyDeleteRecycleBinItem(item: RecycleBinItem) {
        viewModelScope.launch { repo.deleteRecycleBinItem(item) }
    }

    fun toggleHerbMark(herb: Herb) {
        viewModelScope.launch { repo.setHerbMarked(herb.herbId, !herb.isMarked) }
    }

    fun toggleFormulaMark(formula: Formula) {
        viewModelScope.launch { repo.setFormulaMarked(formula.formulaId, !formula.isMarked) }
    }

    fun togglePatentMedicineMark(pm: PatentMedicine) {
        viewModelScope.launch { repo.setPatentMedicineMarked(pm.medicineId, !pm.isMarked) }
    }

    fun deleteHerbToRecycleBin(herb: Herb) {
        viewModelScope.launch { repo.deleteHerbToRecycleBin(herb) }
    }

    fun deleteFormulaToRecycleBin(formula: Formula) {
        viewModelScope.launch { repo.deleteFormulaToRecycleBin(formula) }
    }

    fun deletePatentMedicineToRecycleBin(pm: PatentMedicine) {
        viewModelScope.launch { repo.deletePatentMedicineToRecycleBin(pm) }
    }

    fun clearExpiredRecycleBin() {
        viewModelScope.launch { repo.clearExpiredRecycleBin() }
    }

    //region 患者草稿
    fun getLatestPatientDraft(onResult: (PatientDraft?) -> Unit) {
        viewModelScope.launch { onResult(repo.getLatestPatientDraft()) }
    }

    fun getRecentPatientDraft(since: Long, onResult: (PatientDraft?) -> Unit) {
        viewModelScope.launch { onResult(repo.getRecentPatientDraft(since)) }
    }

    fun savePatientDraft(draft: PatientDraft, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.savePatientDraft(draft)
            onDone()
        }
    }

    fun clearExpiredPatientDrafts() {
        viewModelScope.launch { repo.clearExpiredPatientDrafts() }
    }

    fun clearAllPatientDrafts() {
        viewModelScope.launch { repo.clearAllPatientDrafts() }
    }
    //endregion

    //region 患者档案字段配置
    fun savePatientFieldConfig(config: PatientFieldConfig, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.savePatientFieldConfig(config)
            onDone()
        }
    }

    fun updatePatientFieldConfig(config: PatientFieldConfig) {
        viewModelScope.launch { repo.updatePatientFieldConfig(config) }
    }

    fun deletePatientFieldConfig(config: PatientFieldConfig) {
        viewModelScope.launch { repo.deletePatientFieldConfig(config) }
    }

    fun resetPatientFieldConfigs() {
        viewModelScope.launch { repo.resetPatientFieldConfigs() }
    }
    //endregion

    //region 女性专项病史
    fun getPatientFemaleHistory(patientId: Long, onResult: (PatientFemaleHistory?) -> Unit) {
        viewModelScope.launch { onResult(repo.getPatientFemaleHistory(patientId)) }
    }

    fun savePatientFemaleHistory(history: PatientFemaleHistory, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.savePatientFemaleHistory(history)
            onDone()
        }
    }
    //endregion

    //region 患者自定义字段值
    fun getPatientCustomValues(patientId: Long, onResult: (Map<String, String>) -> Unit) {
        viewModelScope.launch {
            onResult(repo.getPatientCustomValues(patientId).associate { it.fieldName to it.value })
        }
    }

    fun savePatientCustomValues(patientId: Long, values: Map<String, String>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.savePatientCustomValues(patientId, values)
            onDone()
        }
    }
    //endregion

    fun deleteCase(medicalCase: MedicalCase) {
        viewModelScope.launch { repo.deleteCase(medicalCase) }
    }

    fun deleteCaseToRecycleBin(medicalCase: MedicalCase) {
        viewModelScope.launch { repo.deleteCaseToRecycleBin(medicalCase) }
    }

    fun deleteTagToRecycleBin(tag: Tag) {
        viewModelScope.launch { repo.deleteTagToRecycleBin(tag) }
    }

    fun toggleCaseMark(medicalCase: MedicalCase) {
        viewModelScope.launch { repo.setCaseMarked(medicalCase.caseId, !medicalCase.isMarked) }
    }

    fun saveCase(medicalCase: MedicalCase, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveCase(medicalCase)
            onDone()
        }
    }

    fun updateCase(medicalCase: MedicalCase, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.updateCase(medicalCase)
            onDone()
        }
    }

    fun savePatient(patient: Patient, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.savePatient(patient)
            onDone()
        }
    }

    //region 就诊模板
    fun saveVisitTemplate(template: VisitTemplate, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveVisitTemplate(template)
            onDone()
        }
    }

    fun updateVisitTemplate(template: VisitTemplate) {
        viewModelScope.launch { repo.updateVisitTemplate(template) }
    }

    fun deleteVisitTemplate(template: VisitTemplate) {
        viewModelScope.launch {
            if (template.sourceType == "预置") {
                repo.softDeleteVisitTemplate(template.templateId)
            } else {
                repo.deleteVisitTemplate(template)
            }
        }
    }

    fun setDefaultVisitTemplate(id: Long) {
        viewModelScope.launch { repo.setDefaultVisitTemplate(id) }
    }
    //endregion

    //region 自定义分组
    fun saveCustomGroup(group: CustomGroup, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveCustomGroup(group)
            onDone()
        }
    }

    fun updateCustomGroup(group: CustomGroup) {
        viewModelScope.launch { repo.updateCustomGroup(group) }
    }

    fun deleteCustomGroup(group: CustomGroup) {
        viewModelScope.launch { repo.deleteCustomGroup(group) }
    }
    //endregion

    //region 全局标签中心
    fun saveTag(tag: Tag, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveTag(tag)
            onDone()
        }
    }

    fun updateTag(tag: Tag) {
        viewModelScope.launch { repo.updateTag(tag) }
    }

    fun deleteTag(tag: Tag) {
        viewModelScope.launch {
            if (tag.sourceType == "预置") {
                repo.softDeleteTag(tag.tagId)
            } else {
                repo.deleteTag(tag)
            }
        }
    }
    //endregion

    fun saveFamousDoctorCase(case: FamousDoctorCase, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveFamousDoctorCase(case)
            onDone()
        }
    }

    fun updateFamousDoctorCase(case: FamousDoctorCase) {
        viewModelScope.launch { repo.updateFamousDoctorCase(case) }
    }

    fun deleteFamousDoctorCase(case: FamousDoctorCase) {
        viewModelScope.launch { repo.deleteFamousDoctorCase(case) }
    }

    fun deleteFamousDoctorCaseToRecycleBin(case: FamousDoctorCase) {
        viewModelScope.launch { repo.deleteFamousDoctorCaseToRecycleBin(case) }
    }

    fun toggleFamousDoctorCaseMark(case: FamousDoctorCase) {
        viewModelScope.launch { repo.setFamousDoctorCaseMarked(case.caseId, !case.isMarked) }
    }

    fun saveFavoriteFormula(formula: FavoriteFormula, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.saveFavoriteFormula(formula)
            onDone(id)
        }
    }

    fun updateFavoriteFormula(formula: FavoriteFormula) {
        viewModelScope.launch { repo.updateFavoriteFormula(formula) }
    }

    fun deleteFavoriteFormula(formula: FavoriteFormula) {
        viewModelScope.launch { repo.deleteFavoriteFormula(formula) }
    }

    fun saveFormula(formula: Formula, onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.saveFormula(formula)
            onDone(id)
        }
    }

    fun importFamousFormulaToLibrary(case: FamousDoctorCase, onDone: (Long?) -> Unit = {}) {
        viewModelScope.launch {
            val id = repo.importFamousFormulaToLibrary(case)
            onDone(id)
        }
    }

    fun resetKnowledgeBase() {
        viewModelScope.launch {
            repo.medicalCaseTemplateDao.resetAllPresets()
            repo.herbDao.resetAllPresets()
            repo.formulaDao.resetAllPresets()
            repo.classicQuoteDao.resetAllPresets()
            repo.patentMedicineDao.resetAllPresets()
            repo.medicalBookDao.resetAllPresets()
            repo.medicalCaseTemplateDao.deleteAllCustom()
            repo.herbDao.deleteAllCustom()
            repo.formulaDao.deleteAllCustom()
            repo.classicQuoteDao.deleteAllCustom()
            repo.patentMedicineDao.deleteAllCustom()
            repo.medicalBookDao.deleteAllCustom()
            repo.normativePhraseDao.deleteAllCustom()
            repo.knowledgeModuleDao.deleteAllCustom()
        }
    }

    fun getTongueImagesByPatient(patientId: Long): Flow<List<com.tcm.casebook.data.entity.TongueImage>> {
        return repo.getTongueImagesByPatient(patientId)
    }

    val termDictionary: Flow<List<com.tcm.casebook.data.entity.TermDictionary>> =
        repo.termDictionaryDao.getAll()
            .catch { emit(emptyList()) }

    fun saveTermDictionary(term: com.tcm.casebook.data.entity.TermDictionary) {
        viewModelScope.launch {
            if (term.termId > 0) repo.updateTermDictionary(term)
            else repo.saveTermDictionary(term)
        }
    }

    fun deleteTermDictionary(term: com.tcm.casebook.data.entity.TermDictionary) {
        viewModelScope.launch {
            repo.softDeleteTermDictionary(term.termId)
        }
    }
}

