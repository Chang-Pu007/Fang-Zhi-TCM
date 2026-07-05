package com.tcm.casebook.data.dao

import androidx.room.*
import com.tcm.casebook.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<Patient>>

    @Query("SELECT * FROM patients WHERE name LIKE '%' || :keyword || '%' OR phone LIKE '%' || :keyword || '%' ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Patient>>

    @Query("SELECT * FROM patients WHERE patientId = :id LIMIT 1")
    suspend fun getById(id: Long): Patient?

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: Patient): Long

    @Update
    suspend fun update(patient: Patient)

    @Delete
    suspend fun delete(patient: Patient)

    @Query("UPDATE patients SET marked = :marked WHERE patientId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)
}

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC")
    fun getByPatient(patientId: Long): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC")
    suspend fun getByPatientSync(patientId: Long): List<Visit>

    @Query("SELECT * FROM visits ORDER BY visitDate DESC")
    suspend fun getAll(): List<Visit>

    @Query("SELECT * FROM visits ORDER BY visitDate DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE patientId = :patientId ORDER BY visitDate DESC LIMIT 1")
    suspend fun getLastByPatient(patientId: Long): Visit?

    @Query("SELECT * FROM visits WHERE visitId = :id LIMIT 1")
    suspend fun getById(id: Long): Visit?

    @Query("SELECT COUNT(*) FROM visits")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(visit: Visit): Long

    @Update
    suspend fun update(visit: Visit)

    @Delete
    suspend fun delete(visit: Visit)
}

@Dao
interface PrescriptionDao {
    @Query("SELECT * FROM prescriptions WHERE visitId = :visitId LIMIT 1")
    suspend fun getByVisit(visitId: Long): Prescription?

    @Query("SELECT * FROM prescriptions WHERE prescriptionId = :id LIMIT 1")
    suspend fun getById(id: Long): Prescription?

    @Query("SELECT * FROM prescriptions WHERE visitId IN (:visitIds)")
    suspend fun getByVisitIdsSync(visitIds: List<Long>): List<Prescription>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prescription: Prescription): Long

    @Update
    suspend fun update(prescription: Prescription)

    @Delete
    suspend fun delete(prescription: Prescription)
}

@Dao
interface TongueImageDao {
    @Query("SELECT * FROM tongue_images WHERE visitId = :visitId ORDER BY captureTime DESC")
    fun getByVisit(visitId: Long): Flow<List<TongueImage>>

    @Query("SELECT * FROM tongue_images WHERE visitId = :visitId ORDER BY captureTime DESC")
    suspend fun getByVisitSync(visitId: Long): List<TongueImage>

    @Query("SELECT * FROM tongue_images WHERE patientId = :patientId ORDER BY captureTime DESC")
    fun getByPatient(patientId: Long): Flow<List<TongueImage>>

    @Query("SELECT * FROM tongue_images WHERE imageId = :id LIMIT 1")
    suspend fun getById(id: Long): TongueImage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(image: TongueImage): Long

    @Update
    suspend fun update(image: TongueImage)

    @Delete
    suspend fun delete(image: TongueImage)
}

@Dao
interface TonguePhotoAnnotationDao {
    @Query("SELECT * FROM tongue_photo_annotations WHERE imageId = :imageId ORDER BY createdAt ASC")
    fun getByImage(imageId: Long): Flow<List<TonguePhotoAnnotation>>

    @Query("SELECT * FROM tongue_photo_annotations WHERE imageId = :imageId ORDER BY createdAt ASC")
    suspend fun getByImageSync(imageId: Long): List<TonguePhotoAnnotation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(annotation: TonguePhotoAnnotation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(annotations: List<TonguePhotoAnnotation>): List<Long>

    @Delete
    suspend fun delete(annotation: TonguePhotoAnnotation)

    @Query("DELETE FROM tongue_photo_annotations WHERE imageId = :imageId")
    suspend fun deleteByImage(imageId: Long)
}

@Dao
interface TermDictionaryDao {
    @Query("SELECT * FROM term_dictionary WHERE isDeleted = 0 ORDER BY category ASC, colloquial ASC")
    fun getAll(): Flow<List<TermDictionary>>

    @Query("SELECT * FROM term_dictionary WHERE isDeleted = 0 AND category = :category ORDER BY colloquial ASC")
    fun getByCategory(category: String): Flow<List<TermDictionary>>

    @Query("SELECT * FROM term_dictionary WHERE isDeleted = 0 AND (colloquial LIKE '%' || :keyword || '%' OR standard LIKE '%' || :keyword || '%') ORDER BY colloquial ASC")
    fun search(keyword: String): Flow<List<TermDictionary>>

    @Query("SELECT * FROM term_dictionary WHERE termId = :id LIMIT 1")
    suspend fun getById(id: Long): TermDictionary?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(term: TermDictionary): Long

    @Update
    suspend fun update(term: TermDictionary)

    @Delete
    suspend fun delete(term: TermDictionary)

    @Query("UPDATE term_dictionary SET isDeleted = 1 WHERE termId = :id")
    suspend fun softDelete(id: Long)
}

@Dao
interface MedicalCaseDao {
    @Query("SELECT * FROM medical_cases ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<MedicalCase>>

    @Query("SELECT * FROM medical_cases WHERE caseId = :id LIMIT 1")
    suspend fun getById(id: Long): MedicalCase?

    @Query("SELECT * FROM medical_cases WHERE visitId = :visitId LIMIT 1")
    suspend fun getByVisit(visitId: Long): MedicalCase?

    @Query("SELECT * FROM medical_cases WHERE visitId IN (:visitIds)")
    suspend fun getByVisitIdsSync(visitIds: List<Long>): List<MedicalCase>

    @Query("SELECT COUNT(*) FROM medical_cases")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicalCase: MedicalCase): Long

    @Update
    suspend fun update(medicalCase: MedicalCase)

    @Delete
    suspend fun delete(medicalCase: MedicalCase)

    @Query("UPDATE medical_cases SET isMarked = :marked WHERE caseId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)
}

@Dao
interface VisitTemplateDao {
    @Query("SELECT * FROM visit_templates WHERE isDeleted = 0 ORDER BY isDefault DESC, sortOrder ASC, name ASC")
    fun getAll(): Flow<List<VisitTemplate>>

    @Query("SELECT * FROM visit_templates WHERE isDeleted = 0 AND isDefault = 1 LIMIT 1")
    suspend fun getDefault(): VisitTemplate?

    @Query("SELECT * FROM visit_templates WHERE templateId = :id LIMIT 1")
    suspend fun getById(id: Long): VisitTemplate?

    @Query("SELECT COUNT(*) FROM visit_templates")
    suspend fun count(): Int

    @Query("UPDATE visit_templates SET isDefault = 0")
    suspend fun clearDefault()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: VisitTemplate): Long

    @Update
    suspend fun update(template: VisitTemplate)

    @Delete
    suspend fun delete(template: VisitTemplate)

    @Query("UPDATE visit_templates SET isDeleted = 1 WHERE templateId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE visit_templates SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM visit_templates WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface CustomGroupDao {
    @Query("SELECT * FROM custom_groups WHERE isDeleted = 0 ORDER BY sort ASC, groupId ASC")
    fun getAll(): Flow<List<CustomGroup>>

    @Query("SELECT * FROM custom_groups WHERE isDeleted = 0 AND (templateId = :templateId OR templateId IS NULL) ORDER BY sort ASC, groupId ASC")
    suspend fun getByTemplateSync(templateId: Long?): List<CustomGroup>

    @Query("SELECT * FROM custom_groups WHERE isDeleted = 0 AND templateId = :templateId ORDER BY sort ASC, groupId ASC")
    fun getByTemplate(templateId: Long): Flow<List<CustomGroup>>

    @Query("SELECT * FROM custom_groups WHERE groupId = :id LIMIT 1")
    suspend fun getById(id: Long): CustomGroup?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: CustomGroup): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(groups: List<CustomGroup>): List<Long>

    @Update
    suspend fun update(group: CustomGroup)

    @Delete
    suspend fun delete(group: CustomGroup)

    @Query("UPDATE custom_groups SET isDeleted = 1 WHERE groupId = :id")
    suspend fun softDelete(id: Long)

    @Query("DELETE FROM custom_groups WHERE templateId = :templateId")
    suspend fun deleteByTemplate(templateId: Long)
}

@Dao
interface MedicalCaseTemplateDao {
    @Query("SELECT * FROM medical_case_templates WHERE isDeleted = 0 ORDER BY isDefault DESC, name ASC")
    fun getAll(): Flow<List<MedicalCaseTemplate>>

    @Query("SELECT * FROM medical_case_templates WHERE isDeleted = 0 AND isDefault = 1 LIMIT 1")
    suspend fun getDefault(): MedicalCaseTemplate?

    @Query("SELECT * FROM medical_case_templates WHERE templateId = :id LIMIT 1")
    suspend fun getById(id: Long): MedicalCaseTemplate?

    @Query("SELECT COUNT(*) FROM medical_case_templates")
    suspend fun count(): Int

    @Query("UPDATE medical_case_templates SET isDefault = 0")
    suspend fun clearDefault()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: MedicalCaseTemplate): Long

    @Update
    suspend fun update(template: MedicalCaseTemplate)

    @Delete
    suspend fun delete(template: MedicalCaseTemplate)

    @Query("UPDATE medical_case_templates SET isDeleted = 1 WHERE templateId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE medical_case_templates SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM medical_case_templates WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface HerbDao {
    @Query("SELECT * FROM herbs WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Herb>>

    @Query("SELECT * FROM herbs WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR efficacy LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Herb>>

    @Query("SELECT * FROM herbs WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Herb>>

    @Query("SELECT * FROM herbs WHERE herbId = :id LIMIT 1")
    suspend fun getById(id: Long): Herb?

    @Query("SELECT * FROM herbs WHERE isDeleted = 0 AND name = :name LIMIT 1")
    suspend fun getByName(name: String): Herb?

    @Query("SELECT COUNT(*) FROM herbs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(herb: Herb): Long

    @Update
    suspend fun update(herb: Herb)

    @Delete
    suspend fun delete(herb: Herb)

    @Query("UPDATE herbs SET isDeleted = 1 WHERE herbId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE herbs SET isMarked = :marked WHERE herbId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE herbs SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM herbs WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Formula>>

    @Query("SELECT * FROM formulas WHERE isDeleted = 0 AND name LIKE '%' || :keyword || '%' ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Formula>>

    @Query("SELECT * FROM formulas WHERE isDeleted = 0 AND bookId = :bookId ORDER BY name ASC")
    fun getByBook(bookId: Long): Flow<List<Formula>>

    @Query("SELECT * FROM formulas WHERE isDeleted = 0 AND chapterId = :chapterId ORDER BY name ASC")
    fun getByChapter(chapterId: Long): Flow<List<Formula>>

    @Query("SELECT * FROM formulas WHERE formulaId = :id LIMIT 1")
    suspend fun getById(id: Long): Formula?

    @Query("SELECT COUNT(*) FROM formulas")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(formula: Formula): Long

    @Update
    suspend fun update(formula: Formula)

    @Delete
    suspend fun delete(formula: Formula)

    @Query("UPDATE formulas SET isDeleted = 1 WHERE formulaId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE formulas SET isMarked = :marked WHERE formulaId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE formulas SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM formulas WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface ClassicQuoteDao {
    @Query("SELECT * FROM classic_quotes WHERE isDeleted = 0 ORDER BY source, chapter, quoteId ASC")
    fun getAll(): Flow<List<ClassicQuote>>

    @Query("SELECT * FROM classic_quotes WHERE isDeleted = 0 AND (content LIKE '%' || :keyword || '%' OR keywords LIKE '%' || :keyword || '%') ORDER BY quoteId ASC LIMIT :limit")
    fun search(keyword: String, limit: Int = 100): Flow<List<ClassicQuote>>

    @Query("SELECT * FROM classic_quotes WHERE quoteId = :id LIMIT 1")
    suspend fun getById(id: Long): ClassicQuote?

    @Query("SELECT COUNT(*) FROM classic_quotes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quote: ClassicQuote): Long

    @Update
    suspend fun update(quote: ClassicQuote)

    @Delete
    suspend fun delete(quote: ClassicQuote)

    @Query("UPDATE classic_quotes SET isDeleted = 1 WHERE quoteId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE classic_quotes SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM classic_quotes WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface PatentMedicineDao {
    @Query("SELECT * FROM patent_medicines WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<PatentMedicine>>

    @Query("SELECT * FROM patent_medicines WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR indication LIKE '%' || :keyword || '%' OR efficacy LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<PatentMedicine>>

    @Query("SELECT * FROM patent_medicines WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<PatentMedicine>>

    @Query("SELECT * FROM patent_medicines WHERE medicineId = :id LIMIT 1")
    suspend fun getById(id: Long): PatentMedicine?

    @Query("SELECT * FROM patent_medicines WHERE isDeleted = 0 AND name = :name LIMIT 1")
    suspend fun getByName(name: String): PatentMedicine?

    @Query("SELECT COUNT(*) FROM patent_medicines")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: PatentMedicine): Long

    @Update
    suspend fun update(medicine: PatentMedicine)

    @Delete
    suspend fun delete(medicine: PatentMedicine)

    @Query("UPDATE patent_medicines SET isDeleted = 1 WHERE medicineId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE patent_medicines SET isMarked = :marked WHERE medicineId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE patent_medicines SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM patent_medicines WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface MedicalBookDao {
    @Query("SELECT * FROM medical_books WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<MedicalBook>>

    @Query("SELECT * FROM medical_books WHERE bookId = :id LIMIT 1")
    suspend fun getById(id: Long): MedicalBook?

    @Query("SELECT COUNT(*) FROM medical_books")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: MedicalBook): Long

    @Update
    suspend fun update(book: MedicalBook)

    @Delete
    suspend fun delete(book: MedicalBook)

    @Query("UPDATE medical_books SET isDeleted = 1 WHERE bookId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE medical_books SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM medical_books WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface BookChapterDao {
    @Query("SELECT * FROM book_chapters WHERE bookId = :bookId ORDER BY sequence ASC")
    fun getByBook(bookId: Long): Flow<List<BookChapter>>

    @Query("SELECT * FROM book_chapters WHERE chapterId = :id LIMIT 1")
    suspend fun getById(id: Long): BookChapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: BookChapter): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<BookChapter>): List<Long>

    @Delete
    suspend fun delete(chapter: BookChapter)

    @Query("DELETE FROM book_chapters WHERE bookId = :bookId")
    suspend fun deleteByBook(bookId: Long)
}

@Dao
interface BookContentDao {
    @Query("SELECT * FROM book_contents WHERE chapterId = :chapterId ORDER BY sequence ASC")
    fun getByChapter(chapterId: Long): Flow<List<BookContent>>

    @Query("SELECT * FROM book_contents WHERE contentId = :id LIMIT 1")
    suspend fun getById(id: Long): BookContent?

    @Query("SELECT * FROM book_contents WHERE originalText LIKE '%' || :keyword || '%' ORDER BY contentId ASC LIMIT :limit")
    fun search(keyword: String, limit: Int = 200): Flow<List<BookContent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(content: BookContent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contents: List<BookContent>): List<Long>

    @Delete
    suspend fun delete(content: BookContent)

    @Query("DELETE FROM book_contents WHERE chapterId = :chapterId")
    suspend fun deleteByChapter(chapterId: Long)
}

@Dao
interface BookNoteDao {
    @Query("SELECT * FROM book_notes WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun getByBook(bookId: Long): Flow<List<BookNote>>

    @Query("SELECT * FROM book_notes WHERE contentId = :contentId ORDER BY createdAt DESC")
    fun getByContent(contentId: Long): Flow<List<BookNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: BookNote): Long

    @Update
    suspend fun update(note: BookNote)

    @Delete
    suspend fun delete(note: BookNote)
}

@Dao
interface BookCorrectionDao {
    @Query("SELECT * FROM book_corrections WHERE contentId = :contentId ORDER BY correctionId ASC")
    fun getByContent(contentId: Long): Flow<List<BookCorrection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(correction: BookCorrection): Long

    @Update
    suspend fun update(correction: BookCorrection)

    @Delete
    suspend fun delete(correction: BookCorrection)
}

@Dao
interface NormativePhraseDao {
    @Query("SELECT * FROM normative_phrases WHERE isDeleted = 0 ORDER BY triggerText ASC")
    fun getAll(): Flow<List<NormativePhrase>>

    @Query("SELECT * FROM normative_phrases WHERE isDeleted = 0 AND category = :category ORDER BY triggerText ASC")
    fun getByCategory(category: String): Flow<List<NormativePhrase>>

    @Query("SELECT * FROM normative_phrases WHERE isDeleted = 0 AND triggerText = :triggerText LIMIT 1")
    suspend fun getByTrigger(triggerText: String): NormativePhrase?

    @Query("SELECT * FROM normative_phrases WHERE isDeleted = 0 AND triggerText LIKE '%' || :input || '%' ORDER BY triggerText ASC LIMIT :limit")
    fun search(input: String, limit: Int = 20): Flow<List<NormativePhrase>>

    @Query("SELECT COUNT(*) FROM normative_phrases")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(phrase: NormativePhrase): Long

    @Update
    suspend fun update(phrase: NormativePhrase)

    @Delete
    suspend fun delete(phrase: NormativePhrase)

    @Query("UPDATE normative_phrases SET isDeleted = 1 WHERE phraseId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE normative_phrases SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM normative_phrases WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface KnowledgeModuleDao {
    @Query("SELECT * FROM knowledge_modules WHERE isDeleted = 0 ORDER BY sortOrder ASC, name ASC")
    fun getAll(): Flow<List<KnowledgeModule>>

    @Query("SELECT * FROM knowledge_modules WHERE isDeleted = 0 AND category = :category ORDER BY sortOrder ASC")
    fun getByCategory(category: String): Flow<List<KnowledgeModule>>

    @Query("SELECT * FROM knowledge_modules WHERE moduleId = :id LIMIT 1")
    suspend fun getById(id: Long): KnowledgeModule?

    @Query("SELECT COUNT(*) FROM knowledge_modules")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(module: KnowledgeModule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(modules: List<KnowledgeModule>): List<Long>

    @Update
    suspend fun update(module: KnowledgeModule)

    @Delete
    suspend fun delete(module: KnowledgeModule)

    @Query("UPDATE knowledge_modules SET isDeleted = 1 WHERE moduleId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE knowledge_modules SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM knowledge_modules WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface CustomNotebookItemDao {
    @Query("SELECT * FROM custom_notebook_items ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<CustomNotebookItem>>

    @Query("SELECT * FROM custom_notebook_items WHERE moduleId = :moduleId ORDER BY updatedAt DESC")
    fun getByModule(moduleId: Long): Flow<List<CustomNotebookItem>>

    @Query("SELECT * FROM custom_notebook_items WHERE itemId = :id LIMIT 1")
    suspend fun getById(id: Long): CustomNotebookItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomNotebookItem): Long

    @Update
    suspend fun update(item: CustomNotebookItem)

    @Delete
    suspend fun delete(item: CustomNotebookItem)
}

@Dao
interface EbookBookDao {
    @Query("SELECT * FROM ebook_books ORDER BY importDate DESC")
    fun getAll(): Flow<List<EbookBook>>

    @Query("SELECT * FROM ebook_books WHERE ebookId = :id LIMIT 1")
    suspend fun getById(id: Long): EbookBook?

    @Query("SELECT * FROM ebook_books WHERE title LIKE '%' || :keyword || '%' OR author LIKE '%' || :keyword || '%' ORDER BY title ASC")
    fun search(keyword: String): Flow<List<EbookBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: EbookBook): Long

    @Update
    suspend fun update(book: EbookBook)

    @Delete
    suspend fun delete(book: EbookBook)
}

@Dao
interface EbookChapterDao {
    @Query("SELECT * FROM ebook_chapters WHERE ebookId = :ebookId ORDER BY sequence ASC")
    fun getByBook(ebookId: Long): Flow<List<EbookChapter>>

    @Query("SELECT * FROM ebook_chapters WHERE chapterId = :id LIMIT 1")
    suspend fun getById(id: Long): EbookChapter?

    @Query("SELECT * FROM ebook_chapters WHERE ebookId = :ebookId AND title LIKE '%' || :keyword || '%' ORDER BY sequence ASC")
    fun searchByTitle(ebookId: Long, keyword: String): Flow<List<EbookChapter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: EbookChapter): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<EbookChapter>): List<Long>

    @Delete
    suspend fun delete(chapter: EbookChapter)

    @Query("DELETE FROM ebook_chapters WHERE ebookId = :ebookId")
    suspend fun deleteByBook(ebookId: Long)
}

@Dao
interface EbookCommentDao {
    @Query("SELECT * FROM ebook_comments WHERE ebookId = :ebookId ORDER BY createdAt DESC")
    fun getByBook(ebookId: Long): Flow<List<EbookComment>>

    @Query("SELECT * FROM ebook_comments WHERE chapterId = :chapterId ORDER BY createdAt DESC")
    fun getByChapter(chapterId: Long): Flow<List<EbookComment>>

    @Query("SELECT COUNT(*) FROM ebook_comments WHERE chapterId = :chapterId")
    suspend fun countByChapter(chapterId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: EbookComment): Long

    @Update
    suspend fun update(comment: EbookComment)

    @Delete
    suspend fun delete(comment: EbookComment)
}

@Dao
interface EbookChapterFtsDao {
    @Query("SELECT ebook_chapters.* FROM ebook_chapters JOIN ebook_chapter_fts ON ebook_chapters.chapterId = ebook_chapter_fts.rowid WHERE ebook_chapter_fts MATCH :query")
    suspend fun search(query: String): List<EbookChapter>

    @Query("SELECT ebook_chapters.* FROM ebook_chapters JOIN ebook_chapter_fts ON ebook_chapters.chapterId = ebook_chapter_fts.rowid WHERE ebook_chapters.ebookId = :ebookId AND ebook_chapter_fts MATCH :query")
    suspend fun searchByBook(ebookId: Long, query: String): List<EbookChapter>
}

@Dao
interface EbookNoteDao {
    @Query("SELECT * FROM ebook_notes WHERE ebookId = :ebookId ORDER BY createdAt DESC")
    fun getByBook(ebookId: Long): Flow<List<EbookNote>>

    @Query("SELECT * FROM ebook_notes WHERE chapterId = :chapterId ORDER BY createdAt DESC")
    fun getByChapter(chapterId: Long): Flow<List<EbookNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: EbookNote): Long

    @Update
    suspend fun update(note: EbookNote)

    @Delete
    suspend fun delete(note: EbookNote)
}

@Dao
interface PatientDraftDao {
    @Query("SELECT * FROM patient_drafts ORDER BY updateTime DESC LIMIT 1")
    suspend fun getLatest(): PatientDraft?

    @Query("SELECT * FROM patient_drafts WHERE updateTime > :since ORDER BY updateTime DESC LIMIT 1")
    suspend fun getRecent(since: Long): PatientDraft?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(draft: PatientDraft): Long

    @Query("DELETE FROM patient_drafts WHERE updateTime < :beforeTime")
    suspend fun deleteOlderThan(beforeTime: Long)

    @Query("DELETE FROM patient_drafts")
    suspend fun deleteAll()
}

@Dao
interface PatientFieldConfigDao {
    @Query("SELECT * FROM patient_field_config ORDER BY sortOrder ASC, id ASC")
    fun getAll(): Flow<List<PatientFieldConfig>>

    @Query("SELECT * FROM patient_field_config WHERE showInSummary = 1 ORDER BY sortOrder ASC, id ASC")
    fun getSummaryFields(): Flow<List<PatientFieldConfig>>

    @Query("SELECT * FROM patient_field_config WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PatientFieldConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: PatientFieldConfig): Long

    @Update
    suspend fun update(config: PatientFieldConfig)

    @Delete
    suspend fun delete(config: PatientFieldConfig)

    @Query("DELETE FROM patient_field_config")
    suspend fun deleteAll()
}

@Dao
interface PatientFemaleHistoryDao {
    @Query("SELECT * FROM patient_female_history WHERE patientId = :patientId LIMIT 1")
    suspend fun getByPatient(patientId: Long): PatientFemaleHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: PatientFemaleHistory): Long

    @Delete
    suspend fun delete(history: PatientFemaleHistory)
}

@Dao
interface PatientCustomValueDao {
    @Query("SELECT * FROM patient_custom_values WHERE patientId = :patientId")
    suspend fun getByPatient(patientId: Long): List<PatientCustomValue>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(value: PatientCustomValue): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(values: List<PatientCustomValue>): List<Long>

    @Query("DELETE FROM patient_custom_values WHERE patientId = :patientId")
    suspend fun deleteByPatient(patientId: Long)
}

@Dao
interface VisitCustomValueDao {
    @Query("SELECT * FROM visit_custom_values WHERE visitId = :visitId")
    suspend fun getByVisit(visitId: Long): List<VisitCustomValue>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(value: VisitCustomValue): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(values: List<VisitCustomValue>): List<Long>

    @Query("DELETE FROM visit_custom_values WHERE visitId = :visitId")
    suspend fun deleteByVisit(visitId: Long)
}

@Dao
interface TagDao {
    @Query("SELECT * FROM tags WHERE isDeleted = 0 AND category = :category ORDER BY sortOrder ASC, name ASC")
    fun getByCategory(category: String): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE isDeleted = 0 ORDER BY category ASC, sortOrder ASC, name ASC")
    fun getAll(): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE tagId = :id LIMIT 1")
    suspend fun getById(id: Long): Tag?

    @Query("SELECT * FROM tags WHERE isDeleted = 0 AND category = :category AND name = :name LIMIT 1")
    suspend fun findByName(category: String, name: String): Tag?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: Tag): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tags: List<Tag>): List<Long>

    @Update
    suspend fun update(tag: Tag)

    @Delete
    suspend fun delete(tag: Tag)

    @Query("UPDATE tags SET isDeleted = 1 WHERE tagId = :id")
    suspend fun softDelete(id: Long)

    @Query("DELETE FROM tags WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface FamousDoctorCaseDao {
    @Query("SELECT * FROM famous_doctor_cases ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<FamousDoctorCase>>

    @Query("SELECT * FROM famous_doctor_cases WHERE symptoms LIKE '%' || :keyword || '%' OR title LIKE '%' || :keyword || '%' OR caseText LIKE '%' || :keyword || '%' ORDER BY updatedAt DESC")
    fun search(keyword: String): Flow<List<FamousDoctorCase>>

    @Query("SELECT * FROM famous_doctor_cases WHERE doctorName = :doctorName ORDER BY updatedAt DESC")
    fun getByDoctor(doctorName: String): Flow<List<FamousDoctorCase>>

    @Query("SELECT DISTINCT doctorName FROM famous_doctor_cases WHERE doctorName IS NOT NULL AND doctorName != '' ORDER BY doctorName ASC")
    fun getAllDoctors(): Flow<List<String>>

    @Query("SELECT * FROM famous_doctor_cases WHERE caseId = :id LIMIT 1")
    suspend fun getById(id: Long): FamousDoctorCase?

    @Query("SELECT COUNT(*) FROM famous_doctor_cases")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(c: FamousDoctorCase): Long

    @Update
    suspend fun update(c: FamousDoctorCase)

    @Delete
    suspend fun delete(c: FamousDoctorCase)

    @Query("UPDATE famous_doctor_cases SET isMarked = :marked WHERE caseId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)
}

@Dao
interface RecycleBinDao {
    @Query("SELECT * FROM recycle_bin WHERE type = :type ORDER BY deletedAt DESC")
    fun getByType(type: String): Flow<List<RecycleBinItem>>

    @Query("SELECT * FROM recycle_bin ORDER BY deletedAt DESC")
    fun getAll(): Flow<List<RecycleBinItem>>

    @Query("SELECT * FROM recycle_bin WHERE id = :id")
    suspend fun getById(id: Long): RecycleBinItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RecycleBinItem): Long

    @Delete
    suspend fun delete(item: RecycleBinItem)

    @Query("DELETE FROM recycle_bin WHERE deletedAt < :beforeTime")
    suspend fun deleteOlderThan(beforeTime: Long)

    @Query("DELETE FROM recycle_bin WHERE type = :type AND originalId = :originalId")
    suspend fun deleteByTypeAndOriginalId(type: String, originalId: Long)
}

@Dao
interface HerbalClassicDao {
    @Query("SELECT * FROM herbal_classics WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<HerbalClassic>>

    @Query("SELECT * FROM herbal_classics WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR efficacy LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<HerbalClassic>>

    @Query("SELECT * FROM herbal_classics WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<HerbalClassic>>

    @Query("SELECT * FROM herbal_classics WHERE classicId = :id LIMIT 1")
    suspend fun getById(id: Long): HerbalClassic?

    @Query("SELECT * FROM herbal_classics WHERE isDeleted = 0 AND name = :name LIMIT 1")
    suspend fun getByName(name: String): HerbalClassic?

    @Query("SELECT COUNT(*) FROM herbal_classics")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(classic: HerbalClassic): Long

    @Update
    suspend fun update(classic: HerbalClassic)

    @Delete
    suspend fun delete(classic: HerbalClassic)

    @Query("UPDATE herbal_classics SET isDeleted = 1 WHERE classicId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE herbal_classics SET isMarked = :marked WHERE classicId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)
}

@Dao
interface DrugDao {
    @Query("SELECT * FROM drugs WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Drug>>

    @Query("SELECT * FROM drugs WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR efficacy LIKE '%' || :keyword || '%' OR category LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Drug>>

    @Query("SELECT * FROM drugs WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Drug>>

    @Query("SELECT * FROM drugs WHERE isDeleted = 0 AND property = :property ORDER BY name ASC")
    fun getByProperty(property: String): Flow<List<Drug>>

    @Query("SELECT * FROM drugs WHERE drugId = :id LIMIT 1")
    suspend fun getById(id: Long): Drug?

    @Query("SELECT * FROM drugs WHERE isDeleted = 0 AND name = :name LIMIT 1")
    suspend fun getByName(name: String): Drug?

    @Query("SELECT COUNT(*) FROM drugs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drug: Drug): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(drugs: List<Drug>): List<Long>

    @Update
    suspend fun update(drug: Drug)

    @Delete
    suspend fun delete(drug: Drug)

    @Query("UPDATE drugs SET isDeleted = 1 WHERE drugId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE drugs SET isMarked = :marked WHERE drugId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE drugs SET linkedClassicId = :classicId WHERE drugId = :drugId")
    suspend fun linkToClassic(drugId: Long, classicId: Long?)
}

@Dao
interface ProprietaryDrugDao {
    @Query("SELECT * FROM proprietary_drugs WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<ProprietaryDrug>>

    @Query("SELECT * FROM proprietary_drugs WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR indication LIKE '%' || :keyword || '%' OR efficacy LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<ProprietaryDrug>>

    @Query("SELECT * FROM proprietary_drugs WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<ProprietaryDrug>>

    @Query("SELECT * FROM proprietary_drugs WHERE proprietaryDrugId = :id LIMIT 1")
    suspend fun getById(id: Long): ProprietaryDrug?

    @Query("SELECT COUNT(*) FROM proprietary_drugs")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drug: ProprietaryDrug): Long

    @Update
    suspend fun update(drug: ProprietaryDrug)

    @Delete
    suspend fun delete(drug: ProprietaryDrug)

    @Query("UPDATE proprietary_drugs SET isDeleted = 1 WHERE proprietaryDrugId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE proprietary_drugs SET isMarked = :marked WHERE proprietaryDrugId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE isDeleted = 0 AND (name LIKE '%' || :keyword || '%' OR author LIKE '%' || :keyword || '%') ORDER BY name ASC")
    fun search(keyword: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE bookId = :id LIMIT 1")
    suspend fun getById(id: Long): Book?

    @Query("SELECT COUNT(*) FROM books")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: Book): Long

    @Update
    suspend fun update(book: Book)

    @Delete
    suspend fun delete(book: Book)

    @Query("UPDATE books SET isDeleted = 1 WHERE bookId = :id")
    suspend fun softDelete(id: Long)
}

@Dao
interface MeridianDao {
    @Query("SELECT * FROM meridians WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Meridian>>

    @Query("SELECT * FROM meridians WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Meridian>>

    @Query("SELECT * FROM meridians WHERE meridianId = :id LIMIT 1")
    suspend fun getById(id: Long): Meridian?

    @Query("SELECT COUNT(*) FROM meridians")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meridian: Meridian): Long

    @Update
    suspend fun update(meridian: Meridian)

    @Delete
    suspend fun delete(meridian: Meridian)

    @Query("UPDATE meridians SET isDeleted = 1 WHERE meridianId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE meridians SET isMarked = :marked WHERE meridianId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE meridians SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM meridians WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface AcupointDao {
    @Query("SELECT * FROM acupoints WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<Acupoint>>

    @Query("SELECT * FROM acupoints WHERE isDeleted = 0 AND meridianId = :meridianId ORDER BY acupointId ASC")
    fun getByMeridian(meridianId: Long): Flow<List<Acupoint>>

    @Query("SELECT * FROM acupoints WHERE isDeleted = 0 AND category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Acupoint>>

    @Query("SELECT * FROM acupoints WHERE isDeleted = 0 AND subCategory = :subCategory ORDER BY name ASC")
    fun getBySubCategory(subCategory: String): Flow<List<Acupoint>>

    @Query("SELECT * FROM acupoints WHERE acupointId = :id LIMIT 1")
    suspend fun getById(id: Long): Acupoint?

    @Query("SELECT COUNT(*) FROM acupoints")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(acupoint: Acupoint): Long

    @Update
    suspend fun update(acupoint: Acupoint)

    @Delete
    suspend fun delete(acupoint: Acupoint)

    @Query("UPDATE acupoints SET isDeleted = 1 WHERE acupointId = :id")
    suspend fun softDelete(id: Long)

    @Query("UPDATE acupoints SET isMarked = :marked WHERE acupointId = :id")
    suspend fun setMarked(id: Long, marked: Boolean)

    @Query("UPDATE acupoints SET isDeleted = 0 WHERE sourceType = '预置'")
    suspend fun resetAllPresets()

    @Query("DELETE FROM acupoints WHERE sourceType = '自定义'")
    suspend fun deleteAllCustom()
}

@Dao
interface FavoriteFormulaDao {
    @Query("SELECT * FROM favorite_formulas ORDER BY createdAt DESC")
    fun getAll(): Flow<List<FavoriteFormula>>

    @Query("SELECT * FROM favorite_formulas WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FavoriteFormula?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteFormula): Long

    @Update
    suspend fun update(item: FavoriteFormula)

    @Delete
    suspend fun delete(item: FavoriteFormula)
}
